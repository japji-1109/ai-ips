# Cloud Firestore Schema

AI-IPS uses Cloud Firestore as its primary NoSQL database with 8 collections.

## Collections

### 1. `users`
- **Document ID:** Firebase Auth `uid`
- **Fields:** `uid` (string), `email` (string), `displayName` (string), `role` (`CANDIDATE` | `ADMIN`), `createdAt` (ISO string), `updatedAt` (ISO string)

### 2. `candidate_profiles`
- **Document ID:** Auto-generated
- **Fields:** `id`, `userId` (ref -> `users.uid`), `fullName`, `email`, `phone`, `education`, `experience`, `skills` (array of strings), `targetRole`, `bio`, `avatarUrl`, `createdAt`, `updatedAt`

### 3. `question_categories`
- **Document ID:** Auto-generated
- **Fields:** `id`, `name`, `description`, `icon`, `questionCount` (number), `difficulty`, `createdAt`

### 4. `interview_questions`
- **Document ID:** Auto-generated
- **Fields:** `id`, `categoryId` (ref -> `question_categories.id`), `text`, `difficulty` (`easy` | `medium` | `hard`), `expectedAnswer`, `tips`, `timeLimit` (seconds), `order` (number), `createdAt`

### 5. `interview_sessions`
- **Document ID:** Auto-generated
- **Fields:** `id`, `userId` (ref -> `users.uid`), `categoryId` (ref -> `question_categories.id`), `categoryName`, `status` (`in_progress` | `completed` | `abandoned`), `startedAt`, `completedAt`, `totalQuestions`, `answeredQuestions`, `overallScore`, `duration`

### 6. `answers`
- **Document ID:** Auto-generated
- **Fields:** `id`, `sessionId` (ref -> `interview_sessions.id`), `questionId` (ref -> `interview_questions.id`), `userId` (ref -> `users.uid`), `questionText`, `answerText`, `audioUrl`, `audioPath` (Firebase Storage path), `duration`, `submittedAt`

### 7. `feedback`
- **Document ID:** Auto-generated
- **Fields:** `id`, `answerId` (ref -> `answers.id`), `sessionId` (ref -> `interview_sessions.id`), `userId` (ref -> `users.uid`), `questionId` (ref -> `interview_questions.id`), `score` (0–100), `strengths` (array), `improvements` (array), `overallComment`, `createdAt`

### 8. `performance_records`
- **Document ID:** Auto-generated
- **Fields:** `id`, `userId` (ref -> `users.uid`), `sessionId` (ref -> `interview_sessions.id`), `categoryId` (ref -> `question_categories.id`), `categoryName`, `score`, `totalQuestions`, `answeredQuestions`, `date`, `duration`

## Composite Indexes
Defined in `backend/src/main/resources/firebase/firestore.indexes.json` for paginated session history, per-session answer/feedback lookups, category question ordering, and user performance analytics.
