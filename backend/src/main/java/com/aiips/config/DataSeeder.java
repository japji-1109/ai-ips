package com.aiips.config;

import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.QuestionCategoryDto;
import com.aiips.repository.InterviewQuestionRepository;
import com.aiips.repository.QuestionCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Seeds initial interview categories and questions into Cloud Firestore on startup
 * when the {@code question_categories} collection is empty.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final QuestionCategoryRepository categoryRepository;
    private final InterviewQuestionRepository questionRepository;

    @Override
    public void run(String... args) {
        try {
            if (!categoryRepository.findAll().isEmpty()) {
                log.info("Firestore question_categories already populated — skipping seed.");
                return;
            }

            log.info("Seeding initial interview categories and questions into Cloud Firestore...");
            String now = Instant.now().toString();

            QuestionCategoryDto javaCat = categoryRepository.save(QuestionCategoryDto.builder()
                    .name("Java & Spring Boot")
                    .description("Core Java, JVM internals, Spring Security, and REST API design.")
                    .icon("☕")
                    .difficulty("medium")
                    .questionCount(3)
                    .createdAt(now)
                    .build());

            seedQuestions(javaCat.getId(), now, List.of(
                    q(javaCat.getId(), 1, "easy", 180,
                            "What is the difference between an interface and an abstract class in Java?",
                            "An interface defines a contract with abstract/default methods and supports multiple implementation, while an abstract class can hold state (instance fields), constructors, and partial implementation with single inheritance.",
                            "Mention multiple inheritance of types, state/fields, and constructors."),
                    q(javaCat.getId(), 2, "medium", 180,
                            "How does Spring Security process a stateless JWT or Firebase ID token on each request?",
                            "A custom OncePerRequestFilter extracts the Bearer token from the Authorization header, verifies its signature and claims, builds an Authentication object, and stores it in SecurityContextHolder for the request.",
                            "Walk through the filter chain, token verification, and SecurityContextHolder."),
                    q(javaCat.getId(), 3, "hard", 240,
                            "Explain how the JVM garbage collector manages heap generations and when you would tune it.",
                            "The heap is divided into Young (Eden, Survivor S0/S1) and Old generations; minor GC collects short-lived objects in Young Gen while major/full GC collects Old Gen. Tuning G1GC or ZGC targets pause-time or throughput SLAs.",
                            "Discuss Eden, Survivor spaces, Old Gen, and G1GC/ZGC pause-time goals.")
            ));

            QuestionCategoryDto reactCat = categoryRepository.save(QuestionCategoryDto.builder()
                    .name("React & TypeScript")
                    .description("Hooks, state management, rendering performance, and strict TypeScript patterns.")
                    .icon("⚛️")
                    .difficulty("medium")
                    .questionCount(3)
                    .createdAt(now)
                    .build());

            seedQuestions(reactCat.getId(), now, List.of(
                    q(reactCat.getId(), 1, "easy", 180,
                            "What are the rules of React Hooks and why do they matter?",
                            "Hooks must only be called at the top level of React function components or custom hooks, never inside loops, conditions, or nested functions, because React relies on call order to preserve state across renders.",
                            "Explain call-order indexing across re-renders."),
                    q(reactCat.getId(), 2, "medium", 180,
                            "How do you prevent unnecessary re-renders in a large React dashboard?",
                            "Use React.memo for pure child components, useMemo/useCallback for referential stability, colocate state close to where it is used, and virtualize long lists.",
                            "Give concrete examples of memoization and state colocation."),
                    q(reactCat.getId(), 3, "medium", 180,
                            "How do TypeScript generics improve API client and state store type safety?",
                            "Generics parameterize response wrappers like ApiResponse<T> and paginated types so callers get compile-time autocomplete and type checking without duplicating interfaces.",
                            "Reference ApiResponse<T> or reusable hook patterns.")
            ));

            QuestionCategoryDto sysCat = categoryRepository.save(QuestionCategoryDto.builder()
                    .name("System Design")
                    .description("Scalability, caching, NoSQL data modeling, and fault-tolerant architectures.")
                    .icon("🏗️")
                    .difficulty("hard")
                    .questionCount(2)
                    .createdAt(now)
                    .build());

            seedQuestions(sysCat.getId(), now, List.of(
                    q(sysCat.getId(), 1, "medium", 240,
                            "How would you design a scalable media upload and playback pipeline using Cloud Storage?",
                            "Clients upload directly or via signed URLs to object storage, store only metadata and storage paths in the NoSQL database, enforce size/MIME validation rules, and serve via signed URLs or CDN.",
                            "Separate metadata in Firestore from binary blobs in Cloud Storage."),
                    q(sysCat.getId(), 2, "hard", 300,
                            "When would you use Firestore transactions vs batched writes?",
                            "Use transactions when reads and conditional writes must be atomic (e.g., computing an aggregate score and updating a session), and batched writes for blind atomic multi-document writes.",
                            "Compare read-modify-write atomicity vs write-only atomicity.")
            ));

            QuestionCategoryDto behCat = categoryRepository.save(QuestionCategoryDto.builder()
                    .name("Behavioral & Leadership")
                    .description("STAR-method communication, conflict resolution, and ownership.")
                    .icon("🗣️")
                    .difficulty("easy")
                    .questionCount(2)
                    .createdAt(now)
                    .build());

            seedQuestions(behCat.getId(), now, List.of(
                    q(behCat.getId(), 1, "easy", 180,
                            "Tell me about a time you resolved a difficult production bug under time pressure.",
                            "Using the STAR method: describe the Situation, Task, specific debugging Actions you took (logs, reproducing, root-cause fix), and measurable Result.",
                            "Structure your answer clearly with Situation, Task, Action, and Result."),
                    q(behCat.getId(), 2, "medium", 180,
                            "Describe a disagreement with a teammate over an architectural decision and how you handled it.",
                            "Focus on objective trade-offs, prototyping or benchmarking options, active listening, and aligning on team goals.",
                            "Highlight data-driven discussion and collaboration.")
            ));

            log.info("Successfully seeded 4 categories and 10 interview questions into Cloud Firestore.");
        } catch (Exception ex) {
            log.warn("DataSeeder skipped or failed: {}", ex.getMessage());
        }
    }

    private void seedQuestions(String categoryId, String now, List<InterviewQuestionDto> questions) {
        for (InterviewQuestionDto q : questions) {
            q.setCategoryId(categoryId);
            q.setCreatedAt(now);
            questionRepository.save(q);
        }
    }

    private InterviewQuestionDto q(
            String categoryId,
            int order,
            String difficulty,
            int timeLimit,
            String text,
            String expectedAnswer,
            String tips) {
        return InterviewQuestionDto.builder()
                .categoryId(categoryId)
                .order(order)
                .difficulty(difficulty)
                .timeLimit(timeLimit)
                .text(text)
                .expectedAnswer(expectedAnswer)
                .tips(tips)
                .build();
    }
}
