package com.aiips.repository;

import com.aiips.dto.FeedbackDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Firestore repository for {@link FeedbackDto} documents in the {@code feedback} collection.
 */
@Repository
@RequiredArgsConstructor
public class FeedbackRepository {

    public static final String COLLECTION = "feedback";

    private final FirestoreService firestoreService;

    public Optional<FeedbackDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, FeedbackDto.class);
    }

    public Optional<FeedbackDto> findByAnswerId(String answerId) {
        return firestoreService.queryCollection(COLLECTION, "answerId", answerId, FeedbackDto.class)
                .stream()
                .findFirst();
    }

    public List<FeedbackDto> findBySessionId(String sessionId) {
        return firestoreService.queryCollection(COLLECTION, "sessionId", sessionId, FeedbackDto.class);
    }

    public List<FeedbackDto> findByUserId(String userId) {
        return firestoreService.queryCollection(COLLECTION, "userId", userId, FeedbackDto.class);
    }

    public FeedbackDto save(FeedbackDto feedback) {
        if (feedback.getId() == null || feedback.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, feedback);
            feedback.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, feedback);
        } else {
            firestoreService.setDocument(COLLECTION, feedback.getId(), feedback);
        }
        return feedback;
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }
}
