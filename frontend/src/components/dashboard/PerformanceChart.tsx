import React from 'react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import type { InterviewSession } from '@/types';

interface PerformanceChartProps {
  sessions: InterviewSession[];
}

export const PerformanceChart: React.FC<PerformanceChartProps> = ({ sessions }) => {
  const data = sessions
    .filter((s) => s.status === 'completed')
    .slice()
    .reverse()
    .map((s, idx) => ({
      name: s.categoryName ? `${s.categoryName.slice(0, 10)} #${idx + 1}` : `Session ${idx + 1}`,
      score: Math.round(s.overallScore ?? 0),
    }));

  if (data.length === 0) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm flex flex-col justify-center items-center h-72 text-gray-400 text-sm">
        Complete an interview session to see your score trend.
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
      <h3 className="text-base font-semibold text-gray-900 mb-4">Score Trend</h3>
      <div className="h-64">
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
            <XAxis dataKey="name" tick={{ fontSize: 12 }} stroke="#6b7280" />
            <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} stroke="#6b7280" />
            <Tooltip />
            <Line
              type="monotone"
              dataKey="score"
              stroke="#4f46e5"
              strokeWidth={2.5}
              dot={{ r: 4, fill: '#4f46e5' }}
              activeDot={{ r: 6 }}
            />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};
