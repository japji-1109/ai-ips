package com.aiips.service;

import com.aiips.dto.FeedbackDto;
import com.aiips.dto.InterviewQuestionDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Integrates with an external LLM API (Gemini) for answer evaluation when {@code ai.api-key} is configured.
 * Returns {@code null} when no API key is configured so callers can fall back to deterministic scoring.
 */
@Slf4j
@Service
public class AiEvaluationService {

    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public AiEvaluationService(
            @Value("${ai.api-key:}") String apiKey,
            @Value("${ai.model:gemini-2.0-flash}") String model,
            ObjectMapper objectMapper) {
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    /**
     * Evaluates a candidate's answer using the configured Gemini API.
     * Returns null if AI_API_KEY is not set or if the external call fails.
     */
    public FeedbackDto evaluateWithAi(
            String answerId,
            String sessionId,
            String userId,
            InterviewQuestionDto question,
            String answerText) {
        if (!isConfigured()) {
            log.debug("AI_API_KEY is not configured; using deterministic fallback evaluator.");
            return null;
        }

        String prompt = """
                You are an expert technical interviewer. Evaluate the candidate's answer and respond ONLY with valid JSON matching:
                {"score": <number 0-100>, "strengths": [<strings>], "improvements": [<strings>], "overallComment": "<string>"}

                Question: %s
                Expected Answer / Key Points: %s
                Candidate Answer: %s
                """.formatted(
                question.getText(),
                question.getExpectedAnswer() != null ? question.getExpectedAnswer() : "N/A",
                answerText
        );

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + model + ":generateContent?key=" + apiKey;

            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            String rawResponse = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(rawResponse);
            String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
            String cleanedJson = text.replaceAll("(?s)^```json\\s*|\\s*```$", "").trim();
            JsonNode parsed = objectMapper.readTree(cleanedJson);

            double score = Math.min(100.0, Math.max(0.0, parsed.path("score").asDouble(70.0)));
            List<String> strengths = new ArrayList<>();
            parsed.path("strengths").forEach(n -> strengths.add(n.asText()));
            List<String> improvements = new ArrayList<>();
            parsed.path("improvements").forEach(n -> improvements.add(n.asText()));
            String comment = parsed.path("overallComment").asText("Evaluated by AI.");

            return FeedbackDto.builder()
                    .answerId(answerId)
                    .sessionId(sessionId)
                    .userId(userId)
                    .questionId(question.getId())
                    .score(score)
                    .strengths(strengths)
                    .improvements(improvements)
                    .overallComment(comment)
                    .createdAt(Instant.now().toString())
                    .build();
        } catch (Exception ex) {
            log.warn("External AI evaluation failed ({}); falling back to deterministic evaluator.", ex.getMessage());
            return null;
        }
    }
}
