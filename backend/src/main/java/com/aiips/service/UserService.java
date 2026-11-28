package com.aiips.service;

import com.aiips.dto.UserDto;
import com.aiips.exception.DuplicateResourceException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.exception.ValidationException;
import com.aiips.integration.firebase.FirebaseAuthService;
import com.aiips.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Service for managing user accounts, synchronization with Firebase Auth,
 * and role administration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String DEFAULT_ROLE = "CANDIDATE";
    private static final Set<String> VALID_ROLES = Set.of("CANDIDATE", "ADMIN");

    private final UserRepository userRepository;
    private final FirebaseAuthService firebaseAuthService;

    /**
     * Registers a new candidate user after checking for duplicate UID or email.
     */
    public UserDto registerUser(String uid, String email, String displayName) {
        if (uid == null || uid.isBlank()) {
            throw new ValidationException("User UID is required");
        }
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required");
        }

        if (userRepository.findByUid(uid).isPresent()) {
            throw new DuplicateResourceException("User with UID '" + uid + "' already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User with email '" + email + "' already exists");
        }

        String now = Instant.now().toString();
        UserDto user = UserDto.builder()
                .uid(uid)
                .email(email)
                .displayName(displayName != null && !displayName.isBlank() ? displayName : email)
                .role(DEFAULT_ROLE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        UserDto saved = userRepository.save(user);
        log.info("Registered new user '{}' ({})", saved.getUid(), saved.getEmail());
        return saved;
    }

    /**
     * Returns an existing user by UID or creates a new CANDIDATE user if not found.
     */
    public UserDto syncUser(String uid, String email, String displayName) {
        if (uid == null || uid.isBlank()) {
            throw new ValidationException("User UID is required");
        }

        return userRepository.findByUid(uid)
                .orElseGet(() -> {
                    String now = Instant.now().toString();
                    String resolvedName = (displayName != null && !displayName.isBlank())
                            ? displayName
                            : (email != null ? email : uid);
                    UserDto newUser = UserDto.builder()
                            .uid(uid)
                            .email(email)
                            .displayName(resolvedName)
                            .role(DEFAULT_ROLE)
                            .createdAt(now)
                            .updatedAt(now)
                            .build();
                    UserDto saved = userRepository.save(newUser);
                    log.info("Synced new user '{}' ({})", saved.getUid(), saved.getEmail());
                    return saved;
                });
    }

    public UserDto getUserByUid(String uid) {
        return userRepository.findByUid(uid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with UID: " + uid));
    }

    public UserDto getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Partially updates mutable user fields and refreshes {@code updatedAt}.
     */
    public UserDto updateUser(String uid, Map<String, Object> updates) {
        getUserByUid(uid);
        if (updates == null || updates.isEmpty()) {
            throw new ValidationException("Update payload must not be empty");
        }

        Map<String, Object> sanitized = new HashMap<>(updates);
        sanitized.remove("uid");
        sanitized.remove("createdAt");
        sanitized.put("updatedAt", Instant.now().toString());

        userRepository.update(uid, sanitized);
        log.info("Updated user '{}'", uid);
        return getUserByUid(uid);
    }

    public void deleteUser(String uid) {
        getUserByUid(uid);
        userRepository.delete(uid);
        log.info("Deleted user '{}'", uid);
    }

    /**
     * Validates and updates a user's role in both Firestore and Firebase Auth custom claims.
     */
    public UserDto updateUserRole(String uid, String role) {
        if (role == null || role.isBlank()) {
            throw new ValidationException("Role is required");
        }
        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);
        if (!VALID_ROLES.contains(normalizedRole)) {
            throw new ValidationException("Invalid role '" + role + "'. Allowed roles: " + VALID_ROLES);
        }

        getUserByUid(uid);
        userRepository.update(uid, Map.of(
                "role", normalizedRole,
                "updatedAt", Instant.now().toString()
        ));
        firebaseAuthService.setCustomClaims(uid, Map.of("role", normalizedRole));
        log.info("Updated role for user '{}' to '{}'", uid, normalizedRole);
        return getUserByUid(uid);
    }
}
