# Requirement Traceability Matrix

| Requirement | Implementation | Status |
|---|---|---|
| React + Vite + TypeScript + Tailwind + Router + Axios + Zustand + Recharts + Lucide | `frontend/` (`package.json`, `src/pages/*`, `src/components/*`, `src/context/*`, `src/services/*`) | Implemented |
| Java 21 + Spring Boot + Maven + Spring Web + Spring Security + Validation + OpenAPI | `backend/pom.xml`, `backend/src/main/java/com/aiips/*` | Implemented |
| Cloud Firestore (8 collections, transactions, pagination) | `FirestoreService.java`, `repository/*.java`, `InterviewService.java` | Implemented |
| Firebase Authentication & Custom Claims / Token Verification | `authStore.ts`, `FirebaseTokenFilter.java`, `FirebaseAuthService.java`, `UserService.java` | Implemented |
| Firebase Storage for interview audio recordings | `AudioRecorder.tsx`, `useAudioRecorder.ts`, `StorageController.java`, `FirebaseStorageService.java` | Implemented |
| Firestore & Storage Security Rules | `backend/src/main/resources/firebase/firestore.rules`, `storage.rules`, `firestore.indexes.json` | Implemented |
| Voice Recording & Speech-to-Text Transcription | `useAudioRecorder.ts`, `AudioRecorder.tsx` (MediaRecorder + Web Speech API) | Implemented |
| AI Answer Evaluation | `AiEvaluationService.java` (Gemini API via `AI_API_KEY`) + `AnswerService.java` deterministic fallback | Implemented (External LLM requires `AI_API_KEY`) |
| JUnit 5 & Mockito Tests | `backend/src/test/java/com/aiips/*` | Implemented |
