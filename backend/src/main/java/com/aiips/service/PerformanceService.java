package com.aiips.service;

import com.aiips.dto.DashboardStatsDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.PerformanceRecordDto;
import com.aiips.repository.InterviewSessionRepository;
import com.aiips.repository.PerformanceRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for recording performance metrics and computing dashboard analytics.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PerformanceService {

    private static final String STATUS_COMPLETED = "completed";
    private static final int RECENT_SESSIONS_LIMIT = 5;

    private final PerformanceRecordRepository performanceRepository;
    private final InterviewSessionRepository sessionRepository;

    /**
     * Persists a performance record for a completed interview session.
     */
    public PerformanceRecordDto recordPerformance(String userId, InterviewSessionDto session) {
        PerformanceRecordDto record = PerformanceRecordDto.builder()
                .userId(userId)
                .sessionId(session.getId())
                .categoryId(session.getCategoryId())
                .categoryName(session.getCategoryName())
                .score(session.getOverallScore())
                .totalQuestions(session.getTotalQuestions())
                .answeredQuestions(session.getAnsweredQuestions())
                .date(session.getCompletedAt() != null ? session.getCompletedAt() : Instant.now().toString())
                .duration(session.getDuration())
                .build();

        PerformanceRecordDto saved = performanceRepository.save(record);
        log.info("Recorded performance '{}' for user '{}' (session '{}')",
                saved.getId(), userId, session.getId());
        return saved;
    }

    public List<PerformanceRecordDto> getUserPerformance(String userId) {
        return performanceRepository.findByUserIdOrderByDate(userId);
    }

    public List<PerformanceRecordDto> getUserPerformanceByCategory(String userId, String categoryId) {
        return performanceRepository.findByUserIdAndCategoryId(userId, categoryId);
    }

    /**
     * Computes aggregated dashboard statistics for a user across all their sessions.
     */
    public DashboardStatsDto getDashboardStats(String userId) {
        List<InterviewSessionDto> allSessions = sessionRepository.findByUserId(userId);

        int totalSessions = allSessions.size();
        List<InterviewSessionDto> completed = allSessions.stream()
                .filter(s -> STATUS_COMPLETED.equalsIgnoreCase(s.getStatus()))
                .toList();

        int completedSessions = completed.size();
        double averageScore = completed.isEmpty()
                ? 0.0
                : Math.round(completed.stream()
                        .mapToDouble(InterviewSessionDto::getOverallScore)
                        .average()
                        .orElse(0.0) * 100.0) / 100.0;

        long totalPracticeTime = allSessions.stream()
                .mapToLong(InterviewSessionDto::getDuration)
                .sum();

        List<InterviewSessionDto> recentSessions = allSessions.stream()
                .sorted(Comparator.comparing(
                        (InterviewSessionDto s) -> s.getStartedAt() != null ? s.getStartedAt() : "",
                        Comparator.reverseOrder()))
                .limit(RECENT_SESSIONS_LIMIT)
                .toList();

        Map<String, Double> performanceByCategory = completed.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCategoryName() != null ? s.getCategoryName() : s.getCategoryId(),
                        LinkedHashMap::new,
                        Collectors.averagingDouble(InterviewSessionDto::getOverallScore)))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> Math.round(e.getValue() * 100.0) / 100.0,
                        (a, b) -> a,
                        LinkedHashMap::new));

        return DashboardStatsDto.builder()
                .totalSessions(totalSessions)
                .completedSessions(completedSessions)
                .averageScore(averageScore)
                .totalPracticeTime(totalPracticeTime)
                .recentSessions(recentSessions)
                .performanceByCategory(performanceByCategory)
                .build();
    }
}
