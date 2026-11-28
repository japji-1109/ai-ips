import React from 'react';

interface ProgressBarProps {
  answered: number;
  total: number;
}

export const ProgressBar: React.FC<ProgressBarProps> = ({ answered, total }) => {
  const pct = total > 0 ? Math.round((answered / total) * 100) : 0;

  return (
    <div className="space-y-1.5">
      <div className="flex items-center justify-between text-xs font-medium text-gray-600">
        <span>
          Progress: {answered} / {total} answered
        </span>
        <span>{pct}%</span>
      </div>
      <div className="w-full h-2.5 bg-gray-200 rounded-full overflow-hidden">
        <div
          className="h-full bg-indigo-600 rounded-full transition-all duration-300"
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
};
