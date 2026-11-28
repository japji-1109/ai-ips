/* ==========================================================================
 * AI-IPS — Domain Type Definitions
 *
 * Central type definitions for every domain entity used throughout the
 * AI-IPS frontend application.
 * ========================================================================== */

/* -------------------------------- User --------------------------------- */

/** Roles available within the platform. */
export type UserRole = 'candidate' | 'admin';

/** Authenticated user record. */
export interface User {
  uid: string;
  email: string;
  displayName: string;
  role: UserRole;
  createdAt: string;
  updatedAt: string;
}

/* ------------------------- Candidate Profile --------------------------- */

/** Extended profile information for a candidate. */
export interface CandidateProfile {
  userId: string;
  fullName: string;
  email: string;
  phone: string;
  education: string;
  experience: string;
  skills: string[];
  targetRole: string;
  bio: string;
  avatarUrl: string;
  createdAt: string;
  updatedAt: string;
}

/* ------------------------ Question Category ----------------------------- */

/** A logical grouping of interview questions. */
export interface QuestionCategory {
  id: string;
  name: string;
  description: string;
  icon: string;
  questionCount: number;
  difficulty: QuestionDifficulty;
  createdAt: string;
}

/* ----------------------- Interview Question ----------------------------- */

/** Difficulty levels for interview questions. */
export type QuestionDifficulty = 'easy' | 'medium' | 'hard';

/** A single interview question within a category. */
export interface InterviewQuestion {
  id: string;
  categoryId: string;
  text: string;
  difficulty: QuestionDifficulty;
  expectedAnswer: string;
  tips: string[];
  timeLimit: number;
  order: number;
  createdAt: string;
}

/* ----------------------- Interview Session ------------------------------ */

/** Possible states an interview session can be in. */
export type SessionStatus = 'in_progress' | 'completed' | 'abandoned';

/** Represents a single interview practice session. */
export interface InterviewSession {
  id: string;
  userId: string;
  categoryId: string;
  categoryName: string;
  status: SessionStatus;
  startedAt: string;
  completedAt: string | null;
  totalQuestions: number;
  answeredQuestions: number;
  overallScore: number | null;
  duration: number | null;
}

/* ------------------------------ Answer --------------------------------- */

/** A candidate's answer to an interview question. */
export interface Answer {
  id: string;
  sessionId: string;
  questionId: string;
  userId: string;
  questionText: string;
  answerText: string;
  audioUrl: string | null;
  audioPath: string | null;
  duration: number;
  submittedAt: string;
}

/* ----------------------------- Feedback -------------------------------- */

/** AI-generated feedback for a single answer. */
export interface Feedback {
  id: string;
  answerId: string;
  sessionId: string;
  userId: string;
  questionId: string;
  score: number;
  strengths: string[];
  improvements: string[];
  overallComment: string;
  createdAt: string;
}

/* ----------------------- Performance Record ----------------------------- */

/** An aggregated performance record for analytics. */
export interface PerformanceRecord {
  id: string;
  userId: string;
  sessionId: string;
  categoryId: string;
  categoryName: string;
  score: number;
  totalQuestions: number;
  answeredQuestions: number;
  date: string;
  duration: number;
}

/* ----------------------- Dashboard Stats ------------------------------- */

/** Category-level performance breakdown shown on the dashboard. */
export interface CategoryPerformance {
  categoryId: string;
  categoryName: string;
  averageScore: number;
  sessionsCount: number;
}

/** Aggregated statistics displayed on the candidate dashboard. */
export interface DashboardStats {
  totalSessions: number;
  completedSessions: number;
  averageScore: number;
  totalPracticeTime: number;
  recentSessions: InterviewSession[];
  performanceByCategory: CategoryPerformance[];
}

/* ----------------------------- Auth State ------------------------------- */

/** Application-level authentication state. */
export interface AuthState {
  user: User | null;
  token: string | null;
  loading: boolean;
  error: string | null;
}

/* ---------------------- API Response Helpers ----------------------------- */

/** Generic paginated response wrapper. */
export interface PaginatedResponse<T> {
  data: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

/** Standard API success response. */
export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
}
