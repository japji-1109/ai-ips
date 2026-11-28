package com.aiips.repository;

import com.aiips.dto.AnswerDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link AnswerDto} documents in the {@code answers} collection.
 */
@Repository
@RequiredArgsConstructor
public class AnswerRepository {

    public static final String COLLECTION = "answers";

    private final FirestoreService firestoreService;

    public Optional<AnswerDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, AnswerDto.class);
    }

    public List<AnswerDto> findBySessionId(String sessionId) {
        return firestoreService.queryCollection(COLLECTION, "sessionId", sessionId, AnswerDto.class);
    }

    public List<AnswerDto> findByUserId(String userId) {
        return firestoreService.queryCollection(COLLECTION, "userId", userId, AnswerDto.class);
    }

    public AnswerDto save(AnswerDto answer) {
        if (answer.getId() == null || answer.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, answer);
            answer.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, answer);
        } else {
            firestoreService.setDocument(COLLECTION, answer.getId(), answer);
        }
        return answer;
    }

    public void update(String id, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, id, updates);
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public Optional<AnswerDto> findBySessionIdAndQuestionId(String sessionId, String questionId) {
        return firestoreService.queryCollectionMultiple(
                        COLLECTION,
                        Map.of("sessionId", sessionId, "questionId", questionId),
                        AnswerDto.class)
                .stream()
                .findFirst();
    }
}
