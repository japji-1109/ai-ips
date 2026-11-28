package com.aiips.integration.firebase;

import com.aiips.exception.FirebaseOperationException;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Service for uploading, downloading, deleting, and generating signed URLs
 * for audio files stored in Google Cloud Storage / Firebase Storage.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    public static final long MAX_FILE_SIZE_BYTES = 50L * 1024 * 1024; // 50 MB

    private static final Set<String> ALLOWED_AUDIO_CONTENT_TYPES = Set.of(
            "audio/mpeg",
            "audio/mp3",
            "audio/wav",
            "audio/webm",
            "audio/ogg",
            "audio/mp4",
            "audio/m4a",
            "audio/x-m4a"
    );

    private final Storage storage;

    @Value("${firebase.storage-bucket}")
    private String bucketName;

    /**
     * Validates and uploads an audio file to the configured storage bucket.
     *
     * @return the storage object path
     */
    public String uploadFile(String path, byte[] content, String contentType) {
        validatePath(path);
        validateContent(content);
        validateContentType(contentType);

        String normalizedContentType = normalizeContentType(contentType);
        try {
            BlobId blobId = BlobId.of(bucketName, path);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(normalizedContentType)
                    .build();
            storage.create(blobInfo, content);
            log.debug("Uploaded file to gs://{}/{} ({} bytes, {}).",
                    bucketName, path, content.length, normalizedContentType);
            return path;
        } catch (StorageException ex) {
            throw new FirebaseOperationException(
                    "Failed to upload file to path '" + path + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Downloads the raw bytes of a file from the storage bucket.
     */
    public byte[] downloadFile(String path) {
        validatePath(path);
        try {
            Blob blob = storage.get(BlobId.of(bucketName, path));
            if (blob == null || !blob.exists()) {
                throw new FirebaseOperationException("File not found at storage path '" + path + "'.");
            }
            return blob.getContent();
        } catch (StorageException ex) {
            throw new FirebaseOperationException(
                    "Failed to download file from path '" + path + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Deletes a file from the storage bucket if it exists.
     */
    public void deleteFile(String path) {
        validatePath(path);
        try {
            boolean deleted = storage.delete(BlobId.of(bucketName, path));
            log.debug("Delete file at gs://{}/{}: deleted={}", bucketName, path, deleted);
        } catch (StorageException ex) {
            throw new FirebaseOperationException(
                    "Failed to delete file at path '" + path + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Generates a V4 signed GET URL valid for {@code durationMinutes}.
     */
    public String getSignedUrl(String path, long durationMinutes) {
        validatePath(path);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Signed URL duration must be positive.");
        }
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(BlobId.of(bucketName, path)).build();
            URL signedUrl = storage.signUrl(
                    blobInfo,
                    durationMinutes,
                    TimeUnit.MINUTES,
                    Storage.SignUrlOption.withV4Signature());
            return signedUrl.toString();
        } catch (StorageException ex) {
            throw new FirebaseOperationException(
                    "Failed to generate signed URL for path '" + path + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Checks whether a file exists at {@code path} in the storage bucket.
     */
    public boolean fileExists(String path) {
        validatePath(path);
        try {
            Blob blob = storage.get(BlobId.of(bucketName, path));
            return blob != null && blob.exists();
        } catch (StorageException ex) {
            throw new FirebaseOperationException(
                    "Failed to check existence of file at path '" + path + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Builds the canonical storage path for an interview answer audio recording.
     */
    public String buildInterviewAudioPath(String userId, String sessionId, String filename) {
        String sanitizedFilename = sanitizeSegment(filename, "audio");
        return String.format("interviews/%s/%s/%s",
                sanitizeSegment(userId, "unknown-user"),
                sanitizeSegment(sessionId, "unknown-session"),
                sanitizedFilename);
    }

    private void validatePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Storage path must not be blank.");
        }
    }

    private void validateContent(byte[] content) {
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("File content must not be empty.");
        }
        if (content.length > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException(
                    "File size (" + content.length + " bytes) exceeds maximum allowed size of "
                            + MAX_FILE_SIZE_BYTES + " bytes (50 MB).");
        }
    }

    private void validateContentType(String contentType) {
        String normalized = normalizeContentType(contentType);
        if (normalized == null || !ALLOWED_AUDIO_CONTENT_TYPES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Unsupported audio content type '" + contentType + "'. Allowed types: "
                            + ALLOWED_AUDIO_CONTENT_TYPES);
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null) {
            return null;
        }
        int semicolonIndex = contentType.indexOf(';');
        String baseType = semicolonIndex >= 0 ? contentType.substring(0, semicolonIndex) : contentType;
        return baseType.trim().toLowerCase(Locale.ROOT);
    }

    private String sanitizeSegment(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
