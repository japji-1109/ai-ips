import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { BookOpen, CheckCircle, Target, Clock, Play, TrendingUp } from 'lucide-react';
import { useAuthStore } from '@/context/authStore';
import { performanceApi } from '@/services/performanceApi';
import type { DashboardStats } from '@/types';
import { StatsCard } from '@/components/dashboard/StatsCard';
import { PerformanceChart } from '@/components/dashboard/PerformanceChart';
import { CategoryChart } from '@/components/dashboard/CategoryChart';
import { RecentSessions } from '@/components/dashboard/RecentSessions';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';

export const DashboardPage: React.FC = () => {
  const { user } = useAuthStore();
  const navigate = useNavigate();
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchStats = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await performanceApi.getDashboardStats();
      setStats(data);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, []);

  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} onRetry={fetchStats} />;

  const practiceMinutes = Math.round((stats?.totalPracticeTime || 0) / 60);

  return (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-indigo-600 to-sky-600 rounded-2xl p-6 text-white shadow-md flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">
            Welcome back, {user?.displayName || user?.email?.split('@')[0] || 'Candidate'}!
          </h1>
          <p className="text-indigo-100 text-sm mt-1">
            Track your mock interview progress and sharpen your skills.
          </p>
        </div>
        <div className="flex flex-wrap gap-3">
          <button
            onClick={() => navigate('/categories')}
            className="px-4 py-2.5 bg-white text-indigo-700 font-semibold rounded-xl text-sm hover:bg-indigo-50 flex items-center gap-2 transition-colors"
          >
            <Play className="w-4 h-4" /> Start New Interview
          </button>
          <button
            onClick={() => navigate('/performance')}
            className="px-4 py-2.5 bg-indigo-500/40 text-white border border-white/20 font-medium rounded-xl text-sm hover:bg-indigo-500/60 flex items-center gap-2 transition-colors"
          >
            <TrendingUp className="w-4 h-4" /> View Analytics
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatsCard
          title="Total Sessions"
          value={stats?.totalSessions ?? 0}
          icon={BookOpen}
          color="indigo"
        />
        <StatsCard
          title="Completed"
          value={stats?.completedSessions ?? 0}
          icon={CheckCircle}
          color="emerald"
        />
        <StatsCard
          title="Average Score"
          value={`${Math.round(stats?.averageScore ?? 0)}%`}
          icon={Target}
          color="amber"
        />
        <StatsCard
          title="Practice Time"
          value={`${practiceMinutes} min`}
          icon={Clock}
          color="sky"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <PerformanceChart sessions={stats?.recentSessions || []} />
        <CategoryChart performanceByCategory={stats?.performanceByCategory || []} />
      </div>

      <RecentSessions sessions={stats?.recentSessions || []} />
    </div>
  );
};
