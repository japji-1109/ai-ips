package com.aiips.repository;

import com.aiips.dto.InterviewQuestionDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link InterviewQuestionDto} documents in the
 * {@code interview_questions} collection.
 */
@Repository
@RequiredArgsConstructor
public class InterviewQuestionRepository {

    public static final String COLLECTION = "interview_questions";

    private final FirestoreService firestoreService;

    public Optional<InterviewQuestionDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, InterviewQuestionDto.class);
    }

    public List<InterviewQuestionDto> findByCategoryId(String categoryId) {
        return firestoreService.queryCollection(COLLECTION, "categoryId", categoryId, InterviewQuestionDto.class);
    }

    public List<InterviewQuestionDto> findByCategoryIdAndDifficulty(String categoryId, String difficulty) {
        return firestoreService.queryCollectionMultiple(
                COLLECTION,
                Map.of("categoryId", categoryId, "difficulty", difficulty),
                InterviewQuestionDto.class);
    }

    public InterviewQuestionDto save(InterviewQuestionDto question) {
        if (question.getId() == null || question.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, question);
            question.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, question);
        } else {
            firestoreService.setDocument(COLLECTION, question.getId(), question);
        }
        return question;
    }

    public void update(String id, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, id, updates);
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public long countByCategoryId(String categoryId) {
        return findByCategoryId(categoryId).size();
    }
}
