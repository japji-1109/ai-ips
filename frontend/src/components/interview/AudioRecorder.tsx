import React, { useEffect, useRef, useState } from 'react';
import { Mic, Square, RotateCcw, Volume2 } from 'lucide-react';
import type { UseAudioRecorderResult } from '@/hooks/useAudioRecorder';

interface SpeechRecognitionEventLike {
  results: ArrayLike<ArrayLike<{ transcript: string }> & { isFinal: boolean }>;
}

interface SpeechRecognitionLike {
  continuous: boolean;
  interimResults: boolean;
  lang: string;
  onresult: ((event: SpeechRecognitionEventLike) => void) | null;
  onerror: ((event: { error: string }) => void) | null;
  start: () => void;
  stop: () => void;
}

interface AudioRecorderProps {
  recorder: UseAudioRecorderResult;
  onTranscriptUpdate?: (transcript: string) => void;
}

function formatDuration(seconds: number): string {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export const AudioRecorder: React.FC<AudioRecorderProps> = ({ recorder, onTranscriptUpdate }) => {
  const { audioUrl, duration, isRecording, error, startRecording, stopRecording, resetRecording } =
    recorder;
  const [speechSupported, setSpeechSupported] = useState(false);
  const [liveTranscript, setLiveTranscript] = useState('');
  const recognitionRef = useRef<SpeechRecognitionLike | null>(null);

  useEffect(() => {
    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionLike;
      webkitSpeechRecognition?: new () => SpeechRecognitionLike;
    };
    setSpeechSupported(Boolean(win.SpeechRecognition || win.webkitSpeechRecognition));
    return () => {
      recognitionRef.current?.stop();
    };
  }, []);

  const handleStart = async () => {
    setLiveTranscript('');
    await startRecording();

    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionLike;
      webkitSpeechRecognition?: new () => SpeechRecognitionLike;
    };
    const SpeechRec = win.SpeechRecognition || win.webkitSpeechRecognition;
    if (SpeechRec) {
      try {
        const recognition = new SpeechRec();
        recognition.continuous = true;
        recognition.interimResults = true;
        recognition.lang = 'en-US';
        recognition.onresult = (event) => {
          let combined = '';
          for (let i = 0; i < event.results.length; i++) {
            combined += event.results[i][0].transcript + ' ';
          }
          const trimmed = combined.trim();
          setLiveTranscript(trimmed);
          onTranscriptUpdate?.(trimmed);
        };
        recognition.onerror = () => {
          // Non-fatal: audio recording still continues
        };
        recognition.start();
        recognitionRef.current = recognition;
      } catch {
        // Ignore speech recognition startup errors
      }
    }
  };

  const handleStop = () => {
    recognitionRef.current?.stop();
    recognitionRef.current = null;
    stopRecording();
  };

  const handleReset = () => {
    recognitionRef.current?.stop();
    recognitionRef.current = null;
    setLiveTranscript('');
    resetRecording();
  };

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5 shadow-sm space-y-3">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h3 className="text-sm font-semibold text-gray-900 flex items-center gap-2">
            <Volume2 className="w-4 h-4 text-indigo-600" />
            Voice Recording & Speech Transcription
          </h3>
          <p className="text-xs text-gray-500 mt-0.5">
            {speechSupported
              ? 'Browser speech-to-text will transcribe your answer as you speak.'
              : 'Record your audio answer (live transcription requires Chrome/Edge).'}
          </p>
        </div>

        <div className="flex items-center gap-2">
          <span className="font-mono text-sm font-semibold text-gray-700 px-2.5 py-1 bg-gray-100 rounded-md">
            {formatDuration(duration)}
          </span>

          {!isRecording ? (
            <button
              type="button"
              onClick={handleStart}
              className="px-3.5 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-medium flex items-center gap-1.5 transition-colors"
            >
              <Mic className="w-4 h-4" /> Record
            </button>
          ) : (
            <button
              type="button"
              onClick={handleStop}
              className="px-3.5 py-2 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-xs font-medium flex items-center gap-1.5 animate-pulse transition-colors"
            >
              <Square className="w-3.5 h-3.5" /> Stop
            </button>
          )}

          {audioUrl && !isRecording && (
            <button
              type="button"
              onClick={handleReset}
              className="p-2 rounded-lg border border-gray-200 text-gray-600 hover:bg-gray-50"
              title="Reset recording"
            >
              <RotateCcw className="w-4 h-4" />
            </button>
          )}
        </div>
      </div>

      {error && (
        <div className="text-xs text-rose-600 bg-rose-50 border border-rose-200 rounded-lg p-2.5">
          {error}
        </div>
      )}

      {liveTranscript && (
        <div className="p-3 rounded-lg bg-slate-50 border border-slate-200 text-xs text-slate-700">
          <span className="font-semibold text-slate-900">Live Transcript: </span>
          {liveTranscript}
        </div>
      )}

      {audioUrl && (
        <div className="pt-1">
          <audio controls src={audioUrl} className="w-full h-10" />
        </div>
      )}
    </div>
  );
};
