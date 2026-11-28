import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { MessageSquare, ExternalLink, Clock } from 'lucide-react';
import { interviewApi } from '@/services/interviewApi';
import type { InterviewSession } from '@/types';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';
import { EmptyState } from '@/components/common/EmptyState';

const statusBadge: Record<string, string> = {
  completed: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  in_progress: 'bg-amber-50 text-amber-700 border-amber-200',
  abandoned: 'bg-rose-50 text-rose-700 border-rose-200',
};

export const InterviewHistoryPage: React.FC = () => {
  const [sessions, setSessions] = useState<InterviewSession[]>([]);
  const [statusFilter, setStatusFilter] = useState<string>('all');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await interviewApi.getUserSessions();
      setSessions(data);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to load interview history');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const filtered =
    statusFilter === 'all' ? sessions : sessions.filter((s) => s.status === statusFilter);

  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Interview History</h1>
          <p className="text-sm text-gray-500 mt-1">Review past mock interviews and score reports.</p>
        </div>

        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-indigo-500 outline-none"
        >
          <option value="all">All Statuses</option>
          <option value="completed">Completed</option>
          <option value="in_progress">In Progress</option>
          <option value="abandoned">Abandoned</option>
        </select>
      </div>

      {filtered.length === 0 ? (
        <EmptyState
          icon={<MessageSquare className="w-6 h-6" />}
          title="No interview sessions"
          description="Start a mock interview from the Categories page to build your history."
          actionLabel="Browse Categories"
          onAction={() => navigate('/categories')}
        />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-gray-200 bg-gray-50 text-xs font-semibold text-gray-600 uppercase">
                <th className="py-3.5 px-5">Category</th>
                <th className="py-3.5 px-5">Date</th>
                <th className="py-3.5 px-5">Progress</th>
                <th className="py-3.5 px-5">Status</th>
                <th className="py-3.5 px-5">Score</th>
                <th className="py-3.5 px-5 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100 text-sm">
              {filtered.map((s) => (
                <tr key={s.id} className="hover:bg-gray-50">
                  <td className="py-3.5 px-5 font-medium text-gray-900">
                    {s.categoryName || 'Mock Interview'}
                  </td>
                  <td className="py-3.5 px-5 text-gray-500 flex items-center gap-1.5">
                    <Clock className="w-3.5 h-3.5" />
                    {new Date(s.startedAt).toLocaleDateString()}
                  </td>
                  <td className="py-3.5 px-5 text-gray-600">
                    {s.answeredQuestions}/{s.totalQuestions}
                  </td>
                  <td className="py-3.5 px-5">
                    <span
                      className={`px-2.5 py-0.5 text-xs font-medium rounded-full border capitalize ${
                        statusBadge[s.status] || 'bg-gray-100 text-gray-700'
                      }`}
                    >
                      {s.status.replace('_', ' ')}
                    </span>
                  </td>
                  <td className="py-3.5 px-5 font-semibold text-gray-900">
                    {s.status === 'completed' ? `${Math.round(s.overallScore ?? 0)}%` : '—'}
                  </td>
                  <td className="py-3.5 px-5 text-right">
                    <button
                      onClick={() =>
                        navigate(
                          s.status === 'completed'
                            ? `/interviews/${s.id}/results`
                            : `/interviews/${s.id}`
                        )
                      }
                      className="inline-flex items-center gap-1 text-indigo-600 hover:text-indigo-800 font-medium"
                    >
                      {s.status === 'completed' ? 'Results' : 'Resume'}{' '}
                      <ExternalLink className="w-3.5 h-3.5" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
