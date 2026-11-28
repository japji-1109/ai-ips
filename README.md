# AI-IPS — AI-Based Interview Preparation System

An AI-powered mock interview preparation platform built with **React + TypeScript + Vite + Tailwind CSS**, **Spring Boot (Java 21)**, and **Firebase** (Authentication, Cloud Firestore, and Firebase Storage).

---

## Architecture

```text
React Frontend (Vite + TypeScript + Tailwind)
   │
   ├── Firebase Auth (Email/Password, ID Token)
   │
   └── Axios REST Client (Bearer <Firebase ID Token>)
           │
           ▼
Spring Boot Backend (Java 21 + Spring Security)
   │
   ├── FirebaseTokenFilter (verifies ID token via Firebase Admin SDK)
   ├── FirestoreService / Repositories ──► Cloud Firestore
   ├── FirebaseStorageService          ──► Firebase Storage (Audio)
   └── AiEvaluationService             ──► Gemini API (optional, falls back to heuristic scoring)
```

---

## Prerequisites

- **Java 21** (OpenJDK 21)
- **Maven 3.9+**
- **Node.js 20+** and **npm**
- A **Firebase project** with Authentication, Cloud Firestore, and Firebase Storage enabled

---

## Firebase Setup Guide

1. **Create a Firebase Project**
   - Go to [Firebase Console](https://console.firebase.google.com/) and create a project (e.g. `ai-ips-d6791`).

2. **Enable Firebase Authentication**
   - Navigate to **Build → Authentication → Get started**.
   - Under **Sign-in method**, enable **Email/Password**.

3. **Enable Cloud Firestore**
   - Navigate to **Build → Firestore Database → Create database**.
   - Choose your region and start in production mode.

4. **Enable Firebase Storage**
   - Navigate to **Build → Storage → Get started**.

5. **Register the Frontend Web App**
   - In **Project Settings → General → Your apps**, click **Add app (`</>`)**.
   - Copy the `firebaseConfig` values into `frontend/.env` (see `frontend/.env.example`).

6. **Generate Admin SDK Credentials for Spring Boot**
   - Go to **Project Settings → Service accounts → Generate new private key**.
   - Save the downloaded file as `backend/firebase-service-account.json` (never commit this file to Git).

7. **Deploy Security Rules & Indexes**
   - Rules and indexes are located in `backend/src/main/resources/firebase/`:
     - `firestore.rules`
     - `firestore.indexes.json`
     - `storage.rules`
   - Deploy via Firebase CLI:
     ```bash
     firebase deploy --only firestore:rules,firestore:indexes,storage
     ```

---

## Running Locally

### 1. Backend (Spring Boot)

```bash
cd backend
cp .env.example .env
# Edit .env with your FIREBASE_PROJECT_ID, FIREBASE_STORAGE_BUCKET, FIREBASE_CREDENTIALS_PATH, and optional AI_API_KEY
```

Ensure Java 21 is active (on macOS with Homebrew OpenJDK 21):
```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.13.1/libexec/openjdk.jdk/Contents/Home
export FIREBASE_PROJECT_ID=ai-ips-d6791
export FIREBASE_STORAGE_BUCKET=ai-ips-d6791.firebasestorage.app
export FIREBASE_CREDENTIALS_PATH=firebase-service-account.json
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`. Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

> **AI Evaluation Note:** If `AI_API_KEY` is not set, `AiEvaluationService` is inactive and `AnswerService` automatically uses its deterministic keyword/structure/length evaluator. Set `AI_API_KEY` (Gemini API key) to enable live LLM evaluation.

### 2. Frontend (React + Vite)

```bash
cd frontend
cp .env.example .env
# Fill in VITE_FIREBASE_* values from Firebase Console
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

---

## Project Structure

```text
ai-ips/
├── backend/
│   ├── src/main/java/com/aiips/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── integration/firebase/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── src/main/resources/
│       ├── application.yml
│       └── firebase/ (firestore.rules, firestore.indexes.json, storage.rules)
├── frontend/
│   └── src/
│       ├── components/
│       ├── context/
│       ├── hooks/
│       ├── pages/
│       ├── services/
│       └── types/
└── docs/
    ├── API_DOCUMENTATION.md
    ├── FIRESTORE_SCHEMA.md
    └── REQUIREMENT_TRACEABILITY.md
```
