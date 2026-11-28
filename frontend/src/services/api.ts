import axios from 'axios';
import type { AxiosInstance, InternalAxiosRequestConfig, AxiosError } from 'axios';
import { auth } from './firebase';

/**
 * Pre-configured Axios instance for communicating with the AI-IPS backend.
 *
 * - Base URL is read from the `VITE_API_URL` environment variable.
 * - Every request automatically attaches the current Firebase user's ID token
 *   as a Bearer token in the Authorization header.
 * - 401 responses redirect the user to the login page.
 */

const api: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL as string || '/api',
  timeout: 30_000,
  headers: {
    'Content-Type': 'application/json',
  },
});

/* ---------- Request Interceptor ---------- */

api.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    try {
      const user = auth?.currentUser;
      if (user) {
        const token = await user.getIdToken();
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch (error) {
      console.error('[api] Failed to retrieve Firebase ID token:', error);
    }
    return config;
  },
  (error: AxiosError) => Promise.reject(error),
);

/* ---------- Response Interceptor ---------- */

export interface ApiError {
  message: string;
  status: number;
  code?: string;
  details?: unknown;
}

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<{ message?: string; error?: string }>) => {
    const status = error.response?.status ?? 0;

    // Redirect to login on authentication failure
    if (status === 401) {
      // Avoid redirect loops if already on the login page
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }

    const apiError: ApiError = {
      message:
        error.response?.data?.message ??
        error.response?.data?.error ??
        error.message ??
        'An unexpected error occurred',
      status,
      code: error.code,
      details: error.response?.data,
    };

    return Promise.reject(apiError);
  },
);

export default api;
