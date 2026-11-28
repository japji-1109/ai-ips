import React from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowRight, Clock } from 'lucide-react';
import type { InterviewSession } from '@/types';

interface RecentSessionsProps {
  sessions: InterviewSession[];
}

const statusBadge: Record<string, string> = {
  completed: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  in_progress: 'bg-amber-50 text-amber-700 border-amber-200',
  abandoned: 'bg-rose-50 text-rose-700 border-rose-200',
};

export const RecentSessions: React.FC<RecentSessionsProps> = ({ sessions }) => {
  const navigate = useNavigate();

  return (
    <div className="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
      <div className="px-6 py-4 border-b border-gray-100 flex items-center justify-between">
        <h3 className="text-base font-semibold text-gray-900">Recent Interview Sessions</h3>
        <button
          onClick={() => navigate('/interviews')}
          className="text-sm font-medium text-indigo-600 hover:text-indigo-700 flex items-center gap-1"
        >
          View all <ArrowRight className="w-4 h-4" />
        </button>
      </div>

      {sessions.length === 0 ? (
        <div className="p-8 text-center text-sm text-gray-500">
          You have not started any interview sessions yet.
        </div>
      ) : (
        <div className="divide-y divide-gray-100">
          {sessions.map((session) => (
            <div
              key={session.id}
              onClick={() =>
                navigate(
                  session.status === 'completed'
                    ? `/interviews/${session.id}/results`
                    : `/interviews/${session.id}`
                )
              }
              className="px-6 py-4 flex items-center justify-between hover:bg-gray-50 cursor-pointer transition-colors"
            >
              <div>
                <p className="font-medium text-gray-900">{session.categoryName || 'Mock Interview'}</p>
                <p className="text-xs text-gray-500 mt-0.5 flex items-center gap-1.5">
                  <Clock className="w-3.5 h-3.5" />
                  {new Date(session.startedAt).toLocaleDateString()} • {session.answeredQuestions}/
                  {session.totalQuestions} questions
                </p>
              </div>
              <div className="flex items-center gap-3">
                {session.status === 'completed' && (
                  <span className="text-sm font-semibold text-gray-900">
                    {Math.round(session.overallScore ?? 0)}%
                  </span>
                )}
                <span
                  className={`px-2.5 py-0.5 text-xs font-medium rounded-full border capitalize ${
                    statusBadge[session.status] || 'bg-gray-100 text-gray-700'
                  }`}
                >
                  {session.status.replace('_', ' ')}
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
