import api from '@/services/api';
import type { ApiResponse, QuestionCategory, QuestionDifficulty } from '@/types';

export interface CreateCategoryPayload {
  name: string;
  description?: string;
  icon?: string;
  difficulty?: QuestionDifficulty;
}

export type UpdateCategoryPayload = Partial<CreateCategoryPayload>;

export const categoryApi = {
  getAllCategories: async (): Promise<QuestionCategory[]> => {
    const response = await api.get<ApiResponse<QuestionCategory[]>>('/categories');
    return response.data.data;
  },

  getCategoryById: async (id: string): Promise<QuestionCategory> => {
    const response = await api.get<ApiResponse<QuestionCategory>>(`/categories/${id}`);
    return response.data.data;
  },

  createCategory: async (payload: CreateCategoryPayload): Promise<QuestionCategory> => {
    const response = await api.post<ApiResponse<QuestionCategory>>('/categories', payload);
    return response.data.data;
  },

  updateCategory: async (id: string, payload: UpdateCategoryPayload): Promise<QuestionCategory> => {
    const response = await api.put<ApiResponse<QuestionCategory>>(`/categories/${id}`, payload);
    return response.data.data;
  },

  deleteCategory: async (id: string): Promise<void> => {
    await api.delete(`/categories/${id}`);
  },
};
