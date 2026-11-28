package com.aiips.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Initialises the Firebase Admin SDK and exposes Google Cloud beans
 * (Firestore, FirebaseAuth, Cloud Storage) to the Spring context.
 *
 * <p>The service-account JSON path is read from the
 * {@code firebase.credentials.path} property (defaults to
 * {@code firebase-service-account.json} on the classpath root).
 */
@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${firebase.credentials.path}")
    private String credentialsPath;

    @Value("${firebase.credentials.json:}")
    private String credentialsJson;

    @Value("${firebase.project-id}")
    private String projectId;

    @Value("${firebase.storage-bucket}")
    private String storageBucket;

    /**
     * Initialises {@link FirebaseApp} once on application startup.
     * If a {@code FirebaseApp} with the default name already exists the
     * initialisation is skipped (safe for test contexts that reload the
     * application context).
     */
    @PostConstruct
    public void initFirebase() {
        if (!FirebaseApp.getApps().isEmpty()) {
            log.info("FirebaseApp already initialised — skipping re-initialisation.");
            return;
        }

        try (InputStream serviceAccount = resolveCredentials()) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .setProjectId(projectId)
                    .setStorageBucket(storageBucket)
                    .build();

            FirebaseApp.initializeApp(options);
            log.info("FirebaseApp initialised successfully for project '{}'.", projectId);

        } catch (IOException ex) {
            log.error("Failed to initialise FirebaseApp — check firebase.credentials.path ({}): {}",
                    credentialsPath, ex.getMessage());
            throw new IllegalStateException("Could not initialise Firebase Admin SDK.", ex);
        }
    }

    // ----- Beans -----

    /**
     * Provides a {@link Firestore} client backed by the initialised FirebaseApp.
     */
    @Bean
    public Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    /**
     * Provides a {@link FirebaseAuth} instance for verifying Firebase ID tokens
     * and managing user records.
     */
    @Bean
    public FirebaseAuth firebaseAuth() {
        return FirebaseAuth.getInstance();
    }

    /**
     * Provides a Google Cloud {@link Storage} client for reading/writing
     * objects in the configured storage bucket.
     */
    @Bean
    public Storage cloudStorage() throws IOException {
        try (InputStream serviceAccount = resolveCredentials()) {
            return StorageOptions.newBuilder()
                    .setProjectId(projectId)
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build()
                    .getService();
        }
    }

    // ----- Helpers -----

    /**
     * Resolves the credentials file first as an absolute/relative filesystem
     * path, then falls back to the classpath.
     */
    private InputStream resolveCredentials() throws IOException {
        // 0. Try inline JSON from environment variable (ideal for Cloud Run / Render / Railway)
        if (credentialsJson != null && !credentialsJson.isBlank()) {
            log.debug("Loading Firebase credentials from FIREBASE_CREDENTIALS_JSON environment variable.");
            return new java.io.ByteArrayInputStream(
                    credentialsJson.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        // 1. Try filesystem path (and handle common .json.json download suffix)
        java.io.File file = new java.io.File(credentialsPath);
        if (file.exists()) {
            log.debug("Loading Firebase credentials from filesystem: {}", file.getAbsolutePath());
            return new FileInputStream(file);
        }

        java.io.File doubleExtFile = new java.io.File(credentialsPath + ".json");
        if (doubleExtFile.exists()) {
            log.debug("Loading Firebase credentials from filesystem: {}", doubleExtFile.getAbsolutePath());
            return new FileInputStream(doubleExtFile);
        }

        // 2. Fall back to classpath
        InputStream classpathStream = getClass().getClassLoader().getResourceAsStream(credentialsPath);
        if (classpathStream != null) {
            log.debug("Loading Firebase credentials from classpath: {}", credentialsPath);
            return classpathStream;
        }

        throw new IOException("Firebase credentials file not found at path '" + credentialsPath
                + "' (checked filesystem and classpath).");
    }
}
