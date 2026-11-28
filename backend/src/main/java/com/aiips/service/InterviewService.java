package com.aiips.service;

import com.aiips.dto.AnswerDto;
import com.aiips.dto.FeedbackDto;
import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.PerformanceRecordDto;
import com.aiips.dto.QuestionCategoryDto;
import com.aiips.dto.request.StartSessionRequest;
import com.aiips.exception.ForbiddenException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.exception.ValidationException;
import com.aiips.integration.firebase.FirestoreService;
import com.aiips.repository.AnswerRepository;
import com.aiips.repository.FeedbackRepository;
import com.aiips.repository.InterviewQuestionRepository;
import com.aiips.repository.InterviewSessionRepository;
import com.aiips.repository.PerformanceRecordRepository;
import com.aiips.repository.QuestionCategoryRepository;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Service for managing mock interview sessions, lifecycle transitions,
 * and session-level answers/feedback retrieval.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewService {

    private static final String STATUS_IN_PROGRESS = "in_progress";
    private static final String STATUS_COMPLETED = "completed";
    private static final String STATUS_ABANDONED = "abandoned";
    private static final int DEFAULT_PAGE_LIMIT = 20;

    private final InterviewSessionRepository sessionRepository;
    private final QuestionCategoryRepository categoryRepository;
    private final InterviewQuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final FeedbackRepository feedbackRepository;
    private final FirestoreService firestoreService;
    private final Firestore firestore;

    /**
     * Starts a new interview session for the specified category.
     */
    public InterviewSessionDto startSession(String userId, StartSessionRequest request) {
        QuestionCategoryDto category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + request.getCategoryId()));

        List<InterviewQuestionDto> questions = questionRepository.findByCategoryId(category.getId());
        if (questions.isEmpty()) {
            throw new ValidationException("Cannot start session: no questions found in category '" + category.getName() + "'");
        }

        InterviewSessionDto session = InterviewSessionDto.builder()
                .userId(userId)
                .categoryId(category.getId())
                .categoryName(category.getName())
                .status(STATUS_IN_PROGRESS)
                .startedAt(Instant.now().toString())
                .totalQuestions(questions.size())
                .answeredQuestions(0)
                .overallScore(0.0)
                .duration(0L)
                .build();

        InterviewSessionDto saved = sessionRepository.save(session);
        log.info("Started interview session '{}' for user '{}' in category '{}'",
                saved.getId(), userId, category.getName());
        return saved;
    }

    public InterviewSessionDto getSession(String sessionId, String requesterUid, boolean isAdmin) {
        InterviewSessionDto session = findSessionOrThrow(sessionId);
        verifyAccess(session, requesterUid, isAdmin);
        return session;
    }

    public List<InterviewSessionDto> getUserSessions(String userId, int limit, String startAfter) {
        int effectiveLimit = limit > 0 ? limit : DEFAULT_PAGE_LIMIT;
        return sessionRepository.findByUserIdWithPagination(userId, effectiveLimit, startAfter);
    }

    public List<InterviewSessionDto> getAllSessions() {
        return sessionRepository.findAll();
    }

    /**
     * Completes an in-progress session, computes its overall score from feedback,
     * and atomically updates the session and creates a {@link PerformanceRecordDto}
     * inside a Firestore transaction.
     */
    public InterviewSessionDto completeSession(String sessionId, String userId) {
        InterviewSessionDto session = findSessionOrThrow(sessionId);
        if (!session.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to complete this session");
        }
        if (!STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            throw new ValidationException("Session '" + sessionId + "' is not in progress");
        }

        List<FeedbackDto> feedbackList = feedbackRepository.findBySessionId(sessionId);
        double overallScore = feedbackList.isEmpty()
                ? 0.0
                : Math.round(feedbackList.stream()
                        .mapToDouble(FeedbackDto::getScore)
                        .average()
                        .orElse(0.0) * 100.0) / 100.0;

        String completedAt = Instant.now().toString();
        long durationSeconds = computeDurationSeconds(session.getStartedAt(), completedAt);

        DocumentReference sessionRef = firestore.collection(InterviewSessionRepository.COLLECTION).document(sessionId);
        DocumentReference perfRef = firestore.collection(PerformanceRecordRepository.COLLECTION).document();

        PerformanceRecordDto performanceRecord = PerformanceRecordDto.builder()
                .id(perfRef.getId())
                .userId(userId)
                .sessionId(sessionId)
                .categoryId(session.getCategoryId())
                .categoryName(session.getCategoryName())
                .score(overallScore)
                .totalQuestions(session.getTotalQuestions())
                .answeredQuestions(session.getAnsweredQuestions())
                .date(completedAt)
                .duration(durationSeconds)
                .build();

        firestoreService.runTransaction(transaction -> {
            transaction.update(sessionRef, Map.of(
                    "status", STATUS_COMPLETED,
                    "completedAt", completedAt,
                    "overallScore", overallScore,
                    "duration", durationSeconds
            ));
            transaction.set(perfRef, performanceRecord);
            return null;
        });

        log.info("Completed session '{}' for user '{}' with score {}", sessionId, userId, overallScore);
        return findSessionOrThrow(sessionId);
    }

    /**
     * Marks an in-progress session as abandoned.
     */
    public InterviewSessionDto abandonSession(String sessionId, String userId) {
        InterviewSessionDto session = findSessionOrThrow(sessionId);
        if (!session.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to abandon this session");
        }
        if (!STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            throw new ValidationException("Session '" + sessionId + "' is not in progress");
        }

        String completedAt = Instant.now().toString();
        long durationSeconds = computeDurationSeconds(session.getStartedAt(), completedAt);

        sessionRepository.update(sessionId, Map.of(
                "status", STATUS_ABANDONED,
                "completedAt", completedAt,
                "duration", durationSeconds
        ));

        log.info("Abandoned session '{}' for user '{}'", sessionId, userId);
        return findSessionOrThrow(sessionId);
    }

    public List<AnswerDto> getSessionAnswers(String sessionId, String requesterUid, boolean isAdmin) {
        getSession(sessionId, requesterUid, isAdmin);
        return answerRepository.findBySessionId(sessionId);
    }

    public List<FeedbackDto> getSessionFeedback(String sessionId, String requesterUid, boolean isAdmin) {
        getSession(sessionId, requesterUid, isAdmin);
        return feedbackRepository.findBySessionId(sessionId);
    }

    private InterviewSessionDto findSessionOrThrow(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with ID: " + sessionId));
    }

    private void verifyAccess(InterviewSessionDto session, String requesterUid, boolean isAdmin) {
        if (!isAdmin && !session.getUserId().equals(requesterUid)) {
            throw new ForbiddenException("You do not have permission to access this interview session");
        }
    }

    private long computeDurationSeconds(String startedAt, String completedAt) {
        try {
            Instant start = Instant.parse(startedAt);
            Instant end = Instant.parse(completedAt);
            return Math.max(0L, Duration.between(start, end).getSeconds());
        } catch (Exception ex) {
            return 0L;
        }
    }
}
