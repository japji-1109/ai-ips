package com.aiips.repository;

import com.aiips.dto.QuestionCategoryDto;
import com.aiips.integration.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Firestore repository for {@link QuestionCategoryDto} documents in the
 * {@code question_categories} collection.
 */
@Repository
@RequiredArgsConstructor
public class QuestionCategoryRepository {

    public static final String COLLECTION = "question_categories";

    private final FirestoreService firestoreService;

    public Optional<QuestionCategoryDto> findById(String id) {
        return firestoreService.getDocument(COLLECTION, id, QuestionCategoryDto.class);
    }

    public List<QuestionCategoryDto> findAll() {
        return firestoreService.getCollection(COLLECTION, QuestionCategoryDto.class);
    }

    public QuestionCategoryDto save(QuestionCategoryDto category) {
        if (category.getId() == null || category.getId().isBlank()) {
            String generatedId = firestoreService.createDocument(COLLECTION, category);
            category.setId(generatedId);
            firestoreService.setDocument(COLLECTION, generatedId, category);
        } else {
            firestoreService.setDocument(COLLECTION, category.getId(), category);
        }
        return category;
    }

    public void update(String id, Map<String, Object> updates) {
        firestoreService.updateDocument(COLLECTION, id, updates);
    }

    public void delete(String id) {
        firestoreService.deleteDocument(COLLECTION, id);
    }

    public boolean existsByName(String name) {
        return firestoreService.documentExists(COLLECTION, "name", name);
    }
}
