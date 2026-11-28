package com.aiips.repository;

import com.aiips.dto.UserDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link UserDto} documents in the {@code users} collection.
 */
@Repository
@RequiredArgsConstructor
public class UserRepository {

    public static final String COLLECTION = "users";

    private final FirestoreService firestoreService;

    public Optional<UserDto> findByUid(String uid) {
        return firestoreService.getDocument(COLLECTION, uid, UserDto.class);
    }

    public Optional<UserDto> findByEmail(String email) {
        return firestoreService.queryCollection(COLLECTION, "email", email, UserDto.class)
                .stream()
                .findFirst();
    }

    public UserDto save(UserDto user) {
        if (user.getUid() == null || user.getUid().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, user);
            user.setUid(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, user);
        } else {
            firestoreService.setDocument(COLLECTION, user.getUid(), user);
        }
        return user;
    }

    public void update(String uid, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, uid, updates);
    }

    public void delete(String uid) {
        firestoreService.deleteDocument(COLLECTION, uid);
    }

    public boolean existsByEmail(String email) {
        return firestoreService.documentExists(COLLECTION, "email", email);
    }

    public List<UserDto> findAll() {
        return firestoreService.getCollection(COLLECTION, UserDto.class);
    }
}
