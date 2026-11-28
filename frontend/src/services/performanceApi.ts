import api from '@/services/api';
import type { ApiResponse, DashboardStats, PerformanceRecord } from '@/types';

export const performanceApi = {
  getDashboardStats: async (): Promise<DashboardStats> => {
    const response = await api.get<ApiResponse<DashboardStats>>('/performance/dashboard');
    return response.data.data;
  },

  getPerformanceHistory: async (categoryId?: string): Promise<PerformanceRecord[]> => {
    const url = categoryId ? `/performance/category/${categoryId}` : '/performance';
    const response = await api.get<ApiResponse<PerformanceRecord[]>>(url);
    return response.data.data;
  },

  getCategoryPerformance: async (categoryId: string): Promise<PerformanceRecord[]> => {
    const response = await api.get<ApiResponse<PerformanceRecord[]>>(
      `/performance/categories/${categoryId}`,
    );
    return response.data.data;
  },
};
