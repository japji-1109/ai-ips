import React from 'react';

interface AnswerInputProps {
  value: string;
  onChange: (value: string) => void;
  disabled?: boolean;
}

export const AnswerInput: React.FC<AnswerInputProps> = ({ value, onChange, disabled }) => {
  const wordCount = value.trim() ? value.trim().split(/\s+/).length : 0;

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm space-y-2">
      <div className="flex items-center justify-between">
        <label className="text-sm font-semibold text-gray-900">Your Answer / Transcript</label>
        <span className="text-xs text-gray-500">
          {wordCount} {wordCount === 1 ? 'word' : 'words'} • {value.length} chars
        </span>
      </div>
      <textarea
        rows={7}
        disabled={disabled}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder="Type your answer here or use the voice recorder above to transcribe your speech..."
        className="w-full p-3.5 border border-gray-300 rounded-lg text-sm text-gray-800 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none resize-y disabled:bg-gray-50"
      />
    </div>
  );
};
