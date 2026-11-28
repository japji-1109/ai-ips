package com.aiips;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the AI-IPS (AI Interview Preparation System) backend.
 *
 * <p>This Spring Boot application provides REST APIs for:
 * <ul>
 *     <li>Candidate registration and profile management</li>
 *     <li>Interview session lifecycle (start, answer, complete)</li>
 *     <li>AI-powered feedback and performance tracking</li>
 *     <li>Admin question management and analytics</li>
 * </ul>
 *
 * <p>Authentication is handled via Firebase ID tokens; data is persisted in
 * Cloud Firestore; audio recordings are stored in Google Cloud Storage.
 */
@SpringBootApplication
public class AiIpsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiIpsApplication.class, args);
    }
}
