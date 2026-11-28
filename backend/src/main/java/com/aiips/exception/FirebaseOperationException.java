package com.aiips.exception;

/**
 * Unchecked exception thrown when a Firebase or Google Cloud Storage
 * operation fails or is interrupted.
 */
public class FirebaseOperationException extends RuntimeException {

    public FirebaseOperationException(String message) {
        super(message);
    }

    public FirebaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
