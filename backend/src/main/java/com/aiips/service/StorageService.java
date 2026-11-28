package com.aiips.service;

import com.aiips.exception.ForbiddenException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.exception.ValidationException;
import com.aiips.integration.firebase.FirebaseStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * Service for uploading, accessing, and deleting interview audio recordings
 * with ownership enforcement.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private static final long SIGNED_URL_DURATION_MINUTES = 60L;

    private final FirebaseStorageService firebaseStorageService;

    /**
     * Uploads an audio recording to Firebase Storage and returns its storage path and signed URL.
     */
    public Map<String, String> uploadAudio(
            String userId,
            String sessionId,
            String originalFilename,
            byte[] content,
            String contentType) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ValidationException("Session ID is required");
        }
        String uniqueFilename = UUID.randomUUID() + "_"
                + (originalFilename != null && !originalFilename.isBlank() ? originalFilename : "recording.webm");
        String path = firebaseStorageService.buildInterviewAudioPath(userId, sessionId, uniqueFilename);

        try {
            firebaseStorageService.uploadFile(path, content, contentType);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        }

        String signedUrl = firebaseStorageService.getSignedUrl(path, SIGNED_URL_DURATION_MINUTES);
        log.info("Uploaded audio for user '{}' session '{}' to '{}'", userId, sessionId, path);
        return Map.of("path", path, "url", signedUrl);
    }

    /**
     * Returns a signed GET URL for an audio file after verifying ownership or admin access.
     */
    public String getAudioUrl(String path, String requesterUid, boolean isAdmin) {
        verifyPathAccess(path, requesterUid, isAdmin);
        if (!firebaseStorageService.fileExists(path)) {
            throw new ResourceNotFoundException("Audio file not found at path: " + path);
        }
        return firebaseStorageService.getSignedUrl(path, SIGNED_URL_DURATION_MINUTES);
    }

    /**
     * Deletes an audio file after verifying ownership or admin access.
     */
    public void deleteAudio(String path, String requesterUid, boolean isAdmin) {
        verifyPathAccess(path, requesterUid, isAdmin);
        firebaseStorageService.deleteFile(path);
        log.info("Deleted audio at '{}'", path);
    }

    private void verifyPathAccess(String path, String requesterUid, boolean isAdmin) {
        if (path == null || path.isBlank()) {
            throw new ValidationException("Storage path is required");
        }
        if (!isAdmin && !path.startsWith("interviews/" + requesterUid + "/")) {
            throw new ForbiddenException("You do not have permission to access this audio file");
        }
    }
}
