import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ChevronLeft, ChevronRight, CheckCircle, Send, XCircle, Timer } from 'lucide-react';
import toast from 'react-hot-toast';
import { useInterviewStore } from '@/context/interviewStore';
import { useAudioRecorder } from '@/hooks/useAudioRecorder';
import { storageApi } from '@/services/storageApi';
import { interviewApi } from '@/services/interviewApi';
import { QuestionCard } from '@/components/interview/QuestionCard';
import { AudioRecorder } from '@/components/interview/AudioRecorder';
import { AnswerInput } from '@/components/interview/AnswerInput';
import { ProgressBar } from '@/components/interview/ProgressBar';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';
import { ErrorMessage } from '@/components/common/ErrorMessage';

export const InterviewSessionPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const {
    currentSession,
    currentQuestions,
    currentQuestionIndex,
    answers,
    timeRemaining,
    loading,
    error,
    loadSession,
    nextQuestion,
    previousQuestion,
    submitAnswer,
    completeSession,
    setTimeRemaining,
  } = useInterviewStore();

  const recorder = useAudioRecorder();
  const [answerText, setAnswerText] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (id) {
      loadSession(id);
    }
  }, [id, loadSession]);

  const currentQuestion = currentQuestions[currentQuestionIndex];
  const existingAnswer = currentQuestion ? answers[currentQuestion.id] : undefined;

  useEffect(() => {
    setAnswerText(existingAnswer?.answerText || '');
    recorder.resetRecording();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [currentQuestionIndex, currentQuestion?.id]);

  useEffect(() => {
    if (!currentSession || currentSession.status !== 'in_progress' || timeRemaining <= 0) return;
    const timer = window.setInterval(() => {
      setTimeRemaining(timeRemaining - 1);
    }, 1000);
    return () => window.clearInterval(timer);
  }, [currentSession, timeRemaining, setTimeRemaining]);

  if (loading && !currentSession) return <LoadingSpinner />;
  if (error && !currentSession) return <ErrorMessage message={error} />;
  if (!currentSession || currentQuestions.length === 0) {
    return <ErrorMessage message="Interview session or questions not found." />;
  }

  const handleSubmitAnswer = async () => {
    if (!id || !currentQuestion) return;
    if (!answerText.trim()) {
      toast.error('Please enter or record an answer before submitting.');
      return;
    }

    setSubmitting(true);
    try {
      let audioPath: string | undefined;
      if (recorder.audioBlob) {
        const uploaded = await storageApi.uploadAudio(
          currentSession.userId,
          id,
          currentQuestion.id,
          recorder.audioBlob
        );
        audioPath = uploaded.path;
      }

      await submitAnswer(id, {
        questionId: currentQuestion.id,
        answerText: answerText.trim(),
        audioPath,
        duration: recorder.duration,
      });

      toast.success('Answer submitted and evaluated!');
      if (currentQuestionIndex < currentQuestions.length - 1) {
        nextQuestion();
      }
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to submit answer');
    } finally {
      setSubmitting(false);
    }
  };

  const handleComplete = async () => {
    if (!id) return;
    try {
      await completeSession(id);
      toast.success('Interview completed!');
      navigate(`/interviews/${id}/results`);
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to complete session');
    }
  };

  const handleAbandon = async () => {
    if (!id) return;
    try {
      await interviewApi.abandonSession(id);
      toast.success('Session abandoned');
      navigate('/interviews');
    } catch (err: unknown) {
      toast.error(err instanceof Error ? err.message : 'Failed to abandon session');
    }
  };

  const answeredCount = Object.keys(answers).length;
  const mins = Math.floor(timeRemaining / 60);
  const secs = timeRemaining % 60;

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">
            {currentSession.categoryName || 'Mock Interview'}
          </h1>
          <p className="text-xs text-gray-500 mt-0.5">Session ID: {currentSession.id}</p>
        </div>

        <div className="flex items-center gap-3">
          <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-amber-50 border border-amber-200 text-amber-800 text-sm font-mono font-semibold">
            <Timer className="w-4 h-4" />
            {String(mins).padStart(2, '0')}:{String(secs).padStart(2, '0')}
          </span>
          <button
            onClick={handleAbandon}
            className="px-3 py-1.5 rounded-lg border border-rose-200 text-rose-600 hover:bg-rose-50 text-xs font-medium flex items-center gap-1"
          >
            <XCircle className="w-4 h-4" /> Abandon
          </button>
        </div>
      </div>

      <ProgressBar answered={answeredCount} total={currentQuestions.length} />

      <QuestionCard
        question={currentQuestion}
        questionNumber={currentQuestionIndex + 1}
        totalQuestions={currentQuestions.length}
      />

      <AudioRecorder
        recorder={recorder}
        onTranscriptUpdate={(transcript) => setAnswerText(transcript)}
      />

      <AnswerInput
        value={answerText}
        onChange={setAnswerText}
        disabled={Boolean(existingAnswer) || submitting}
      />

      <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
        <div className="flex items-center gap-2">
          <button
            onClick={previousQuestion}
            disabled={currentQuestionIndex === 0}
            className="px-4 py-2 rounded-lg border border-gray-300 bg-white text-gray-700 text-sm font-medium hover:bg-gray-50 disabled:opacity-40 flex items-center gap-1"
          >
            <ChevronLeft className="w-4 h-4" /> Previous
          </button>
          <button
            onClick={nextQuestion}
            disabled={currentQuestionIndex === currentQuestions.length - 1}
            className="px-4 py-2 rounded-lg border border-gray-300 bg-white text-gray-700 text-sm font-medium hover:bg-gray-50 disabled:opacity-40 flex items-center gap-1"
          >
            Next <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        <div className="flex items-center gap-3">
          {!existingAnswer && (
            <button
              onClick={handleSubmitAnswer}
              disabled={submitting}
              className="px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 text-white text-sm font-semibold flex items-center gap-2 transition-colors"
            >
              <Send className="w-4 h-4" />
              {submitting ? 'Evaluating...' : 'Submit Answer'}
            </button>
          )}
          <button
            onClick={handleComplete}
            className="px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold flex items-center gap-2 transition-colors"
          >
            <CheckCircle className="w-4 h-4" /> Complete Interview
          </button>
        </div>
      </div>
    </div>
  );
};
