import React from 'react';
import { Link } from 'react-router-dom';
import { Sparkles, Mic, BarChart3, ShieldCheck, ArrowRight } from 'lucide-react';
import { useAuthStore } from '@/context/authStore';

export const LandingPage: React.FC = () => {
  const { user } = useAuthStore();

  return (
    <div className="min-h-screen bg-gradient-to-b from-slate-50 via-white to-indigo-50">
      <header className="max-w-6xl mx-auto px-6 py-5 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-xl bg-indigo-600 text-white flex items-center justify-center">
            <Sparkles className="w-5 h-5" />
          </div>
          <span className="text-xl font-bold text-gray-900">AI-IPS</span>
        </div>
        <div className="flex items-center gap-3">
          {user ? (
            <Link
              to="/dashboard"
              className="px-4 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium hover:bg-indigo-700 transition-colors"
            >
              Go to Dashboard
            </Link>
          ) : (
            <>
              <Link
                to="/login"
                className="px-4 py-2 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-100 transition-colors"
              >
                Sign In
              </Link>
              <Link
                to="/register"
                className="px-4 py-2 rounded-lg bg-indigo-600 text-white text-sm font-medium hover:bg-indigo-700 transition-colors"
              >
                Get Started
              </Link>
            </>
          )}
        </div>
      </header>

      <main className="max-w-6xl mx-auto px-6 pt-16 pb-24">
        <div className="text-center max-w-3xl mx-auto">
          <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-indigo-50 text-indigo-700 text-xs font-semibold border border-indigo-100 mb-6">
            AI-Based Interview Preparation System
          </span>
          <h1 className="text-4xl sm:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Master Your Next Interview with Real-Time AI Feedback
          </h1>
          <p className="mt-5 text-lg text-gray-600">
            Practice domain-specific questions, record voice or written answers, review live speech
            transcripts, and track your score progression over time.
          </p>
          <div className="mt-8 flex flex-wrap justify-center gap-4">
            <Link
              to={user ? '/dashboard' : '/register'}
              className="px-6 py-3 rounded-xl bg-indigo-600 text-white font-semibold text-sm hover:bg-indigo-700 flex items-center gap-2 shadow-sm transition-colors"
            >
              {user ? 'Open Dashboard' : 'Start Free Practice'}
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/login"
              className="px-6 py-3 rounded-xl bg-white text-gray-700 border border-gray-200 font-semibold text-sm hover:bg-gray-50 transition-colors"
            >
              Sign In
            </Link>
          </div>
        </div>

        <div className="mt-20 grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            <div className="w-11 h-11 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center mb-4">
              <Mic className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-semibold text-gray-900">Voice & Speech Transcripts</h3>
            <p className="mt-2 text-sm text-gray-600">
              Record audio answers directly in your browser with live speech-to-text transcription
              and secure Firebase Storage archiving.
            </p>
          </div>

          <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            <div className="w-11 h-11 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center mb-4">
              <Sparkles className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-semibold text-gray-900">Actionable AI Evaluation</h3>
            <p className="mt-2 text-sm text-gray-600">
              Receive instant scores, highlighted strengths, and targeted improvement suggestions for
              every question you answer.
            </p>
          </div>

          <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            <div className="w-11 h-11 rounded-xl bg-sky-50 text-sky-600 flex items-center justify-center mb-4">
              <BarChart3 className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-semibold text-gray-900">Progress Analytics</h3>
            <p className="mt-2 text-sm text-gray-600">
              Visualize your score trends and category mastery across mock interview sessions
              persisted in Cloud Firestore.
            </p>
          </div>
        </div>

        <div className="mt-12 flex items-center justify-center gap-2 text-xs text-gray-500">
          <ShieldCheck className="w-4 h-4 text-emerald-600" />
          Secured with Firebase Authentication & Spring Security
        </div>
      </main>
    </div>
  );
};
