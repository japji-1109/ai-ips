import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, Award, Clock, RotateCcw } from 'lucide-react';
import { interviewApi } from '@/services/interviewApi';
import type { Answer, Feedback, InterviewSession } from '@/types';
import { FeedbackCard } from '@/components/interview/FeedbackCard';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';

export const InterviewResultsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [session, setSession] = useState<InterviewSession | null>(null);
  const [answers, setAnswers] = useState<Answer[]>([]);
  const [feedbackList, setFeedbackList] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [s, a, f] = await Promise.all([
          interviewApi.getSession(id),
          interviewApi.getSessionAnswers(id),
          interviewApi.getSessionFeedback(id),
        ]);
        setSession(s);
        setAnswers(a);
        setFeedbackList(f);
      } catch (err: unknown) {
        setError(err instanceof Error ? err.message : 'Failed to load results');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  if (loading) return <LoadingSpinner />;
  if (error || !session) return <ErrorMessage message={error || 'Session not found'} />;

  const feedbackByAnswerId = feedbackList.reduce<Record<string, Feedback>>((acc, item) => {
    acc[item.answerId] = item;
    return acc;
  }, {});

  const score = Math.round(session.overallScore || 0);

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <button
        onClick={() => navigate('/dashboard')}
        className="inline-flex items-center gap-1.5 text-sm text-gray-600 hover:text-gray-900"
      >
        <ArrowLeft className="w-4 h-4" /> Back to Dashboard
      </button>

      <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-6">
        <div className="space-y-1">
          <span className="text-xs font-semibold uppercase tracking-wider text-indigo-600">
            Interview Report
          </span>
          <h1 className="text-2xl font-bold text-gray-900">{session.categoryName}</h1>
          <p className="text-sm text-gray-500 flex items-center gap-2">
            <Clock className="w-4 h-4" />
            {new Date(session.startedAt).toLocaleString()} • {session.answeredQuestions}/
            {session.totalQuestions} answered
          </p>
        </div>

        <div className="flex items-center gap-4">
          <div className="px-5 py-3 rounded-2xl bg-indigo-50 border border-indigo-100 text-center">
            <div className="flex items-center justify-center gap-1.5 text-xs font-semibold text-indigo-600 uppercase">
              <Award className="w-4 h-4" /> Overall Score
            </div>
            <p className="text-3xl font-extrabold text-indigo-700 mt-0.5">{score}%</p>
          </div>
          <button
            onClick={() => navigate(`/categories/${session.categoryId}`)}
            className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold flex items-center gap-2"
          >
            <RotateCcw className="w-4 h-4" /> Try Again
          </button>
        </div>
      </div>

      <div className="space-y-4">
        <h2 className="text-lg font-semibold text-gray-900">Question-by-Question Feedback</h2>
        {answers.length === 0 ? (
          <div className="bg-white rounded-xl border border-gray-200 p-8 text-center text-sm text-gray-500">
            No answers were submitted for this session.
          </div>
        ) : (
          answers.map((ans, index) => (
            <FeedbackCard
              key={ans.id}
              answer={ans}
              feedback={feedbackByAnswerId[ans.id]}
              index={index}
            />
          ))
        )}
      </div>
    </div>
  );
};
