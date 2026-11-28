import { create } from 'zustand';
import {
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  signOut,
  sendPasswordResetEmail,
  onAuthStateChanged,
  getIdToken,
} from 'firebase/auth';
import type { Unsubscribe } from 'firebase/auth';
import { auth, isFirebaseConfigured } from '@/services/firebase';
import api from '@/services/api';
import type { ApiResponse, User } from '@/types';

interface AuthStoreState {
  user: User | null;
  token: string | null;
  loading: boolean;
  error: string | null;
  initialized: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, displayName: string) => Promise<void>;
  logout: () => Promise<void>;
  resetPassword: (email: string) => Promise<void>;
  initAuth: () => Unsubscribe;
  setError: (err: string | null) => void;
  clearError: () => void;
}

function extractErrorMessage(err: unknown, fallback: string): string {
  if (err && typeof err === 'object' && 'message' in err && typeof err.message === 'string') {
    return err.message;
  }
  return fallback;
}

export const useAuthStore = create<AuthStoreState>((set) => ({
  user: null,
  token: null,
  loading: false,
  error: null,
  initialized: false,

  login: async (email: string, password: string) => {
    if (!auth || !isFirebaseConfigured) {
      const msg = 'Firebase is not configured. Add VITE_FIREBASE_* variables to frontend/.env.';
      set({ error: msg });
      throw new Error(msg);
    }
    set({ loading: true, error: null });
    try {
      const credential = await signInWithEmailAndPassword(auth, email, password);
      const token = await getIdToken(credential.user);
      const response = await api.post<ApiResponse<User>>('/auth/sync', {
        email: credential.user.email,
        displayName: credential.user.displayName ?? email.split('@')[0],
      });
      set({
        user: response.data.data,
        token,
        loading: false,
        error: null,
        initialized: true,
      });
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to sign in');
      set({ loading: false, error: message });
      throw err;
    }
  },

  register: async (email: string, password: string, displayName: string) => {
    if (!auth || !isFirebaseConfigured) {
      const msg = 'Firebase is not configured. Add VITE_FIREBASE_* variables to frontend/.env.';
      set({ error: msg });
      throw new Error(msg);
    }
    set({ loading: true, error: null });
    try {
      const credential = await createUserWithEmailAndPassword(auth, email, password);
      await updateProfile(credential.user, { displayName });
      const token = await getIdToken(credential.user, true);
      const response = await api.post<ApiResponse<User>>('/auth/register', {
        email,
        displayName,
      });
      set({
        user: response.data.data,
        token,
        loading: false,
        error: null,
        initialized: true,
      });
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to create account');
      set({ loading: false, error: message });
      throw err;
    }
  },

  logout: async () => {
    set({ loading: true, error: null });
    try {
      if (auth) {
        await signOut(auth);
      }
      set({
        user: null,
        token: null,
        loading: false,
        error: null,
      });
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to sign out');
      set({ loading: false, error: message });
      throw err;
    }
  },

  resetPassword: async (email: string) => {
    if (!auth || !isFirebaseConfigured) {
      const msg = 'Firebase is not configured. Add VITE_FIREBASE_* variables to frontend/.env.';
      set({ error: msg });
      throw new Error(msg);
    }
    set({ loading: true, error: null });
    try {
      await sendPasswordResetEmail(auth, email);
      set({ loading: false, error: null });
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to send password reset email');
      set({ loading: false, error: message });
      throw err;
    }
  },

  initAuth: () => {
    if (!auth || !isFirebaseConfigured) {
      set({ user: null, token: null, loading: false, initialized: true });
      return () => {};
    }
    set({ loading: true });
    const unsubscribe = onAuthStateChanged(auth, async (firebaseUser) => {
      if (!firebaseUser) {
        set({
          user: null,
          token: null,
          loading: false,
          initialized: true,
        });
        return;
      }

      try {
        const token = await getIdToken(firebaseUser);
        const response = await api.post<ApiResponse<User>>('/auth/sync', {
          email: firebaseUser.email,
          displayName: firebaseUser.displayName ?? firebaseUser.email?.split('@')[0] ?? 'User',
        });
        set({
          user: response.data.data,
          token,
          loading: false,
          error: null,
          initialized: true,
        });
      } catch (err) {
        const message = extractErrorMessage(err, 'Failed to synchronize user session');
        set({
          user: null,
          token: null,
          loading: false,
          error: message,
          initialized: true,
        });
      }
    });

    return unsubscribe;
  },

  setError: (err: string | null) => set({ error: err }),

  clearError: () => set({ error: null }),
}));
