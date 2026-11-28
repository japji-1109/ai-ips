import React, { useEffect, useState } from 'react';
import { Plus, Trash2, FolderPlus } from 'lucide-react';
import toast from 'react-hot-toast';
import { categoryApi } from '@/services/categoryApi';
import { questionApi } from '@/services/questionApi';
import type { QuestionCategory, InterviewQuestion } from '@/types';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';

export const AdminQuestionsPage: React.FC = () => {
  const [categories, setCategories] = useState<QuestionCategory[]>([]);
  const [selectedCatId, setSelectedCatId] = useState<string>('');
  const [questions, setQuestions] = useState<InterviewQuestion[]>([]);
  const [loading, setLoading] = useState(true);

  const [catName, setCatName] = useState('');
  const [catDesc, setCatDesc] = useState('');
  const [catDiff, setCatDiff] = useState<'easy' | 'medium' | 'hard'>('medium');

  const [qText, setQText] = useState('');
  const [qDiff, setQDiff] = useState<'easy' | 'medium' | 'hard'>('medium');
  const [qExpected, setQExpected] = useState('');
  const [qTips, setQTips] = useState('');
  const [qTimeLimit, setQTimeLimit] = useState(180);

  const loadCategories = async () => {
    setLoading(true);
    try {
      const cats = await categoryApi.getAllCategories();
      setCategories(cats);
      if (cats.length > 0 && !selectedCatId) {
        setSelectedCatId(cats[0].id);
      }
    } catch {
      toast.error('Failed to load categories');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCategories();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (!selectedCatId) {
      setQuestions([]);
      return;
    }
    questionApi
      .getQuestionsByCategory(selectedCatId)
      .then(setQuestions)
      .catch(() => toast.error('Failed to load questions'));
  }, [selectedCatId]);

  const handleCreateCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const created = await categoryApi.createCategory({
        name: catName,
        description: catDesc,
        icon: '💼',
        difficulty: catDiff,
      });
      setCategories((prev) => [...prev, created]);
      setSelectedCatId(created.id);
      setCatName('');
      setCatDesc('');
      toast.success('Category created!');
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to create category');
    }
  };

  const handleDeleteCategory = async (id: string) => {
    try {
      await categoryApi.deleteCategory(id);
      const next = categories.filter((c) => c.id !== id);
      setCategories(next);
      if (selectedCatId === id) {
        setSelectedCatId(next[0]?.id || '');
      }
      toast.success('Category deleted');
    } catch {
      toast.error('Failed to delete category');
    }
  };

  const handleCreateQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCatId) return;
    try {
      const created = await questionApi.createQuestion({
        categoryId: selectedCatId,
        text: qText,
        difficulty: qDiff,
        expectedAnswer: qExpected,
        tips: qTips.trim() ? [qTips.trim()] : [],
        timeLimit: qTimeLimit,
        order: questions.length + 1,
      });
      setQuestions((prev) => [...prev, created]);
      setQText('');
      setQExpected('');
      setQTips('');
      toast.success('Question added!');
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to create question');
    }
  };

  const handleDeleteQuestion = async (id: string) => {
    try {
      await questionApi.deleteQuestion(id);
      setQuestions((prev) => prev.filter((q) => q.id !== id));
      toast.success('Question deleted');
    } catch {
      toast.error('Failed to delete question');
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Admin — Categories & Questions</h1>
        <p className="text-sm text-gray-500 mt-1">
          Create and manage interview categories and question banks.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm space-y-4">
          <h2 className="text-base font-semibold text-gray-900 flex items-center gap-2">
            <FolderPlus className="w-4 h-4 text-indigo-600" /> Categories
          </h2>

          <form onSubmit={handleCreateCategory} className="space-y-3">
            <input
              type="text"
              required
              value={catName}
              onChange={(e) => setCatName(e.target.value)}
              placeholder="Category name"
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-indigo-500"
            />
            <input
              type="text"
              value={catDesc}
              onChange={(e) => setCatDesc(e.target.value)}
              placeholder="Description"
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-indigo-500"
            />
            <select
              value={catDiff}
              onChange={(e) => setCatDiff(e.target.value as 'easy' | 'medium' | 'hard')}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
            >
              <option value="easy">Easy</option>
              <option value="medium">Medium</option>
              <option value="hard">Hard</option>
            </select>
            <button
              type="submit"
              className="w-full py-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium flex items-center justify-center gap-1"
            >
              <Plus className="w-4 h-4" /> Add Category
            </button>
          </form>

          <div className="divide-y divide-gray-100 pt-2">
            {categories.map((c) => (
              <div
                key={c.id}
                onClick={() => setSelectedCatId(c.id)}
                className={`py-2.5 px-3 rounded-lg flex items-center justify-between cursor-pointer ${
                  selectedCatId === c.id ? 'bg-indigo-50 text-indigo-700' : 'hover:bg-gray-50'
                }`}
              >
                <span className="text-sm font-medium">{c.name}</span>
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    handleDeleteCategory(c.id);
                  }}
                  className="text-gray-400 hover:text-rose-600"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
        </div>

        <div className="lg:col-span-2 bg-white rounded-xl border border-gray-200 p-5 shadow-sm space-y-5">
          <h2 className="text-base font-semibold text-gray-900">
            Questions {selectedCatId ? `(${questions.length})` : ''}
          </h2>

          {selectedCatId && (
            <form
              onSubmit={handleCreateQuestion}
              className="p-4 rounded-xl bg-gray-50 border border-gray-200 space-y-3"
            >
              <textarea
                rows={2}
                required
                value={qText}
                onChange={(e) => setQText(e.target.value)}
                placeholder="Question prompt..."
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
              />
              <textarea
                rows={2}
                value={qExpected}
                onChange={(e) => setQExpected(e.target.value)}
                placeholder="Expected answer / key concepts..."
                className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
              />
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                <input
                  type="text"
                  value={qTips}
                  onChange={(e) => setQTips(e.target.value)}
                  placeholder="Candidate tip (optional)"
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
                />
                <select
                  value={qDiff}
                  onChange={(e) => setQDiff(e.target.value as 'easy' | 'medium' | 'hard')}
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
                >
                  <option value="easy">Easy</option>
                  <option value="medium">Medium</option>
                  <option value="hard">Hard</option>
                </select>
                <input
                  type="number"
                  min={30}
                  value={qTimeLimit}
                  onChange={(e) => setQTimeLimit(Number(e.target.value))}
                  placeholder="Time limit (sec)"
                  className="px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>
              <button
                type="submit"
                className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium inline-flex items-center gap-1"
              >
                <Plus className="w-4 h-4" /> Add Question
              </button>
            </form>
          )}

          <div className="divide-y divide-gray-100">
            {questions.map((q, idx) => (
              <div key={q.id} className="py-3 flex items-start justify-between gap-4">
                <div>
                  <p className="text-sm font-medium text-gray-900">
                    {idx + 1}. {q.text}
                  </p>
                  <p className="text-xs text-gray-500 mt-0.5 capitalize">
                    {q.difficulty} • {q.timeLimit}s
                  </p>
                </div>
                <button
                  onClick={() => handleDeleteQuestion(q.id)}
                  className="text-gray-400 hover:text-rose-600 shrink-0"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
