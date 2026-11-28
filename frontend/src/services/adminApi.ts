import api from '@/services/api';
import type {
  ApiResponse,
  InterviewQuestion,
  PaginatedResponse,
  QuestionCategory,
  User,
  UserRole,
} from '@/types';
import type { CreateQuestionPayload, UpdateQuestionPayload } from '@/services/questionApi';
import type { CreateCategoryPayload, UpdateCategoryPayload } from '@/services/categoryApi';

export interface AdminStats {
  totalUsers: number;
  totalSessions: number;
  totalQuestions: number;
  totalCategories: number;
}

export const adminApi = {
  getStats: async (): Promise<AdminStats> => {
    const response = await api.get<ApiResponse<AdminStats>>('/admin/stats');
    return response.data.data;
  },

  getUsers: async (page = 1, pageSize = 20): Promise<PaginatedResponse<User>> => {
    const response = await api.get<ApiResponse<PaginatedResponse<User>>>('/admin/users', {
      params: { page, pageSize },
    });
    return response.data.data;
  },

  updateUserRole: async (uid: string, role: UserRole): Promise<User> => {
    const response = await api.put<ApiResponse<User>>(`/admin/users/${uid}/role`, { role });
    return response.data.data;
  },

  deleteUser: async (uid: string): Promise<void> => {
    await api.delete(`/admin/users/${uid}`);
  },

  createQuestion: async (payload: CreateQuestionPayload): Promise<InterviewQuestion> => {
    const response = await api.post<ApiResponse<InterviewQuestion>>('/admin/questions', payload);
    return response.data.data;
  },

  updateQuestion: async (id: string, payload: UpdateQuestionPayload): Promise<InterviewQuestion> => {
    const response = await api.put<ApiResponse<InterviewQuestion>>(
      `/admin/questions/${id}`,
      payload,
    );
    return response.data.data;
  },

  deleteQuestion: async (id: string): Promise<void> => {
    await api.delete(`/admin/questions/${id}`);
  },

  createCategory: async (payload: CreateCategoryPayload): Promise<QuestionCategory> => {
    const response = await api.post<ApiResponse<QuestionCategory>>('/admin/categories', payload);
    return response.data.data;
  },

  updateCategory: async (
    id: string,
    payload: UpdateCategoryPayload,
  ): Promise<QuestionCategory> => {
    const response = await api.put<ApiResponse<QuestionCategory>>(
      `/admin/categories/${id}`,
      payload,
    );
    return response.data.data;
  },

  deleteCategory: async (id: string): Promise<void> => {
    await api.delete(`/admin/categories/${id}`);
  },
};
