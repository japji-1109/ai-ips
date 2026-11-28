# AI-IPS REST API Documentation

Base URL: `http://localhost:8080/api`
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`

## Authentication
All protected endpoints require a Firebase ID token passed in the HTTP `Authorization` header:
```http
Authorization: Bearer <FIREBASE_ID_TOKEN>
```
The backend verifies the token using `FirebaseAuth.verifyIdToken(...)` in `FirebaseTokenFilter` and enforces ownership and role (`CANDIDATE` / `ADMIN`) independently of the frontend.

---

## Endpoints

### Auth (`/api/auth`)
- `POST /api/auth/register` — Register a new `CANDIDATE` user in Firestore (`uid`, `email`, `displayName`).
- `POST /api/auth/sync` — Sync authenticated Firebase user with Firestore.
- `GET /api/auth/me` — Retrieve the currently authenticated user.

### Candidate Profiles (`/api/profiles`)
- `POST /api/profiles` — Create profile for current user.
- `GET /api/profiles/me` — Get current user's profile.
- `PUT /api/profiles/me` — Update current user's profile.
- `GET /api/profiles/{userId}` — Get profile by user ID (owner or admin).

### Question Categories (`/api/categories`)
- `GET /api/categories` — List all categories.
- `GET /api/categories/{id}` — Get category by ID.
- `POST /api/categories` — Create category *(Admin only)*.
- `PUT /api/categories/{id}` — Update category *(Admin only)*.
- `DELETE /api/categories/{id}` — Delete category *(Admin only)*.

### Interview Questions (`/api/questions`)
- `GET /api/questions/category/{categoryId}` — List questions for a category.
- `GET /api/questions/{id}` — Get question by ID.
- `POST /api/questions` — Create question *(Admin only)*.
- `PUT /api/questions/{id}` — Update question *(Admin only)*.
- `DELETE /api/questions/{id}` — Delete question *(Admin only)*.

### Interview Sessions (`/api/interviews`)
- `POST /api/interviews/start` — Start a new interview session (`categoryId`).
- `GET /api/interviews/{id}` — Get session details (owner or admin).
- `GET /api/interviews?limit=20&startAfter=<docId>` — List current user's sessions (paginated).
- `POST /api/interviews/{id}/complete` — Complete session, compute overall score, and record performance in a Firestore transaction.
- `POST /api/interviews/{id}/abandon` — Abandon an in-progress session.
- `GET /api/interviews/{id}/answers` — Get all answers for a session.
- `GET /api/interviews/{id}/feedback` — Get all feedback for a session.

### Answers (`/api`)
- `POST /api/interviews/{sessionId}/answers` — Submit an answer (`questionId`, `answerText`, optional `audioPath`, `duration`) and generate feedback.
- `GET /api/answers/{id}` — Get answer by ID (owner or admin).

### Feedback (`/api/feedback`)
- `GET /api/feedback/{id}` — Get feedback by ID.
- `GET /api/feedback/answer/{answerId}` — Get feedback for a specific answer.
- `GET /api/feedback/session/{sessionId}` — Get all feedback for a session.

### Performance & Dashboard (`/api/performance`)
- `GET /api/performance` — Get all performance records for current user.
- `GET /api/performance/category/{categoryId}` — Get performance records by category.
- `GET /api/performance/dashboard` — Get aggregated dashboard stats (`totalSessions`, `completedSessions`, `averageScore`, `totalPracticeTime`, `recentSessions`, `performanceByCategory`).

### Storage (`/api/storage`)
- `POST /api/storage/upload` — Multipart upload (`file`, `sessionId`) of interview audio (`.mp3`, `.wav`, `.webm`, `.ogg`, `.m4a`, max 50MB).
- `GET /api/storage/url?path=<storagePath>` — Get signed download URL for audio recording.

### Admin (`/api/admin`) — *Admin only*
- `GET /api/admin/users` — List all users.
- `GET /api/admin/sessions` — List all interview sessions.
- `PUT /api/admin/users/{uid}/role` — Update user role (`CANDIDATE` / `ADMIN`) and Firebase custom claims.
- `GET /api/admin/stats` — Get platform-wide statistics.
