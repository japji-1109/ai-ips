import api from '@/services/api';
import type { Answer, ApiResponse, Feedback, InterviewSession } from '@/types';

export interface SubmitAnswerRequestPayload {
  questionId: string;
  answerText: string;
  audioPath?: string | null;
  duration: number;
}

export interface SessionResults {
  session: InterviewSession;
  answers: Answer[];
  feedbacks: Feedback[];
}

export const interviewApi = {
  startSession: async (categoryId: string): Promise<InterviewSession> => {
    const response = await api.post<ApiResponse<InterviewSession>>('/interviews/start', {
      categoryId,
    });
    return response.data.data;
  },

  getUserSessions: async (): Promise<InterviewSession[]> => {
    const response = await api.get<ApiResponse<InterviewSession[]>>('/interviews');
    return response.data.data;
  },

  getSession: async (sessionId: string): Promise<InterviewSession> => {
    const response = await api.get<ApiResponse<InterviewSession>>(`/interviews/${sessionId}`);
    return response.data.data;
  },

  getSessionAnswers: async (sessionId: string): Promise<Answer[]> => {
    const response = await api.get<ApiResponse<Answer[]>>(`/interviews/${sessionId}/answers`);
    return response.data.data;
  },

  submitAnswer: async (
    sessionId: string,
    payload: SubmitAnswerRequestPayload,
  ): Promise<Answer> => {
    const response = await api.post<ApiResponse<Answer>>(
      `/interviews/${sessionId}/answers`,
      payload,
    );
    return response.data.data;
  },

  completeSession: async (sessionId: string): Promise<InterviewSession> => {
    const response = await api.post<ApiResponse<InterviewSession>>(
      `/interviews/${sessionId}/complete`,
    );
    return response.data.data;
  },

  abandonSession: async (sessionId: string): Promise<InterviewSession> => {
    const response = await api.post<ApiResponse<InterviewSession>>(
      `/interviews/${sessionId}/abandon`,
    );
    return response.data.data;
  },

  getSessionResults: async (sessionId: string): Promise<SessionResults> => {
    const response = await api.get<ApiResponse<SessionResults>>(
      `/interviews/${sessionId}/results`,
    );
    return response.data.data;
  },

  getSessionFeedback: async (sessionId: string): Promise<Feedback[]> => {
    const response = await api.get<ApiResponse<Feedback[]>>(
      `/interviews/${sessionId}/feedback`,
    );
    return response.data.data;
  },
};
