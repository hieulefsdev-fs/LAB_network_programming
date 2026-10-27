import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User, Question, ExamSession, QuestionOption } from '../../types';
import { MOCK_QUESTIONS } from '../../app/store';
import { formatTimeSeconds } from '../../lib/utils';
import { 
  Clock, 
  Flag, 
  ChevronLeft, 
  ChevronRight, 
  Send, 
  CheckCircle2, 
  AlertTriangle, 
  BookOpen, 
  Award,
  ArrowRight
} from 'lucide-react';

interface StudentExamViewProps {
  user: User;
  session: ExamSession;
  onFinishExam: (score: number) => void;
  onExitExam: () => void;
}

export const StudentExamView: React.FC<StudentExamViewProps> = ({
  user,
  session,
  onFinishExam,
  onExitExam,
}) => {
  const questions: Question[] = MOCK_QUESTIONS;
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState<Record<string, string>>({}); // questionId -> optionId
  const [flaggedIds, setFlaggedIds] = useState<string[]>([]);
  const [timeLeft, setTimeLeft] = useState(session.durationMinutes * 60);
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [isSubmitted, setIsSubmitted] = useState(false);
  const [finalScore, setFinalScore] = useState<number | null>(null);

  // Timer countdown
  useEffect(() => {
    if (isSubmitted) return;
    const interval = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(interval);
          handleAutoSubmit();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(interval);
  }, [isSubmitted]);

  const currentQ = questions[currentQuestionIndex] || questions[0];
  const isFlagged = currentQ ? flaggedIds.includes(currentQ.id) : false;
  const selectedOptionId = currentQ ? answers[currentQ.id] : undefined;

  // Keyboard navigation & quick option selection (A, B, C, D, Left, Right, F)
  useEffect(() => {
    if (isSubmitted || !currentQ) return;
    const handleKeyDown = (e: KeyboardEvent) => {
      if (['INPUT', 'TEXTAREA'].includes((e.target as HTMLElement).tagName)) return;
      const key = e.key.toUpperCase();
      if (['A', 'B', 'C', 'D'].includes(key)) {
        const opt = currentQ.options.find((o) => o.label === key);
        if (opt) handleSelectOption(opt.id);
      } else if (e.key === 'ArrowLeft') {
        setCurrentQuestionIndex((prev) => Math.max(0, prev - 1));
      } else if (e.key === 'ArrowRight') {
        setCurrentQuestionIndex((prev) => Math.min(questions.length - 1, prev + 1));
      } else if (key === 'F') {
        toggleFlag(currentQ.id);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [currentQuestionIndex, isSubmitted, currentQ]);

  const handleSelectOption = (optionId: string) => {
    if (isSubmitted) return;
    setAnswers((prev) => ({
      ...prev,
      [currentQ.id]: optionId,
    }));
  };

  const toggleFlag = (questionId: string) => {
    setFlaggedIds((prev) =>
      prev.includes(questionId)
        ? prev.filter((id) => id !== questionId)
        : [...prev, questionId]
    );
  };

  const answeredCount = Object.keys(answers).length;
  const unansweredCount = questions.length - answeredCount;
  const flaggedCount = flaggedIds.length;

  const calculateScore = () => {
    let correct = 0;
    questions.forEach((q) => {
      if (answers[q.id] === q.correctOptionId) {
        correct += 1;
      }
    });
    const score = Math.round((correct / questions.length) * 10 * 100) / 100;
    return score;
  };

  const handleConfirmSubmit = () => {
    setShowConfirmModal(false);
    const score = calculateScore();
    setFinalScore(score);
    setIsSubmitted(true);
    onFinishExam(score);
  };

  const handleAutoSubmit = () => {
    if (isSubmitted) return;
    const score = calculateScore();
    setFinalScore(score);
    setIsSubmitted(true);
    onFinishExam(score);
  };

  const isLowTime = timeLeft < 300 && !isSubmitted; // under 5 minutes

  return (
    <div className="min-h-[calc(100vh-4rem)] flex flex-col bg-slate-100 dark:bg-[#070D1B] text-slate-800 dark:text-slate-100 transition-colors duration-300">
      
      {/* Top Exam Navigation Bar with DAU Crest */}
      <div className="sticky top-16 z-30 bg-white/95 dark:bg-slate-900/95 backdrop-blur-md border-b border-slate-200 dark:border-slate-800 shadow-sm px-4 sm:px-6 py-2.5">
        <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-3">
          
          {/* Exam info */}
          <div className="flex items-center space-x-3">
            <div className="w-9 h-9 rounded-xl bg-white p-1 border border-slate-200 dark:border-slate-700 hidden sm:flex items-center justify-center shadow-sm shrink-0">
              <img src="/logo-dau.png" alt="DAU" className="w-full h-full object-contain" />
            </div>
            <div>
              <div className="flex items-center space-x-2">
                <span className="px-2 py-0.5 rounded bg-blue-100 dark:bg-blue-950 text-dau-blue dark:text-blue-400 font-bold text-[10px]">
                  {session.subjectCode}
                </span>
                <h2 className="text-sm sm:text-base font-bold text-dau-navy dark:text-white leading-tight line-clamp-1">
                  {session.title}
                </h2>
              </div>
              <div className="flex items-center space-x-2 text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                <span>{session.roomName}</span>
                <span>•</span>
                <span>Thí sinh: <strong className="text-slate-800 dark:text-slate-200">{user.fullName} ({user.studentCode})</strong></span>
              </div>
            </div>
          </div>

          {/* Center/Right: Synchronized Timer with Morphing Pulse Alert */}
          <div className="flex items-center space-x-3 ml-auto">
            <motion.div
              animate={isLowTime ? { scale: [1, 1.05, 1], backgroundColor: ['#FEE2E2', '#FECACA', '#FEE2E2'] } : {}}
              transition={{ repeat: Infinity, duration: 1.5 }}
              className={`flex items-center space-x-2 px-3.5 py-1.5 rounded-xl border text-sm font-mono font-bold transition-colors ${
                isLowTime
                  ? 'border-red-300 text-red-600 bg-red-50 dark:bg-red-950/80'
                  : 'border-slate-200 dark:border-slate-700 text-dau-navy dark:text-white bg-slate-50 dark:bg-slate-800'
              }`}
            >
              <Clock className={`w-4 h-4 ${isLowTime ? 'text-red-500 animate-pulse' : 'text-dau-blue dark:text-blue-400'}`} />
              <span>{formatTimeSeconds(timeLeft)}</span>
            </motion.div>

            {/* Submit button */}
            {!isSubmitted && (
              <motion.button
                whileHover={{ scale: 1.02 }}
                whileTap={{ scale: 0.98 }}
                onClick={() => setShowConfirmModal(true)}
                className="px-4 py-2 rounded-xl bg-gradient-to-r from-dau-orange to-amber-500 text-white font-bold text-xs sm:text-sm shadow-md shadow-dau-orange/20 flex items-center space-x-1.5"
              >
                <Send className="w-4 h-4" />
                <span>Nộp bài</span>
              </motion.button>
            )}
          </div>
        </div>
      </div>

      {/* Main Exam Workspace */}
      <div className="max-w-7xl mx-auto w-full px-4 sm:px-6 py-6 flex-1 grid grid-cols-1 lg:grid-cols-12 gap-6">
        
        {/* Left Column (8 cols): Question Card */}
        <div className="lg:col-span-8 flex flex-col space-y-4">
          <motion.div
            key={currentQ.id}
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.2 }}
            className="bg-white dark:bg-slate-900 rounded-3xl p-6 sm:p-8 shadow-sm border border-slate-200 dark:border-slate-800 flex-1 flex flex-col justify-between transition-colors duration-300"
          >
            <div>
              {/* Question Header: Tag, Points, Flag button */}
              <div className="flex items-center justify-between pb-4 border-b border-slate-100 dark:border-slate-800">
                <div className="flex items-center space-x-2">
                  <span className="px-3 py-1 rounded-full bg-dau-blue text-white text-xs font-extrabold tracking-wide">
                    CÂU {currentQuestionIndex + 1} / {questions.length}
                  </span>
                  <span className="px-2.5 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300 text-xs font-semibold">
                    {currentQ.difficulty === 'EASY' ? 'Nhận biết' : currentQ.difficulty === 'MEDIUM' ? 'Thông hiểu' : 'Vận dụng cao'}
                  </span>
                  <span className="text-xs text-slate-400 font-medium">({currentQ.points} điểm)</span>
                </div>

                <button
                  type="button"
                  onClick={() => toggleFlag(currentQ.id)}
                  className={`flex items-center space-x-1 px-3 py-1.5 rounded-xl text-xs font-semibold transition-all ${
                    isFlagged
                      ? 'bg-amber-100 dark:bg-amber-950/80 text-amber-700 dark:text-amber-300 border border-amber-300 dark:border-amber-700 shadow-sm'
                      : 'bg-slate-50 dark:bg-slate-800 text-slate-500 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-700 border border-slate-200 dark:border-slate-700'
                  }`}
                >
                  <Flag className={`w-3.5 h-3.5 ${isFlagged ? 'fill-amber-500 text-amber-500' : ''}`} />
                  <span>{isFlagged ? 'Đã đánh dấu' : 'Đánh dấu xem lại'}</span>
                </button>
              </div>

              {/* Question Content */}
              <div className="py-6">
                <p className="text-base sm:text-lg font-medium text-slate-900 dark:text-slate-100 leading-relaxed">
                  {currentQ.content}
                </p>
                {currentQ.imageUrl && (
                  <div className="mt-4 rounded-2xl overflow-hidden border border-slate-200 dark:border-slate-700 max-w-md">
                    <img src={currentQ.imageUrl} alt="Minh họa" className="w-full h-auto object-cover" />
                  </div>
                )}
              </div>

              {/* Question Options with Scoped Morphing Indicator */}
              <div className="space-y-3 pt-2">
                {currentQ.options.map((opt: QuestionOption) => {
                  const isSelected = selectedOptionId === opt.id;
                  return (
                    <div
                      key={opt.id}
                      onClick={() => !isSubmitted && handleSelectOption(opt.id)}
                      className={`relative p-4 rounded-2xl cursor-pointer transition-all duration-200 border text-slate-800 dark:text-slate-200 ${
                        isSelected
                          ? 'border-dau-blue dark:border-blue-500 shadow-md shadow-dau-blue/10 bg-white dark:bg-slate-900 font-medium'
                          : 'border-slate-200 dark:border-slate-700 hover:border-slate-300 dark:hover:border-slate-600 hover:bg-slate-50/80 dark:hover:bg-slate-800/80 bg-white dark:bg-slate-900/60'
                      }`}
                    >
                      {/* Morphing Active Pill Indicator - Scoped to this question */}
                      {isSelected && (
                        <motion.div
                          layoutId={`active-opt-${currentQ.id}`}
                          className="absolute inset-0 rounded-2xl bg-blue-50/80 dark:bg-blue-950/60 border-2 border-dau-blue dark:border-blue-400 pointer-events-none"
                          transition={{ type: 'spring', stiffness: 450, damping: 30 }}
                        />
                      )}

                      <div className="relative z-10 flex items-start space-x-3.5">
                        <div
                          className={`w-7 h-7 rounded-xl flex items-center justify-center font-bold text-xs shrink-0 transition-colors ${
                            isSelected
                              ? 'bg-dau-blue text-white shadow'
                              : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
                          }`}
                        >
                          {opt.label}
                        </div>
                        <div className="text-sm sm:text-base text-slate-800 dark:text-slate-200 flex-1 pt-0.5">
                          {opt.content}
                        </div>
                        {isSelected && (
                          <motion.div initial={{ scale: 0 }} animate={{ scale: 1 }} className="text-dau-blue dark:text-blue-400 pt-0.5">
                            <CheckCircle2 className="w-5 h-5" />
                          </motion.div>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

              {/* Bottom Card Navigation: Prev / Next / Clear */}
              <div className="flex items-center justify-between pt-8 border-t border-slate-100 dark:border-slate-800 mt-6">
                <button
                  type="button"
                  disabled={currentQuestionIndex === 0}
                  onClick={() => setCurrentQuestionIndex((prev) => Math.max(0, prev - 1))}
                  className="px-4 py-2 rounded-xl text-xs sm:text-sm font-semibold border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 disabled:opacity-40 disabled:pointer-events-none flex items-center space-x-1"
                >
                  <ChevronLeft className="w-4 h-4" />
                  <span>Câu trước</span>
                </button>

                <span className="text-xs text-slate-400 hidden sm:inline-block">
                  Phím tắt: <kbd className="px-1.5 py-0.5 bg-slate-100 dark:bg-slate-800 rounded border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 font-mono">A, B, C, D</kbd>
                </span>

                <button
                  type="button"
                  disabled={currentQuestionIndex === questions.length - 1}
                  onClick={() => setCurrentQuestionIndex((prev) => Math.min(questions.length - 1, prev + 1))}
                  className="px-4 py-2 rounded-xl text-xs sm:text-sm font-semibold bg-dau-navy dark:bg-blue-600 text-white hover:bg-slate-800 dark:hover:bg-blue-700 disabled:opacity-40 disabled:pointer-events-none flex items-center space-x-1 shadow"
                >
                  <span>Câu tiếp theo</span>
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>
            </motion.div>
        </div>

        {/* Right Column (4 cols): Question Grid Palette & Progress */}
        <div className="lg:col-span-4 space-y-4">
          <div className="bg-white dark:bg-slate-900 rounded-3xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 sticky top-36 transition-colors duration-300">
            
            {/* Header progress count */}
            <div className="flex items-center justify-between pb-3 border-b border-slate-100 dark:border-slate-800">
              <span className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wider">
                Lưới câu hỏi
              </span>
              <span className="text-xs font-bold text-dau-blue dark:text-blue-400 bg-blue-50 dark:bg-blue-950 px-2.5 py-1 rounded-full border border-blue-200 dark:border-blue-800">
                Đã làm: {answeredCount}/{questions.length}
              </span>
            </div>

            {/* Legend */}
            <div className="grid grid-cols-3 gap-2 py-3 text-[11px] text-slate-600 dark:text-slate-400 border-b border-slate-100 dark:border-slate-800">
              <div className="flex items-center space-x-1.5">
                <span className="w-3 h-3 rounded bg-emerald-500" />
                <span>Đã làm ({answeredCount})</span>
              </div>
              <div className="flex items-center space-x-1.5">
                <span className="w-3 h-3 rounded bg-amber-400" />
                <span>Cờ ({flaggedCount})</span>
              </div>
              <div className="flex items-center space-x-1.5">
                <span className="w-3 h-3 rounded bg-slate-200 dark:bg-slate-700" />
                <span>Chưa ({unansweredCount})</span>
              </div>
            </div>

            {/* Question Grid Buttons (1..N) with Spring Morphing */}
            <div className="grid grid-cols-4 sm:grid-cols-6 lg:grid-cols-4 gap-2.5 py-4 max-h-[360px] overflow-y-auto pr-1">
              {questions.map((q, idx) => {
                const isCurrent = idx === currentQuestionIndex;
                const isAns = answers[q.id] !== undefined;
                const isFlg = flaggedIds.includes(q.id);

                let btnColor = 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-700 border-slate-200 dark:border-slate-700';
                if (isFlg) {
                  btnColor = 'bg-amber-400 text-amber-950 font-bold border-amber-500 shadow-sm';
                } else if (isAns) {
                  btnColor = 'bg-emerald-500 text-white font-bold border-emerald-600 shadow-sm';
                }

                return (
                  <motion.button
                    key={q.id}
                    whileHover={{ scale: 1.08 }}
                    whileTap={{ scale: 0.95 }}
                    onClick={() => setCurrentQuestionIndex(idx)}
                    className={`relative h-10 rounded-xl text-xs font-bold flex items-center justify-center border transition-all ${btnColor} ${
                      isCurrent ? 'ring-2 ring-dau-blue dark:ring-blue-400 ring-offset-2 dark:ring-offset-slate-900 scale-105' : ''
                    }`}
                  >
                    <span>{idx + 1}</span>
                    {isFlg && (
                      <span className="absolute -top-1 -right-1 w-2.5 h-2.5 bg-amber-600 rounded-full border border-white" />
                    )}
                  </motion.button>
                );
              })}
            </div>

            {/* Live Progress Bar */}
            <div className="pt-2">
              <div className="flex justify-between text-xs text-slate-500 dark:text-slate-400 mb-1 font-medium">
                <span>Tiến độ hoàn thành</span>
                <span>{Math.round((answeredCount / questions.length) * 100)}%</span>
              </div>
              <div className="w-full bg-slate-100 dark:bg-slate-800 rounded-full h-2.5 overflow-hidden">
                <motion.div
                  className="bg-gradient-to-r from-dau-blue to-emerald-500 h-2.5 rounded-full"
                  initial={{ width: 0 }}
                  animate={{ width: `${(answeredCount / questions.length) * 100}%` }}
                  transition={{ duration: 0.4 }}
                />
              </div>
            </div>

            {/* Quick Submit Trigger button in sidebar */}
            {!isSubmitted && (
              <button
                type="button"
                onClick={() => setShowConfirmModal(true)}
                className="w-full mt-5 py-3 rounded-xl bg-gradient-to-r from-dau-orange to-amber-500 text-white font-bold text-xs uppercase tracking-wider shadow-lg shadow-dau-orange/20 hover:brightness-105 transition-all flex items-center justify-center space-x-2"
              >
                <Send className="w-4 h-4" />
                <span>Nộp bài & Hoàn thành</span>
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Morphing Confirmation Submission Modal */}
      <AnimatePresence>
        {showConfirmModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setShowConfirmModal(false)}
              className="absolute inset-0 bg-slate-900/60 dark:bg-slate-950/80 backdrop-blur-sm"
            />

            <motion.div
              initial={{ opacity: 0, scale: 0.9, y: 20 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              exit={{ opacity: 0, scale: 0.9, y: 20 }}
              transition={{ type: 'spring', stiffness: 450, damping: 30 }}
              className="relative w-full max-w-md bg-white dark:bg-slate-900 rounded-3xl p-6 sm:p-8 shadow-2xl border border-slate-100 dark:border-slate-800 text-slate-800 dark:text-slate-100 z-10"
            >
              <div className="text-center space-y-4">
                <div className="w-16 h-16 mx-auto rounded-2xl bg-amber-100 dark:bg-amber-950/80 text-dau-orange dark:text-amber-400 flex items-center justify-center shadow-inner">
                  <AlertTriangle className="w-8 h-8" />
                </div>

                <div className="space-y-1">
                  <h3 className="text-xl font-extrabold text-dau-navy dark:text-white">
                    Xác nhận nộp bài thi?
                  </h3>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    Bạn sẽ không thể thay đổi đáp án sau khi nộp.
                  </p>
                </div>

                {/* Submission stats summary */}
                <div className="grid grid-cols-2 gap-3 py-2 text-left">
                  <div className="p-3 rounded-2xl bg-emerald-50 dark:bg-emerald-950/50 border border-emerald-200 dark:border-emerald-800 text-emerald-900 dark:text-emerald-200">
                    <span className="text-[11px] font-semibold text-emerald-700 dark:text-emerald-400 block">Số câu đã trả lời</span>
                    <span className="text-2xl font-black text-emerald-600 dark:text-emerald-400">{answeredCount}</span>
                    <span className="text-xs text-emerald-700 dark:text-emerald-400"> / {questions.length} câu</span>
                  </div>

                  <div className="p-3 rounded-2xl bg-amber-50 dark:bg-amber-950/50 border border-amber-200 dark:border-amber-800 text-amber-900 dark:text-amber-200">
                    <span className="text-[11px] font-semibold text-amber-700 dark:text-amber-400 block">Số câu chưa làm</span>
                    <span className="text-2xl font-black text-amber-600 dark:text-amber-400">{unansweredCount}</span>
                    <span className="text-xs text-amber-700 dark:text-amber-400"> câu bỏ trống</span>
                  </div>
                </div>

                {unansweredCount > 0 && (
                  <p className="text-xs text-amber-700 dark:text-amber-300 bg-amber-50 dark:bg-amber-950/60 p-2.5 rounded-xl border border-amber-200 dark:border-amber-800">
                    ⚠️ Bạn vẫn còn {unansweredCount} câu chưa chọn đáp án. Bạn có chắc chắn muốn nộp không?
                  </p>
                )}

                {/* Modal Buttons */}
                <div className="grid grid-cols-2 gap-3 pt-3">
                  <button
                    type="button"
                    onClick={() => setShowConfirmModal(false)}
                    className="py-2.5 px-4 rounded-xl border border-slate-300 dark:border-slate-700 font-bold text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800 text-xs sm:text-sm"
                  >
                    Tiếp tục làm bài
                  </button>

                  <button
                    type="button"
                    onClick={handleConfirmSubmit}
                    className="py-2.5 px-4 rounded-xl bg-gradient-to-r from-dau-orange to-amber-500 font-bold text-white hover:brightness-105 shadow-md shadow-dau-orange/20 text-xs sm:text-sm"
                  >
                    Nộp bài ngay
                  </button>
                </div>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>

      {/* Morphing Score Result Modal after Submission */}
      <AnimatePresence>
        {isSubmitted && finalScore !== null && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              className="absolute inset-0 bg-slate-900/70 dark:bg-slate-950/80 backdrop-blur-md"
            />

            <motion.div
              initial={{ opacity: 0, scale: 0.8, y: 30 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              transition={{ type: 'spring', stiffness: 400, damping: 28 }}
              className="relative w-full max-w-lg bg-white dark:bg-slate-900 rounded-3xl p-8 shadow-2xl border border-slate-100 dark:border-slate-800 text-center space-y-6 z-10"
            >
              <div className="w-20 h-20 mx-auto rounded-3xl bg-gradient-to-tr from-emerald-500 to-teal-400 text-white flex items-center justify-center shadow-xl shadow-emerald-500/25">
                <Award className="w-10 h-10" />
              </div>

              <div className="space-y-1">
                <span className="px-3 py-1 rounded-full bg-emerald-100 dark:bg-emerald-950/80 text-emerald-800 dark:text-emerald-300 text-xs font-bold uppercase tracking-wider">
                  Nộp bài thành công
                </span>
                <h3 className="text-2xl font-extrabold text-dau-navy dark:text-white pt-2">
                  Hoàn thành bài thi!
                </h3>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  {session.title} • {session.subjectName}
                </p>
              </div>

              {/* Score Card Display */}
              <div className="bg-gradient-to-br from-slate-50 to-blue-50/60 dark:from-slate-800 dark:to-blue-950/50 p-6 rounded-2xl border border-blue-100 dark:border-blue-900 space-y-3">
                <div className="text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider">
                  Điểm chấm tự động sơ bộ (Hệ 10)
                </div>
                <div className="text-5xl font-black text-dau-blue dark:text-blue-400 tracking-tight">
                  {finalScore.toFixed(2)}
                  <span className="text-xl font-bold text-slate-400"> / 10.0</span>
                </div>
                <div className="text-xs text-slate-600 dark:text-slate-300 font-medium">
                  Kết quả chính thức sẽ được Phòng Đào tạo duyệt và công bố theo quy chế.
                </div>
              </div>

              <div className="pt-2">
                <button
                  type="button"
                  onClick={onExitExam}
                  className="w-full py-3 px-6 rounded-xl bg-dau-navy dark:bg-blue-600 hover:bg-slate-800 dark:hover:bg-blue-700 text-white font-bold text-sm shadow-lg flex items-center justify-center space-x-2 transition-all"
                >
                  <span>Quay về trang Lịch thi cá nhân</span>
                  <ArrowRight className="w-4 h-4" />
                </button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>

    </div>
  );
};
