import { ref, uploadBytes, getDownloadURL, deleteObject } from 'firebase/storage';
import { storage } from '@/services/firebase';
import api from '@/services/api';
import type { ApiResponse } from '@/types';

export interface UploadResult {
  url: string;
  path: string;
}

export const storageApi = {
  uploadAudio: async (
    userId: string,
    sessionId: string,
    questionId: string,
    audioBlob: Blob,
  ): Promise<UploadResult> => {
    if (!storage) {
      throw new Error('Firebase Storage is not configured. Add VITE_FIREBASE_* variables to frontend/.env.');
    }
    const extension = audioBlob.type.includes('mp4') ? 'm4a' : 'webm';
    const path = `interviews/${userId}/${sessionId}/${questionId}_${Date.now()}.${extension}`;
    const storageRef = ref(storage, path);
    await uploadBytes(storageRef, audioBlob, {
      contentType: audioBlob.type || 'audio/webm',
    });
    const url = await getDownloadURL(storageRef);
    return { url, path };
  },

  uploadAvatar: async (userId: string, file: File): Promise<UploadResult> => {
    if (!storage) {
      throw new Error('Firebase Storage is not configured. Add VITE_FIREBASE_* variables to frontend/.env.');
    }
    const extension = file.name.split('.').pop() ?? 'jpg';
    const path = `avatars/${userId}/avatar_${Date.now()}.${extension}`;
    const storageRef = ref(storage, path);
    await uploadBytes(storageRef, file, {
      contentType: file.type || 'image/jpeg',
    });
    const url = await getDownloadURL(storageRef);
    return { url, path };
  },

  getFileUrl: async (path: string): Promise<string> => {
    if (!storage) {
      throw new Error('Firebase Storage is not configured.');
    }
    const storageRef = ref(storage, path);
    return getDownloadURL(storageRef);
  },

  deleteFile: async (path: string): Promise<void> => {
    if (!storage) {
      throw new Error('Firebase Storage is not configured.');
    }
    const storageRef = ref(storage, path);
    await deleteObject(storageRef);
  },

  getSignedUploadUrl: async (fileName: string, contentType: string): Promise<UploadResult> => {
    const response = await api.post<ApiResponse<UploadResult>>('/storage/upload-url', {
      fileName,
      contentType,
    });
    return response.data.data;
  },
};
