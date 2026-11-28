package com.aiips.service;

import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.QuestionCategoryDto;
import com.aiips.dto.request.CreateCategoryRequest;
import com.aiips.dto.request.CreateQuestionRequest;
import com.aiips.exception.DuplicateResourceException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.exception.ValidationException;
import com.aiips.repository.InterviewQuestionRepository;
import com.aiips.repository.QuestionCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Service for managing question categories and interview questions.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private static final Set<String> VALID_DIFFICULTIES = Set.of("easy", "medium", "hard");

    private final QuestionCategoryRepository categoryRepository;
    private final InterviewQuestionRepository questionRepository;

    public List<QuestionCategoryDto> getAllCategories() {
        return categoryRepository.findAll();
    }

    public QuestionCategoryDto getCategoryById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }

    public QuestionCategoryDto createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category already exists with name: " + request.getName());
        }

        QuestionCategoryDto category = QuestionCategoryDto.builder()
                .name(request.getName())
                .description(request.getDescription())
                .icon(request.getIcon())
                .difficulty(request.getDifficulty())
                .questionCount(0)
                .createdAt(Instant.now().toString())
                .build();

        QuestionCategoryDto saved = categoryRepository.save(category);
        log.info("Created question category '{}' ({})", saved.getName(), saved.getId());
        return saved;
    }

    public QuestionCategoryDto updateCategory(String id, Map<String, Object> updates) {
        getCategoryById(id);
        if (updates == null || updates.isEmpty()) {
            throw new ValidationException("Update payload must not be empty");
        }

        Map<String, Object> sanitized = new HashMap<>(updates);
        sanitized.remove("id");
        sanitized.remove("createdAt");

        categoryRepository.update(id, sanitized);
        log.info("Updated question category '{}'", id);
        return getCategoryById(id);
    }

    public void deleteCategory(String id) {
        getCategoryById(id);
        categoryRepository.delete(id);
        log.info("Deleted question category '{}'", id);
    }

    public List<InterviewQuestionDto> getQuestionsByCategory(String categoryId) {
        getCategoryById(categoryId);
        List<InterviewQuestionDto> questions = questionRepository.findByCategoryId(categoryId);
        questions.sort(Comparator.comparingInt(InterviewQuestionDto::getOrder));
        return questions;
    }

    public InterviewQuestionDto getQuestionById(String id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + id));
    }

    /**
     * Creates a question in an existing category and increments the category's {@code questionCount}.
     */
    public InterviewQuestionDto createQuestion(CreateQuestionRequest request) {
        QuestionCategoryDto category = getCategoryById(request.getCategoryId());
        String difficulty = request.getDifficulty().trim().toLowerCase(Locale.ROOT);
        if (!VALID_DIFFICULTIES.contains(difficulty)) {
            throw new ValidationException(
                    "Invalid difficulty '" + request.getDifficulty() + "'. Allowed: " + VALID_DIFFICULTIES);
        }

        InterviewQuestionDto question = InterviewQuestionDto.builder()
                .categoryId(request.getCategoryId())
                .text(request.getText())
                .difficulty(difficulty)
                .expectedAnswer(request.getExpectedAnswer())
                .tips(request.getTips())
                .timeLimit(request.getTimeLimit() > 0 ? request.getTimeLimit() : 120)
                .order(request.getOrder())
                .createdAt(Instant.now().toString())
                .build();

        InterviewQuestionDto saved = questionRepository.save(question);
        categoryRepository.update(category.getId(), Map.of("questionCount", category.getQuestionCount() + 1));
        log.info("Created question '{}' in category '{}'", saved.getId(), category.getId());
        return saved;
    }

    public InterviewQuestionDto updateQuestion(String id, Map<String, Object> updates) {
        getQuestionById(id);
        if (updates == null || updates.isEmpty()) {
            throw new ValidationException("Update payload must not be empty");
        }

        Map<String, Object> sanitized = new HashMap<>(updates);
        sanitized.remove("id");
        sanitized.remove("createdAt");

        questionRepository.update(id, sanitized);
        log.info("Updated question '{}'", id);
        return getQuestionById(id);
    }

    /**
     * Deletes a question and decrements its parent category's {@code questionCount}.
     */
    public void deleteQuestion(String id) {
        InterviewQuestionDto question = getQuestionById(id);
        questionRepository.delete(id);

        categoryRepository.findById(question.getCategoryId()).ifPresent(category -> {
            int updatedCount = Math.max(0, category.getQuestionCount() - 1);
            categoryRepository.update(category.getId(), Map.of("questionCount", updatedCount));
        });
        log.info("Deleted question '{}'", id);
    }
}
