package com.aiips.service;

import com.aiips.dto.AnswerDto;
import com.aiips.dto.FeedbackDto;
import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.request.SubmitAnswerRequest;
import com.aiips.exception.DuplicateResourceException;
import com.aiips.exception.ForbiddenException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.exception.ValidationException;
import com.aiips.integration.firebase.FirebaseStorageService;
import com.aiips.repository.AnswerRepository;
import com.aiips.repository.FeedbackRepository;
import com.aiips.repository.InterviewQuestionRepository;
import com.aiips.repository.InterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for submitting interview answers and generating automated AI-style feedback.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerService {

    private static final String STATUS_IN_PROGRESS = "in_progress";
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
            "of", "with", "by", "is", "are", "was", "were", "be", "been", "being",
            "it", "this", "that", "as", "from", "which", "who", "whom", "can", "will"
    );

    private final AnswerRepository answerRepository;
    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository questionRepository;
    private final FeedbackRepository feedbackRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final AiEvaluationService aiEvaluationService;

    /**
     * Submits an answer for an in-progress session, increments the session's answered count,
     * and generates and persists evaluation feedback.
     */
    public AnswerDto submitAnswer(String userId, String sessionId, SubmitAnswerRequest request) {
        InterviewSessionDto session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with ID: " + sessionId));

        if (!session.getUserId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to submit answers to this session");
        }
        if (!STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            throw new ValidationException("Cannot submit answer: session is not in progress");
        }

        InterviewQuestionDto question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question not found with ID: " + request.getQuestionId()));

        if (answerRepository.findBySessionIdAndQuestionId(sessionId, request.getQuestionId()).isPresent()) {
            throw new DuplicateResourceException(
                    "An answer has already been submitted for question '" + request.getQuestionId() + "' in this session");
        }

        String audioUrl = null;
        if (request.getAudioPath() != null && !request.getAudioPath().isBlank()) {
            audioUrl = firebaseStorageService.getSignedUrl(request.getAudioPath(), 60);
        }

        String now = Instant.now().toString();
        AnswerDto answer = AnswerDto.builder()
                .sessionId(sessionId)
                .questionId(question.getId())
                .userId(userId)
                .questionText(question.getText())
                .answerText(request.getAnswerText())
                .audioPath(request.getAudioPath())
                .audioUrl(audioUrl)
                .duration(request.getDuration())
                .submittedAt(now)
                .build();

        AnswerDto savedAnswer = answerRepository.save(answer);
        sessionRepository.update(sessionId, Map.of("answeredQuestions", session.getAnsweredQuestions() + 1));

        FeedbackDto feedback = aiEvaluationService.evaluateWithAi(
                savedAnswer.getId(), sessionId, userId, question, savedAnswer.getAnswerText());
        if (feedback == null) {
            feedback = evaluateAnswer(savedAnswer, question);
        }
        feedbackRepository.save(feedback);

        log.info("Submitted answer '{}' for session '{}' with feedback score {}",
                savedAnswer.getId(), sessionId, feedback.getScore());
        return savedAnswer;
    }

    public AnswerDto getAnswer(String answerId, String requesterUid, boolean isAdmin) {
        AnswerDto answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found with ID: " + answerId));
        if (!isAdmin && !answer.getUserId().equals(requesterUid)) {
            throw new ForbiddenException("You do not have permission to access this answer");
        }
        return answer;
    }

    public List<AnswerDto> getAnswersBySession(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }

    /**
     * Evaluates an answer on length, clarity, structure, and keyword overlap against
     * the question's expected answer, producing a score from 0 to 100.
     */
    private FeedbackDto evaluateAnswer(AnswerDto answer, InterviewQuestionDto question) {
        String text = answer.getAnswerText() != null ? answer.getAnswerText().trim() : "";
        String[] words = text.isEmpty() ? new String[0] : text.split("\\s+");
        int wordCount = words.length;

        List<String> strengths = new ArrayList<>();
        List<String> improvements = new ArrayList<>();

        // 1. Length score (0 - 30)
        double lengthScore;
        if (wordCount >= 80) {
            lengthScore = 30.0;
            strengths.add("Comprehensive and detailed response");
        } else if (wordCount >= 40) {
            lengthScore = 24.0;
            strengths.add("Good response depth");
        } else if (wordCount >= 15) {
            lengthScore = 16.0;
            improvements.add("Expand your answer with more concrete details and examples");
        } else {
            lengthScore = 8.0;
            improvements.add("Your answer is quite brief; aim for at least 40-80 words with supporting context");
        }

        // 2. Structure & clarity score (0 - 30)
        String[] sentences = text.split("[.!?]+");
        long nonEmptySentences = Arrays.stream(sentences)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .count();
        boolean hasStructureMarkers = text.toLowerCase(Locale.ROOT).matches(
                ".*\\b(first|second|finally|because|therefore|for example|specifically|additionally|however)\\b.*");

        double structureScore = 10.0;
        if (nonEmptySentences >= 3) {
            structureScore += 10.0;
            strengths.add("Clear multi-sentence flow");
        } else {
            improvements.add("Break your explanation into multiple clear sentences");
        }
        if (hasStructureMarkers) {
            structureScore += 10.0;
            strengths.add("Effective use of logical transitions and examples");
        } else {
            improvements.add("Use transition words or concrete examples (e.g., 'for example', 'because') to strengthen structure");
        }

        // 3. Keyword coverage against expectedAnswer (0 - 40)
        double keywordScore = evaluateKeywords(text, question.getExpectedAnswer(), strengths, improvements);

        double totalScore = Math.min(100.0, Math.max(0.0, Math.round((lengthScore + structureScore + keywordScore) * 100.0) / 100.0));

        if (strengths.isEmpty()) {
            strengths.add("Addressed the prompt directly");
        }
        if (improvements.isEmpty()) {
            improvements.add("Continue practicing concise delivery under timed conditions");
        }

        String overallComment = buildOverallComment(totalScore);

        return FeedbackDto.builder()
                .answerId(answer.getId())
                .sessionId(answer.getSessionId())
                .userId(answer.getUserId())
                .questionId(answer.getQuestionId())
                .score(totalScore)
                .strengths(strengths)
                .improvements(improvements)
                .overallComment(overallComment)
                .createdAt(Instant.now().toString())
                .build();
    }

    private double evaluateKeywords(
            String answerText,
            String expectedAnswer,
            List<String> strengths,
            List<String> improvements) {
        if (expectedAnswer == null || expectedAnswer.isBlank()) {
            return 28.0;
        }

        Set<String> expectedKeywords = extractKeywords(expectedAnswer);
        if (expectedKeywords.isEmpty()) {
            return 28.0;
        }

        Set<String> answerKeywords = extractKeywords(answerText);
        long matched = expectedKeywords.stream().filter(answerKeywords::contains).count();
        double ratio = (double) matched / expectedKeywords.size();

        if (ratio >= 0.6) {
            strengths.add("Strong coverage of key technical concepts");
        } else if (ratio >= 0.3) {
            strengths.add("Covered several relevant concepts");
            improvements.add("Incorporate more core terminology and key concepts from the topic");
        } else {
            improvements.add("Focus more closely on the key concepts expected for this question");
        }

        return Math.min(40.0, Math.round(ratio * 40.0 * 100.0) / 100.0);
    }

    private Set<String> extractKeywords(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ").split("\\s+"))
                .filter(w -> w.length() > 2 && !STOP_WORDS.contains(w))
                .collect(Collectors.toSet());
    }

    private String buildOverallComment(double score) {
        if (score >= 85.0) {
            return "Excellent response! Well-structured, thorough, and aligned with key concepts.";
        } else if (score >= 70.0) {
            return "Good response with solid clarity. Adding a bit more technical depth will make it stand out.";
        } else if (score >= 50.0) {
            return "Fair response. Focus on expanding key concepts and structuring your answer with examples.";
        } else {
            return "Needs improvement. Try to provide a more detailed, structured response covering the core concepts.";
        }
    }
}
