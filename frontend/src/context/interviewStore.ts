import { create } from 'zustand';
import { interviewApi } from '@/services/interviewApi';
import { questionApi } from '@/services/questionApi';
import type { Answer, InterviewQuestion, InterviewSession } from '@/types';

export interface SubmitAnswerPayload {
  questionId: string;
  answerText: string;
  audioPath?: string | null;
  duration: number;
}

interface InterviewStoreState {
  currentSession: InterviewSession | null;
  currentQuestions: InterviewQuestion[];
  currentQuestionIndex: number;
  answers: Record<string, Answer>;
  isRecording: boolean;
  timeRemaining: number;
  loading: boolean;
  error: string | null;
  startSession: (categoryId: string) => Promise<InterviewSession>;
  loadSession: (sessionId: string) => Promise<void>;
  nextQuestion: () => void;
  previousQuestion: () => void;
  setQuestionIndex: (idx: number) => void;
  submitAnswer: (sessionId: string, payload: SubmitAnswerPayload) => Promise<Answer>;
  completeSession: (sessionId: string) => Promise<InterviewSession>;
  resetSession: () => void;
  setIsRecording: (isRecording: boolean) => void;
  setTimeRemaining: (seconds: number) => void;
  clearError: () => void;
}

function extractErrorMessage(err: unknown, fallback: string): string {
  if (err && typeof err === 'object' && 'message' in err && typeof err.message === 'string') {
    return err.message;
  }
  return fallback;
}

export const useInterviewStore = create<InterviewStoreState>((set, get) => ({
  currentSession: null,
  currentQuestions: [],
  currentQuestionIndex: 0,
  answers: {},
  isRecording: false,
  timeRemaining: 0,
  loading: false,
  error: null,

  startSession: async (categoryId: string) => {
    set({ loading: true, error: null });
    try {
      const session = await interviewApi.startSession(categoryId);
      const questions = await questionApi.getQuestionsByCategory(categoryId);
      const sortedQuestions = [...questions].sort((a, b) => a.order - b.order);
      set({
        currentSession: session,
        currentQuestions: sortedQuestions,
        currentQuestionIndex: 0,
        answers: {},
        isRecording: false,
        timeRemaining: sortedQuestions[0]?.timeLimit ?? 0,
        loading: false,
      });
      return session;
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to start interview session');
      set({ loading: false, error: message });
      throw err;
    }
  },

  loadSession: async (sessionId: string) => {
    set({ loading: true, error: null });
    try {
      const session = await interviewApi.getSession(sessionId);
      const [questions, existingAnswers] = await Promise.all([
        questionApi.getQuestionsByCategory(session.categoryId),
        interviewApi.getSessionAnswers(sessionId),
      ]);
      const sortedQuestions = [...questions].sort((a, b) => a.order - b.order);
      const answersMap = existingAnswers.reduce<Record<string, Answer>>((acc, answer) => {
        acc[answer.questionId] = answer;
        return acc;
      }, {});

      const firstUnansweredIdx = sortedQuestions.findIndex((q) => !answersMap[q.id]);
      const initialIndex = firstUnansweredIdx >= 0 ? firstUnansweredIdx : 0;

      set({
        currentSession: session,
        currentQuestions: sortedQuestions,
        currentQuestionIndex: initialIndex,
        answers: answersMap,
        isRecording: false,
        timeRemaining: sortedQuestions[initialIndex]?.timeLimit ?? 0,
        loading: false,
      });
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to load interview session');
      set({ loading: false, error: message });
      throw err;
    }
  },

  nextQuestion: () => {
    const { currentQuestionIndex, currentQuestions } = get();
    if (currentQuestionIndex < currentQuestions.length - 1) {
      const nextIdx = currentQuestionIndex + 1;
      set({
        currentQuestionIndex: nextIdx,
        isRecording: false,
        timeRemaining: currentQuestions[nextIdx]?.timeLimit ?? 0,
      });
    }
  },

  previousQuestion: () => {
    const { currentQuestionIndex, currentQuestions } = get();
    if (currentQuestionIndex > 0) {
      const prevIdx = currentQuestionIndex - 1;
      set({
        currentQuestionIndex: prevIdx,
        isRecording: false,
        timeRemaining: currentQuestions[prevIdx]?.timeLimit ?? 0,
      });
    }
  },

  setQuestionIndex: (idx: number) => {
    const { currentQuestions } = get();
    if (currentQuestions.length === 0) return;
    const clampedIdx = Math.max(0, Math.min(idx, currentQuestions.length - 1));
    set({
      currentQuestionIndex: clampedIdx,
      isRecording: false,
      timeRemaining: currentQuestions[clampedIdx]?.timeLimit ?? 0,
    });
  },

  submitAnswer: async (sessionId: string, payload: SubmitAnswerPayload) => {
    set({ loading: true, error: null });
    try {
      const answer = await interviewApi.submitAnswer(sessionId, payload);
      set((state) => {
        const updatedAnswers = {
          ...state.answers,
          [payload.questionId]: answer,
        };
        const updatedSession = state.currentSession
          ? {
              ...state.currentSession,
              answeredQuestions: Object.keys(updatedAnswers).length,
            }
          : null;

        return {
          answers: updatedAnswers,
          currentSession: updatedSession,
          loading: false,
        };
      });
      return answer;
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to submit answer');
      set({ loading: false, error: message });
      throw err;
    }
  },

  completeSession: async (sessionId: string) => {
    set({ loading: true, error: null });
    try {
      const completed = await interviewApi.completeSession(sessionId);
      set({
        currentSession: completed,
        isRecording: false,
        loading: false,
      });
      return completed;
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to complete interview session');
      set({ loading: false, error: message });
      throw err;
    }
  },

  resetSession: () =>
    set({
      currentSession: null,
      currentQuestions: [],
      currentQuestionIndex: 0,
      answers: {},
      isRecording: false,
      timeRemaining: 0,
      loading: false,
      error: null,
    }),

  setIsRecording: (isRecording: boolean) => set({ isRecording }),

  setTimeRemaining: (seconds: number) => set({ timeRemaining: Math.max(0, seconds) }),

  clearError: () => set({ error: null }),
}));
