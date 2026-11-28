import api from '@/services/api';
import type { ApiResponse, CandidateProfile } from '@/types';

export interface CreateProfilePayload {
  fullName: string;
  email: string;
  phone?: string;
  education?: string;
  experience?: string;
  skills?: string[];
  targetRole?: string;
  bio?: string;
}

export interface UpdateProfilePayload {
  fullName?: string;
  email?: string;
  phone?: string;
  education?: string;
  experience?: string;
  skills?: string[];
  targetRole?: string;
  bio?: string;
  avatarUrl?: string;
}

export const profileApi = {
  getProfile: async (): Promise<CandidateProfile> => {
    const response = await api.get<ApiResponse<CandidateProfile>>('/profiles/me');
    return response.data.data;
  },

  createProfile: async (payload: CreateProfilePayload): Promise<CandidateProfile> => {
    const response = await api.post<ApiResponse<CandidateProfile>>('/profiles', payload);
    return response.data.data;
  },

  updateProfile: async (payload: UpdateProfilePayload): Promise<CandidateProfile> => {
    const response = await api.put<ApiResponse<CandidateProfile>>('/profiles/me', payload);
    return response.data.data;
  },
};
