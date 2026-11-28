import api from '@/services/api';
import type { ApiResponse, InterviewQuestion, QuestionDifficulty } from '@/types';

export interface CreateQuestionPayload {
  categoryId: string;
  text: string;
  difficulty: QuestionDifficulty;
  expectedAnswer?: string;
  tips?: string[];
  timeLimit?: number;
  order?: number;
}

export type UpdateQuestionPayload = Partial<CreateQuestionPayload>;

export const questionApi = {
  getAllQuestions: async (categoryId?: string): Promise<InterviewQuestion[]> => {
    const params = categoryId ? { categoryId } : undefined;
    const response = await api.get<ApiResponse<InterviewQuestion[]>>('/questions', { params });
    return response.data.data;
  },

  getQuestionsByCategory: async (categoryId: string): Promise<InterviewQuestion[]> => {
    const response = await api.get<ApiResponse<InterviewQuestion[]>>(
      `/questions/category/${categoryId}`,
    );
    return response.data.data;
  },

  getQuestionById: async (id: string): Promise<InterviewQuestion> => {
    const response = await api.get<ApiResponse<InterviewQuestion>>(`/questions/${id}`);
    return response.data.data;
  },

  createQuestion: async (payload: CreateQuestionPayload): Promise<InterviewQuestion> => {
    const response = await api.post<ApiResponse<InterviewQuestion>>('/questions', payload);
    return response.data.data;
  },

  updateQuestion: async (id: string, payload: UpdateQuestionPayload): Promise<InterviewQuestion> => {
    const response = await api.put<ApiResponse<InterviewQuestion>>(`/questions/${id}`, payload);
    return response.data.data;
  },

  deleteQuestion: async (id: string): Promise<void> => {
    await api.delete(`/questions/${id}`);
  },
};
