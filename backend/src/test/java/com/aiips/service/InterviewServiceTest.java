package com.aiips.service;

import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.QuestionCategoryDto;
import com.aiips.dto.request.StartSessionRequest;
import com.aiips.exception.ValidationException;
import com.aiips.integration.firebase.FirestoreService;
import com.aiips.repository.AnswerRepository;
import com.aiips.repository.FeedbackRepository;
import com.aiips.repository.InterviewQuestionRepository;
import com.aiips.repository.InterviewSessionRepository;
import com.aiips.repository.QuestionCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock
    private InterviewSessionRepository sessionRepository;
    @Mock
    private QuestionCategoryRepository categoryRepository;
    @Mock
    private InterviewQuestionRepository questionRepository;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private FeedbackRepository feedbackRepository;
    @Mock
    private PerformanceService performanceService;
    @Mock
    private FirestoreService firestoreService;

    @InjectMocks
    private InterviewService interviewService;

    @Test
    void startSession_success() {
        QuestionCategoryDto category = QuestionCategoryDto.builder()
                .id("cat-1")
                .name("Java")
                .build();
        InterviewQuestionDto q1 = InterviewQuestionDto.builder()
                .id("q-1")
                .categoryId("cat-1")
                .text("Explain JVM")
                .build();

        when(categoryRepository.findById("cat-1")).thenReturn(Optional.of(category));
        when(questionRepository.findByCategoryId("cat-1")).thenReturn(List.of(q1));
        when(sessionRepository.save(any(InterviewSessionDto.class))).thenAnswer(inv -> {
            InterviewSessionDto s = inv.getArgument(0);
            s.setId("sess-1");
            return s;
        });

        StartSessionRequest req = new StartSessionRequest();
        req.setCategoryId("cat-1");

        InterviewSessionDto result = interviewService.startSession("uid-1", req);

        assertThat(result.getId()).isEqualTo("sess-1");
        assertThat(result.getStatus()).isEqualTo("in_progress");
        assertThat(result.getTotalQuestions()).isEqualTo(1);
    }

    @Test
    void startSession_noQuestions_throwsValidationException() {
        QuestionCategoryDto category = QuestionCategoryDto.builder()
                .id("cat-1")
                .name("Empty")
                .build();
        when(categoryRepository.findById("cat-1")).thenReturn(Optional.of(category));
        when(questionRepository.findByCategoryId("cat-1")).thenReturn(List.of());

        StartSessionRequest req = new StartSessionRequest();
        req.setCategoryId("cat-1");

        assertThatThrownBy(() -> interviewService.startSession("uid-1", req))
                .isInstanceOf(ValidationException.class);
    }
}
