import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User, Question, ExamDraft } from '../../types';
import { MOCK_QUESTIONS, MOCK_EXAM_DRAFTS } from '../../app/store';
import { 
  Plus, 
  Search, 
  Filter, 
  BookOpen, 
  Layers, 
  CheckCircle, 
  AlertCircle, 
  Clock, 
  Send, 
  Edit3, 
  Trash2, 
  Eye,
  FileCheck,
  ChevronDown
} from 'lucide-react';

interface LecturerViewProps {
  user: User;
}

export const LecturerView: React.FC<LecturerViewProps> = ({ user }) => {
  const [activeTab, setActiveTab] = useState<'QUESTIONS' | 'EXAMS'>('QUESTIONS');
  const [questions, setQuestions] = useState<Question[]>(MOCK_QUESTIONS);
  const [examDrafts, setExamDrafts] = useState<ExamDraft[]>(MOCK_EXAM_DRAFTS);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedDifficulty, setSelectedDifficulty] = useState<string>('ALL');
  const [showAddModal, setShowAddModal] = useState(false);
  const [previewQuestion, setPreviewQuestion] = useState<Question | null>(null);

  // New question form state
  const [newContent, setNewContent] = useState('');
  const [newDifficulty, setNewDifficulty] = useState<'EASY' | 'MEDIUM' | 'HARD'>('MEDIUM');
  const [optA, setOptA] = useState('');
  const [optB, setOptB] = useState('');
  const [optC, setOptC] = useState('');
  const [optD, setOptD] = useState('');
  const [correctOpt, setCorrectOpt] = useState<'A' | 'B' | 'C' | 'D'>('A');

  const filteredQuestions = questions.filter((q) => {
    const matchesSearch = q.content.toLowerCase().includes(searchQuery.toLowerCase()) || q.code.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesDiff = selectedDifficulty === 'ALL' || q.difficulty === selectedDifficulty;
    return matchesSearch && matchesDiff;
  });

  const handleCreateQuestion = (e: React.FormEvent) => {
    e.preventDefault();
    const newQ: Question = {
      id: `q_${Date.now()}`,
      code: `LTM_${Math.floor(Math.random() * 900 + 100)}`,
      content: newContent,
      type: 'SINGLE_CHOICE',
      subjectName: 'Lập trình mạng',
      subjectCode: 'IT302',
      chapter: 'Chương 3: Lập trình Socket TCP/UDP',
      difficulty: newDifficulty,
      points: 0.25,
      options: [
        { id: `opt_${Date.now()}_a`, label: 'A', content: optA },
        { id: `opt_${Date.now()}_b`, label: 'B', content: optB },
        { id: `opt_${Date.now()}_c`, label: 'C', content: optC },
        { id: `opt_${Date.now()}_d`, label: 'D', content: optD },
      ],
      correctOptionId: `opt_${Date.now()}_${correctOpt.toLowerCase()}`,
    };

    setQuestions([newQ, ...questions]);
    setShowAddModal(false);
    // reset form
    setNewContent('');
    setOptA('');
    setOptB('');
    setOptC('');
    setOptD('');
  };

  const handleSubmitDraft = (draftId: string) => {
    setExamDrafts((prev) =>
      prev.map((d) => (d.id === draftId ? { ...d, status: 'SUBMITTED' } : d))
    );
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      {/* Header with Title and Tabs */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Cổng Giảng Viên - Ngân Hàng Câu Hỏi & Đề Thi
          </h1>
          <p className="text-xs text-slate-500">
            Giảng viên: <strong className="text-slate-800">{user.fullName}</strong> • Khoa Công nghệ Thông tin DAU
          </p>
        </div>

        {/* Tab Switcher with Morphing Pill */}
        <div className="flex bg-slate-200/80 p-1 rounded-2xl relative">
          <button
            type="button"
            onClick={() => setActiveTab('QUESTIONS')}
            className={`relative px-4 py-2 text-xs font-bold rounded-xl transition-colors z-10 ${
              activeTab === 'QUESTIONS' ? 'text-dau-blue' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            {activeTab === 'QUESTIONS' && (
              <motion.div
                layoutId="lecturer-tab-pill"
                className="absolute inset-0 bg-white rounded-xl shadow-sm"
                transition={{ type: 'spring', stiffness: 450, damping: 30 }}
              />
            )}
            <span className="relative z-10 flex items-center gap-1.5">
              <BookOpen className="w-4 h-4" />
              <span>Ngân hàng câu hỏi ({questions.length})</span>
            </span>
          </button>

          <button
            type="button"
            onClick={() => setActiveTab('EXAMS')}
            className={`relative px-4 py-2 text-xs font-bold rounded-xl transition-colors z-10 ${
              activeTab === 'EXAMS' ? 'text-dau-blue' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            {activeTab === 'EXAMS' && (
              <motion.div
                layoutId="lecturer-tab-pill"
                className="absolute inset-0 bg-white rounded-xl shadow-sm"
                transition={{ type: 'spring', stiffness: 450, damping: 30 }}
              />
            )}
            <span className="relative z-10 flex items-center gap-1.5">
              <Layers className="w-4 h-4" />
              <span>Quản lý đề thi ({examDrafts.length})</span>
            </span>
          </button>
        </div>
      </div>

      {/* Tab 1: Questions Management */}
      {activeTab === 'QUESTIONS' && (
        <div className="space-y-4">
          {/* Action & Filter Toolbar */}
          <div className="flex flex-col sm:flex-row items-center justify-between gap-3 bg-white p-4 rounded-2xl border border-slate-200 shadow-sm">
            <div className="flex items-center space-x-3 w-full sm:w-auto">
              {/* Search */}
              <div className="relative w-full sm:w-80">
                <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  placeholder="Tìm câu hỏi theo nội dung, mã..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="w-full pl-9 pr-4 py-2 rounded-xl text-xs border border-slate-200 focus:outline-none focus:border-dau-blue"
                />
              </div>

              {/* Difficulty Filter */}
              <select
                value={selectedDifficulty}
                onChange={(e) => setSelectedDifficulty(e.target.value)}
                className="px-3 py-2 rounded-xl text-xs border border-slate-200 bg-white text-slate-700 font-medium focus:outline-none focus:border-dau-blue"
              >
                <option value="ALL">Mọi độ khó</option>
                <option value="EASY">Nhận biết (Dễ)</option>
                <option value="MEDIUM">Thông hiểu (Vừa)</option>
                <option value="HARD">Vận dụng cao (Khó)</option>
              </select>
            </div>

            <motion.button
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              onClick={() => setShowAddModal(true)}
              className="w-full sm:w-auto px-4 py-2 rounded-xl bg-dau-blue text-white font-bold text-xs shadow-md shadow-dau-blue/20 flex items-center justify-center space-x-1.5"
            >
              <Plus className="w-4 h-4" />
              <span>Thêm câu hỏi mới</span>
            </motion.button>
          </div>

          {/* Questions List */}
          <div className="space-y-3">
            {filteredQuestions.map((q, idx) => (
              <motion.div
                key={q.id}
                layout
                className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm hover:border-slate-300 transition-all space-y-3"
              >
                <div className="flex items-start justify-between gap-4">
                  <div className="space-y-1">
                    <div className="flex items-center space-x-2">
                      <span className="font-mono text-xs font-bold text-dau-blue bg-blue-50 px-2 py-0.5 rounded border border-blue-200">
                        {q.code}
                      </span>
                      <span className="text-xs font-semibold text-slate-500">
                        {q.chapter}
                      </span>
                      <span
                        className={`text-[10px] font-bold px-2 py-0.5 rounded ${
                          q.difficulty === 'EASY'
                            ? 'bg-emerald-100 text-emerald-800'
                            : q.difficulty === 'MEDIUM'
                            ? 'bg-blue-100 text-blue-800'
                            : 'bg-rose-100 text-rose-800'
                        }`}
                      >
                        {q.difficulty === 'EASY' ? 'Nhận biết' : q.difficulty === 'MEDIUM' ? 'Thông hiểu' : 'Vận dụng cao'}
                      </span>
                    </div>

                    <p className="text-sm font-semibold text-slate-900 pt-1">
                      {q.content}
                    </p>
                  </div>

                  {/* Actions */}
                  <div className="flex items-center space-x-2 shrink-0">
                    <button
                      onClick={() => setPreviewQuestion(previewQuestion?.id === q.id ? null : q)}
                      className="p-1.5 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
                      title="Xem đáp án"
                    >
                      <Eye className="w-4 h-4" />
                    </button>
                    <button
                      className="p-1.5 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
                      title="Chỉnh sửa"
                    >
                      <Edit3 className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                {/* Option preview if expanded */}
                {previewQuestion?.id === q.id && (
                  <motion.div
                    initial={{ opacity: 0, height: 0 }}
                    animate={{ opacity: 1, height: 'auto' }}
                    className="pt-3 border-t border-slate-100 grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs"
                  >
                    {q.options.map((opt) => {
                      const isCorrect = opt.id === q.correctOptionId;
                      return (
                        <div
                          key={opt.id}
                          className={`p-2.5 rounded-xl border flex items-center space-x-2 ${
                            isCorrect
                              ? 'bg-emerald-50 border-emerald-300 text-emerald-900 font-bold'
                              : 'bg-slate-50 border-slate-200 text-slate-700'
                          }`}
                        >
                          <span className={`w-5 h-5 rounded-lg flex items-center justify-center text-xs ${isCorrect ? 'bg-emerald-600 text-white' : 'bg-slate-200 text-slate-600'}`}>
                            {opt.label}
                          </span>
                          <span className="flex-1">{opt.content}</span>
                          {isCorrect && <CheckCircle className="w-4 h-4 text-emerald-600" />}
                        </div>
                      );
                    })}
                  </motion.div>
                )}
              </motion.div>
            ))}
          </div>
        </div>
      )}

      {/* Tab 2: Exam Drafts Management */}
      {activeTab === 'EXAMS' && (
        <div className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {examDrafts.map((draft) => {
              const isUnderReview = draft.status === 'UNDER_REVIEW';
              const isApproved = draft.status === 'APPROVED';
              const isRevision = draft.status === 'NEEDS_REVISION';
              const isDraft = draft.status === 'DRAFT';

              return (
                <div key={draft.id} className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm flex flex-col justify-between space-y-4">
                  <div className="space-y-3">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold text-dau-blue bg-blue-50 px-2.5 py-1 rounded-full border border-blue-200">
                        {draft.subjectCode}
                      </span>
                      <span
                        className={`text-[11px] font-bold px-2.5 py-0.5 rounded-full ${
                          isApproved
                            ? 'bg-emerald-100 text-emerald-800'
                            : isUnderReview
                            ? 'bg-indigo-100 text-indigo-800'
                            : isRevision
                            ? 'bg-rose-100 text-rose-800'
                            : 'bg-slate-100 text-slate-700'
                        }`}
                      >
                        {isApproved ? 'Đã duyệt chính thức' : isUnderReview ? 'Đang thẩm định' : isRevision ? 'Cần chỉnh sửa' : 'Bản nháp'}
                      </span>
                    </div>

                    <h3 className="text-base font-bold text-dau-navy leading-snug">
                      {draft.title}
                    </h3>

                    <div className="text-xs text-slate-500 space-y-1">
                      <div>Thời lượng: <strong className="text-slate-700">{draft.durationMinutes} phút</strong> ({draft.totalQuestions} câu)</div>
                      <div>Nộp lúc: <strong className="text-slate-700">{draft.submittedAt}</strong></div>
                    </div>

                    {draft.reviewComment && (
                      <div className="p-3 bg-slate-50 rounded-xl border border-slate-200 text-xs text-slate-600">
                        <strong className="text-slate-800 block mb-0.5">Nhận xét thẩm định:</strong>
                        {draft.reviewComment}
                      </div>
                    )}
                  </div>

                  {/* Actions */}
                  <div className="pt-2 border-t border-slate-100">
                    {isRevision && (
                      <button
                        onClick={() => handleSubmitDraft(draft.id)}
                        className="w-full py-2.5 rounded-xl bg-dau-orange text-white text-xs font-bold flex items-center justify-center space-x-1 shadow"
                      >
                        <Send className="w-3.5 h-3.5" />
                        <span>Chỉnh sửa & Nộp lại</span>
                      </button>
                    )}
                    {isDraft && (
                      <button
                        onClick={() => handleSubmitDraft(draft.id)}
                        className="w-full py-2.5 rounded-xl bg-dau-blue text-white text-xs font-bold flex items-center justify-center space-x-1 shadow"
                      >
                        <Send className="w-3.5 h-3.5" />
                        <span>Nộp cho Phòng Quản lý duyệt</span>
                      </button>
                    )}
                    {isApproved && (
                      <div className="text-center text-xs font-bold text-emerald-600 py-1 flex items-center justify-center gap-1">
                        <CheckCircle className="w-4 h-4" />
                        <span>Đã lưu kho đề chính thức</span>
                      </div>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* Modal: Add New Question */}
      <AnimatePresence>
        {showAddModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setShowAddModal(false)}
              className="absolute inset-0 bg-slate-900/60 backdrop-blur-sm"
            />

            <motion.div
              initial={{ opacity: 0, scale: 0.95, y: 15 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              exit={{ opacity: 0, scale: 0.95, y: 15 }}
              className="relative w-full max-w-2xl bg-white rounded-3xl p-6 sm:p-8 shadow-2xl border border-slate-100 z-10 max-h-[90vh] overflow-y-auto"
            >
              <h2 className="text-lg font-bold text-dau-navy mb-4 pb-2 border-b">
                Soạn câu hỏi trắc nghiệm mới (Môn Lập trình mạng)
              </h2>

              <form onSubmit={handleCreateQuestion} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">Nội dung câu hỏi</label>
                  <textarea
                    required
                    rows={3}
                    value={newContent}
                    onChange={(e) => setNewContent(e.target.value)}
                    placeholder="Nhập nội dung câu hỏi trắc nghiệm..."
                    className="w-full p-3 rounded-xl border border-slate-300 text-xs focus:outline-none focus:border-dau-blue"
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">Mức độ khó</label>
                    <select
                      value={newDifficulty}
                      onChange={(e) => setNewDifficulty(e.target.value as any)}
                      className="w-full p-2.5 rounded-xl border border-slate-300 text-xs bg-white focus:outline-none focus:border-dau-blue"
                    >
                      <option value="EASY">Nhận biết (Dễ)</option>
                      <option value="MEDIUM">Thông hiểu (Trung bình)</option>
                      <option value="HARD">Vận dụng cao (Khó)</option>
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">Đáp án đúng</label>
                    <select
                      value={correctOpt}
                      onChange={(e) => setCorrectOpt(e.target.value as any)}
                      className="w-full p-2.5 rounded-xl border border-slate-300 text-xs bg-white font-bold text-dau-blue focus:outline-none focus:border-dau-blue"
                    >
                      <option value="A">Phương án A</option>
                      <option value="B">Phương án B</option>
                      <option value="C">Phương án C</option>
                      <option value="D">Phương án D</option>
                    </select>
                  </div>
                </div>

                {/* Options inputs */}
                <div className="space-y-2 pt-2">
                  <label className="block text-xs font-semibold text-slate-700">Các phương án trả lời</label>
                  {(['A', 'B', 'C', 'D'] as const).map((letter) => {
                    const val = letter === 'A' ? optA : letter === 'B' ? optB : letter === 'C' ? optC : optD;
                    const setter = letter === 'A' ? setOptA : letter === 'B' ? setOptB : letter === 'C' ? setOptC : setOptD;
                    const isAns = correctOpt === letter;
                    return (
                      <div key={letter} className="flex items-center space-x-2">
                        <span className={`w-7 h-7 rounded-xl flex items-center justify-center font-bold text-xs ${isAns ? 'bg-emerald-500 text-white' : 'bg-slate-100 text-slate-600'}`}>
                          {letter}
                        </span>
                        <input
                          type="text"
                          required
                          value={val}
                          onChange={(e) => setter(e.target.value)}
                          placeholder={`Nội dung phương án ${letter}...`}
                          className="flex-1 p-2 rounded-xl border border-slate-300 text-xs focus:outline-none focus:border-dau-blue"
                        />
                      </div>
                    );
                  })}
                </div>

                <div className="flex justify-end space-x-3 pt-4 border-t">
                  <button
                    type="button"
                    onClick={() => setShowAddModal(false)}
                    className="px-4 py-2 rounded-xl border text-xs font-bold text-slate-600 hover:bg-slate-100"
                  >
                    Hủy bỏ
                  </button>
                  <button
                    type="submit"
                    className="px-5 py-2 rounded-xl bg-dau-blue text-white text-xs font-bold hover:bg-blue-700 shadow"
                  >
                    Lưu câu hỏi
                  </button>
                </div>
              </form>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};
