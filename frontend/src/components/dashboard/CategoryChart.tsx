import React from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import type { CategoryPerformance } from '@/types';

interface CategoryChartProps {
  performanceByCategory: CategoryPerformance[] | Record<string, number>;
}

export const CategoryChart: React.FC<CategoryChartProps> = ({ performanceByCategory }) => {
  const data = Array.isArray(performanceByCategory)
    ? performanceByCategory.map((item) => ({
        category: item.categoryName,
        score: Math.round(item.averageScore ?? 0),
      }))
    : Object.entries(performanceByCategory || {}).map(([category, score]) => ({
        category,
        score: Math.round(score ?? 0),
      }));

  if (data.length === 0) {
    return (
      <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm flex flex-col justify-center items-center h-72 text-gray-400 text-sm">
        No category performance data yet.
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
      <h3 className="text-base font-semibold text-gray-900 mb-4">Score by Category</h3>
      <div className="h-64">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
            <XAxis dataKey="category" tick={{ fontSize: 12 }} stroke="#6b7280" />
            <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} stroke="#6b7280" />
            <Tooltip />
            <Bar dataKey="score" fill="#10b981" radius={[6, 6, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};
