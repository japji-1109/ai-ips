package com.aiips.integration.firebase;

import com.aiips.exception.FirebaseOperationException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service wrapping {@link FirebaseAuth} for token verification and user
 * administration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseAuthService {

    private final FirebaseAuth firebaseAuth;

    /**
     * Verifies a Firebase ID token and returns the decoded {@link FirebaseToken}.
     */
    public FirebaseToken verifyIdToken(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new IllegalArgumentException("Firebase ID token must not be blank.");
        }
        try {
            return firebaseAuth.verifyIdToken(idToken);
        } catch (FirebaseAuthException ex) {
            throw new FirebaseOperationException("Failed to verify Firebase ID token: " + ex.getMessage(), ex);
        }
    }

    /**
     * Retrieves a Firebase user record by UID.
     */
    public UserRecord getUserByUid(String uid) {
        if (uid == null || uid.isBlank()) {
            throw new IllegalArgumentException("User UID must not be blank.");
        }
        try {
            return firebaseAuth.getUser(uid);
        } catch (FirebaseAuthException ex) {
            throw new FirebaseOperationException(
                    "Failed to retrieve Firebase user with UID '" + uid + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Retrieves a Firebase user record by email address.
     */
    public UserRecord getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank.");
        }
        try {
            return firebaseAuth.getUserByEmail(email);
        } catch (FirebaseAuthException ex) {
            throw new FirebaseOperationException(
                    "Failed to retrieve Firebase user with email '" + email + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Sets custom claims on a Firebase user account.
     */
    public void setCustomClaims(String uid, Map<String, Object> claims) {
        if (uid == null || uid.isBlank()) {
            throw new IllegalArgumentException("User UID must not be blank.");
        }
        try {
            firebaseAuth.setCustomUserClaims(uid, claims);
            log.debug("Updated custom claims for user '{}'.", uid);
        } catch (FirebaseAuthException ex) {
            throw new FirebaseOperationException(
                    "Failed to set custom claims for user '" + uid + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Deletes a Firebase user account by UID.
     */
    public void deleteUser(String uid) {
        if (uid == null || uid.isBlank()) {
            throw new IllegalArgumentException("User UID must not be blank.");
        }
        try {
            firebaseAuth.deleteUser(uid);
            log.debug("Deleted Firebase user '{}'.", uid);
        } catch (FirebaseAuthException ex) {
            throw new FirebaseOperationException(
                    "Failed to delete Firebase user '" + uid + "': " + ex.getMessage(), ex);
        }
    }
}
