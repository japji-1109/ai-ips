import React from 'react';
import { CheckCircle2, AlertTriangle, MessageSquare } from 'lucide-react';
import type { Feedback, Answer } from '@/types';

interface FeedbackCardProps {
  answer?: Answer;
  feedback?: Feedback;
  index: number;
}

export const FeedbackCard: React.FC<FeedbackCardProps> = ({ answer, feedback, index }) => {
  const score = Math.round(feedback?.score ?? 0);
  const scoreColor =
    score >= 80
      ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
      : score >= 60
      ? 'bg-amber-50 text-amber-700 border-amber-200'
      : 'bg-rose-50 text-rose-700 border-rose-200';

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm space-y-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <span className="text-xs font-semibold text-indigo-600 uppercase">
            Question {index + 1}
          </span>
          <h3 className="text-base font-semibold text-gray-900 mt-0.5">
            {answer?.questionText || 'Interview Question'}
          </h3>
        </div>
        {feedback && (
          <span className={`px-3 py-1 rounded-full text-sm font-bold border ${scoreColor}`}>
            Score: {score}/100
          </span>
        )}
      </div>

      {answer && (
        <div className="p-3.5 rounded-lg bg-gray-50 border border-gray-200 text-sm text-gray-700 space-y-2">
          <p className="font-medium text-gray-900 text-xs uppercase tracking-wide">Your Answer</p>
          <p>{answer.answerText}</p>
          {answer.audioUrl && (
            <div className="pt-2">
              <audio controls src={answer.audioUrl} className="w-full h-9" />
            </div>
          )}
        </div>
      )}

      {feedback && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="p-4 rounded-lg bg-emerald-50/60 border border-emerald-100 space-y-2">
            <h4 className="text-xs font-semibold uppercase text-emerald-800 flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4" /> Strengths
            </h4>
            <ul className="space-y-1 text-sm text-emerald-900 list-disc list-inside">
              {feedback.strengths?.map((s, idx) => (
                <li key={idx}>{s}</li>
              ))}
            </ul>
          </div>

          <div className="p-4 rounded-lg bg-amber-50/60 border border-amber-100 space-y-2">
            <h4 className="text-xs font-semibold uppercase text-amber-800 flex items-center gap-1.5">
              <AlertTriangle className="w-4 h-4" /> Areas for Improvement
            </h4>
            <ul className="space-y-1 text-sm text-amber-900 list-disc list-inside">
              {feedback.improvements?.map((imp, idx) => (
                <li key={idx}>{imp}</li>
              ))}
            </ul>
          </div>
        </div>
      )}

      {feedback?.overallComment && (
        <div className="flex items-start gap-2 text-sm text-gray-700 pt-1">
          <MessageSquare className="w-4 h-4 text-indigo-600 shrink-0 mt-0.5" />
          <p>{feedback.overallComment}</p>
        </div>
      )}
    </div>
  );
};
