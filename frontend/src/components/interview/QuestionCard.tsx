import React from 'react';
import { Clock, HelpCircle } from 'lucide-react';
import type { InterviewQuestion } from '@/types';

interface QuestionCardProps {
  question: InterviewQuestion;
  questionNumber: number;
  totalQuestions: number;
}

const difficultyColors: Record<string, string> = {
  easy: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  medium: 'bg-amber-50 text-amber-700 border-amber-200',
  hard: 'bg-rose-50 text-rose-700 border-rose-200',
};

export const QuestionCard: React.FC<QuestionCardProps> = ({
  question,
  questionNumber,
  totalQuestions,
}) => {
  return (
    <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
      <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
        <span className="text-xs font-semibold uppercase tracking-wider text-indigo-600">
          Question {questionNumber} of {totalQuestions}
        </span>
        <div className="flex items-center gap-2">
          <span
            className={`px-2.5 py-0.5 text-xs font-medium rounded-full border capitalize ${
              difficultyColors[question.difficulty?.toLowerCase()] || 'bg-gray-100 text-gray-700'
            }`}
          >
            {question.difficulty}
          </span>
          <span className="inline-flex items-center gap-1 text-xs text-gray-500">
            <Clock className="w-3.5 h-3.5" />
            {Math.round((question.timeLimit || 180) / 60)} min
          </span>
        </div>
      </div>

      <h2 className="text-lg font-semibold text-gray-900 leading-relaxed">{question.text}</h2>

      {question.tips && (
        <div className="mt-4 p-3 rounded-lg bg-indigo-50/70 border border-indigo-100 text-xs text-indigo-800 flex items-start gap-2">
          <HelpCircle className="w-4 h-4 shrink-0 mt-0.5 text-indigo-600" />
          <span>
            <strong>Tip:</strong> {question.tips}
          </span>
        </div>
      )}
    </div>
  );
};
