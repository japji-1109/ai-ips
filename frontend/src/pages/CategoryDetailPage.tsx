import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, Play, Clock, HelpCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import { categoryApi } from '@/services/categoryApi';
import { questionApi } from '@/services/questionApi';
import { useInterviewStore } from '@/context/interviewStore';
import type { QuestionCategory, InterviewQuestion } from '@/types';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';

export const CategoryDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { startSession } = useInterviewStore();
  const [category, setCategory] = useState<QuestionCategory | null>(null);
  const [questions, setQuestions] = useState<InterviewQuestion[]>([]);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [catData, qData] = await Promise.all([
          categoryApi.getCategoryById(id),
          questionApi.getQuestionsByCategory(id),
        ]);
        setCategory(catData);
        setQuestions(qData);
      } catch (err: unknown) {
        setError(err instanceof Error ? err.message : 'Failed to load category');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  const handleStartInterview = async () => {
    if (!id) return;
    setStarting(true);
    try {
      const session = await startSession(id);
      toast.success('Interview session started!');
      navigate(`/interviews/${session.id}`);
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to start interview');
    } finally {
      setStarting(false);
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error || !category) return <ErrorMessage message={error || 'Category not found'} />;

  return (
    <div className="space-y-6">
      <button
        onClick={() => navigate('/categories')}
        className="inline-flex items-center gap-1.5 text-sm text-gray-600 hover:text-gray-900"
      >
        <ArrowLeft className="w-4 h-4" /> Back to Categories
      </button>

      <div className="bg-white rounded-2xl border border-gray-200 p-6 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <div className="flex items-center gap-3">
            <span className="text-3xl">{category.icon || '💼'}</span>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">{category.name}</h1>
              <p className="text-sm text-gray-500 capitalize">
                Difficulty: {category.difficulty} • {questions.length} Questions
              </p>
            </div>
          </div>
          {category.description && (
            <p className="mt-3 text-sm text-gray-600 max-w-2xl">{category.description}</p>
          )}
        </div>

        <button
          onClick={handleStartInterview}
          disabled={starting || questions.length === 0}
          className="px-5 py-3 rounded-xl bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white font-semibold text-sm flex items-center gap-2 shrink-0 transition-colors"
        >
          <Play className="w-4 h-4" />
          {starting ? 'Starting...' : 'Start Mock Interview'}
        </button>
      </div>

      <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-gray-100">
          <h2 className="text-base font-semibold text-gray-900">Questions in this Category</h2>
        </div>
        {questions.length === 0 ? (
          <div className="p-8 text-center text-sm text-gray-500">
            No questions have been added to this category yet.
          </div>
        ) : (
          <div className="divide-y divide-gray-100">
            {questions.map((q, index) => (
              <div key={q.id} className="px-6 py-4 flex items-start justify-between gap-4">
                <div className="flex items-start gap-3">
                  <span className="w-6 h-6 rounded-full bg-indigo-50 text-indigo-600 text-xs font-bold flex items-center justify-center shrink-0 mt-0.5">
                    {index + 1}
                  </span>
                  <div>
                    <p className="text-sm font-medium text-gray-900">{q.text}</p>
                    {q.tips && (
                      <p className="text-xs text-gray-500 mt-1 flex items-center gap-1">
                        <HelpCircle className="w-3.5 h-3.5" /> Tip: {q.tips}
                      </p>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-3 shrink-0 text-xs text-gray-500">
                  <span className="capitalize px-2 py-0.5 rounded bg-gray-100 text-gray-700 font-medium">
                    {q.difficulty}
                  </span>
                  <span className="flex items-center gap-1">
                    <Clock className="w-3.5 h-3.5" /> {Math.round((q.timeLimit || 180) / 60)}m
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
