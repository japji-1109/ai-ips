package com.aiips.repository;

import com.aiips.dto.CandidateProfileDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link CandidateProfileDto} documents in the
 * {@code candidate_profiles} collection.
 */
@Repository
@RequiredArgsConstructor
public class CandidateProfileRepository {

    public static final String COLLECTION = "candidate_profiles";

    private final FirestoreService firestoreService;

    public Optional<CandidateProfileDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, CandidateProfileDto.class);
    }

    public Optional<CandidateProfileDto> findByUserId(String userId) {
        return firestoreService.queryCollection(COLLECTION, "userId", userId, CandidateProfileDto.class)
                .stream()
                .findFirst();
    }

    public CandidateProfileDto save(CandidateProfileDto profile) {
        if (profile.getId() == null || profile.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, profile);
            profile.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, profile);
        } else {
            firestoreService.setDocument(COLLECTION, profile.getId(), profile);
        }
        return profile;
    }

    public void update(String id, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, id, updates);
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public boolean existsByUserId(String userId) {
        return firestoreService.documentExists(COLLECTION, "userId", userId);
    }
}
