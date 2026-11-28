package com.aiips.security;

import com.aiips.exception.ForbiddenException;
import com.aiips.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility for accessing the currently authenticated Firebase user and
 * enforcing role/ownership checks.
 */
public final class CurrentUser {

    private static final String ADMIN_ROLE = "ADMIN";

    private CurrentUser() {
    }

    /**
     * Returns the {@link FirebaseUserDetails} of the currently authenticated user.
     *
     * @throws UnauthorizedException if no authenticated user is present in the security context
     */
    public static FirebaseUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof FirebaseUserDetails userDetails)) {
            throw new UnauthorizedException("User is not authenticated");
        }
        return userDetails;
    }

    /**
     * Returns the Firebase UID of the currently authenticated user.
     */
    public static String getCurrentUid() {
        return getCurrentUser().getUid();
    }

    /**
     * Returns {@code true} if the currently authenticated user has the {@code ADMIN} role.
     */
    public static boolean isAdmin() {
        return ADMIN_ROLE.equalsIgnoreCase(getCurrentUser().getRole());
    }

    /**
     * Ensures the current user has the {@code ADMIN} role.
     *
     * @throws ForbiddenException if the current user is not an administrator
     */
    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new ForbiddenException("Administrator privileges are required");
        }
    }

    /**
     * Ensures the current user either owns the target resource or has the {@code ADMIN} role.
     *
     * @param resourceUserId the owner UID of the target resource
     * @throws ForbiddenException if the current user is neither the owner nor an administrator
     */
    public static void requireOwnerOrAdmin(String resourceUserId) {
        if (!isAdmin() && !getCurrentUid().equals(resourceUserId)) {
            throw new ForbiddenException("You do not have permission to access this resource");
        }
    }
}
