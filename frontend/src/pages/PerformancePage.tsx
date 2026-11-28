import React, { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { TrendingUp, Award, Clock } from 'lucide-react';
import { performanceApi } from '@/services/performanceApi';
import type { PerformanceRecord } from '@/types';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';
import { EmptyState } from '@/components/common/EmptyState';

export const PerformancePage: React.FC = () => {
  const [records, setRecords] = useState<PerformanceRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await performanceApi.getPerformanceHistory();
      setRecords(data);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to load performance records');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} onRetry={load} />;

  if (records.length === 0) {
    return (
      <EmptyState
        icon={<TrendingUp className="w-6 h-6" />}
        title="No performance data yet"
        description="Complete at least one mock interview to view your analytics."
      />
    );
  }

  const avgScore = Math.round(records.reduce((sum, r) => sum + r.score, 0) / records.length);
  const totalTimeMin = Math.round(records.reduce((sum, r) => sum + (r.duration || 0), 0) / 60);

  const trendData = records
    .slice()
    .reverse()
    .map((r, i) => ({
      name: `${r.categoryName || 'Session'} #${i + 1}`,
      score: Math.round(r.score),
    }));

  const categoryTotals: Record<string, { sum: number; count: number }> = {};
  records.forEach((r) => {
    const key = r.categoryName || r.categoryId;
    if (!categoryTotals[key]) categoryTotals[key] = { sum: 0, count: 0 };
    categoryTotals[key].sum += r.score;
    categoryTotals[key].count += 1;
  });

  const categoryData = Object.entries(categoryTotals).map(([category, v]) => ({
    category,
    score: Math.round(v.sum / v.count),
  }));

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Performance Analytics</h1>
        <p className="text-sm text-gray-500 mt-1">
          Detailed breakdown of your scores across categories and over time.
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm flex items-center gap-4">
          <div className="p-3 rounded-xl bg-indigo-50 text-indigo-600">
            <TrendingUp className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-medium text-gray-500">Completed Sessions</p>
            <p className="text-2xl font-bold text-gray-900">{records.length}</p>
          </div>
        </div>
        <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm flex items-center gap-4">
          <div className="p-3 rounded-xl bg-emerald-50 text-emerald-600">
            <Award className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-medium text-gray-500">Average Score</p>
            <p className="text-2xl font-bold text-gray-900">{avgScore}%</p>
          </div>
        </div>
        <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm flex items-center gap-4">
          <div className="p-3 rounded-xl bg-sky-50 text-sky-600">
            <Clock className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-medium text-gray-500">Total Practice Time</p>
            <p className="text-2xl font-bold text-gray-900">{totalTimeMin} min</p>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <h3 className="text-base font-semibold text-gray-900 mb-4">Score Progression</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={trendData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="name" tick={{ fontSize: 11 }} stroke="#6b7280" />
                <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} stroke="#6b7280" />
                <Tooltip />
                <Line type="monotone" dataKey="score" stroke="#4f46e5" strokeWidth={2.5} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <h3 className="text-base font-semibold text-gray-900 mb-4">Average by Category</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={categoryData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="category" tick={{ fontSize: 11 }} stroke="#6b7280" />
                <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} stroke="#6b7280" />
                <Tooltip />
                <Bar dataKey="score" fill="#10b981" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};
