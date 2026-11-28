package com.aiips.repository;

import com.aiips.dto.InterviewSessionDto;
import com.aiips.exception.FirebaseOperationException;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link InterviewSessionDto} documents in the
 * {@code interview_sessions} collection.
 */
@Repository
@RequiredArgsConstructor
public class InterviewSessionRepository {

    public static final String COLLECTION = "interview_sessions";

    private final FirestoreService firestoreService;

    public Optional<InterviewSessionDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, InterviewSessionDto.class);
    }

    public List<InterviewSessionDto> findByUserId(String userId) {
        return firestoreService.queryCollection(COLLECTION, "userId", userId, InterviewSessionDto.class);
    }

    public List<InterviewSessionDto> findByUserIdWithPagination(String userId, int limit, String startAfterDocId) {
        try {
            return firestoreService.queryWithPagination(
                    COLLECTION,
                    "userId",
                    userId,
                    "startedAt",
                    true,
                    limit,
                    startAfterDocId,
                    InterviewSessionDto.class);
        } catch (FirebaseOperationException ex) {
            Comparator<InterviewSessionDto> cmp = Comparator.comparing(
                    (InterviewSessionDto s) -> s.getStartedAt() != null ? s.getStartedAt() : "")
                    .reversed();
            var stream = findByUserId(userId).stream().sorted(cmp);
            if (limit > 0) {
                stream = stream.limit(limit);
            }
            return stream.toList();
        }
    }

    public InterviewSessionDto save(InterviewSessionDto session) {
        if (session.getId() == null || session.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, session);
            session.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, session);
        } else {
            firestoreService.setDocument(COLLECTION, session.getId(), session);
        }
        return session;
    }

    public void update(String id, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, id, updates);
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public List<InterviewSessionDto> findByUserIdAndStatus(String userId, String status) {
        return firestoreService.queryCollectionMultiple(
                COLLECTION,
                Map.of("userId", userId, "status", status),
                InterviewSessionDto.class);
    }

    public List<InterviewSessionDto> findAll() {
        return firestoreService.getCollection(COLLECTION, InterviewSessionDto.class);
    }
}
