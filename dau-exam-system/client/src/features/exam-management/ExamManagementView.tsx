import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User, ExamDraft } from '../../types';
import { MOCK_EXAM_DRAFTS } from '../../app/store';
import { 
  CheckCircle2, 
  XCircle, 
  AlertTriangle, 
  Layers, 
  FileCheck, 
  Search, 
  Check, 
  RotateCcw,
  Sparkles
} from 'lucide-react';

interface ExamManagementViewProps {
  user: User;
}

export const ExamManagementView: React.FC<ExamManagementViewProps> = ({ user }) => {
  const [drafts, setDrafts] = useState<ExamDraft[]>(MOCK_EXAM_DRAFTS);
  const [selectedDraft, setSelectedDraft] = useState<ExamDraft | null>(drafts[0]);
  const [rejectReason, setRejectReason] = useState('');
  const [showRejectModal, setShowRejectModal] = useState(false);

  const handleApprove = (draftId: string) => {
    setDrafts((prev) =>
      prev.map((d) => (d.id === draftId ? { ...d, status: 'APPROVED', reviewComment: 'Phòng Quản lý đã thẩm định và phê duyệt đề thi chính thức.' } : d))
    );
    if (selectedDraft?.id === draftId) {
      setSelectedDraft((prev) => prev ? { ...prev, status: 'APPROVED', reviewComment: 'Phòng Quản lý đã thẩm định và phê duyệt đề thi chính thức.' } : null);
    }
  };

  const handleReject = () => {
    if (!selectedDraft || !rejectReason.trim()) return;
    setDrafts((prev) =>
      prev.map((d) => (d.id === selectedDraft.id ? { ...d, status: 'NEEDS_REVISION', reviewComment: rejectReason } : d))
    );
    setSelectedDraft((prev) => prev ? { ...prev, status: 'NEEDS_REVISION', reviewComment: rejectReason } : null);
    setShowRejectModal(false);
    setRejectReason('');
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
          Phòng Quản Lý - Thẩm Định & Đối Chiếu Ma Trận Đề Thi
        </h1>
        <p className="text-xs text-slate-500">
          Chuyên viên thẩm định: <strong className="text-slate-800">{user.fullName}</strong> • Phòng Quản lý Đào tạo & Khảo thí DAU
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left Column: Drafts Queue (5 cols) */}
        <div className="lg:col-span-5 space-y-3">
          <div className="flex items-center justify-between pb-2">
            <h2 className="text-sm font-bold text-dau-navy flex items-center gap-1.5">
              <Layers className="w-4 h-4 text-dau-blue" />
              <span>Hàng đợi đề thi chờ duyệt ({drafts.length})</span>
            </h2>
          </div>

          <div className="space-y-3">
            {drafts.map((d) => {
              const isSelected = selectedDraft?.id === d.id;
              return (
                <div
                  key={d.id}
                  onClick={() => setSelectedDraft(d)}
                  className={`p-4 rounded-2xl border cursor-pointer transition-all ${
                    isSelected
                      ? 'border-dau-blue bg-white shadow-md ring-2 ring-dau-blue/10'
                      : 'border-slate-200 bg-white hover:border-slate-300'
                  }`}
                >
                  <div className="flex justify-between items-start gap-2">
                    <span className="text-xs font-bold text-dau-blue bg-blue-50 px-2 py-0.5 rounded border border-blue-200">
                      {d.subjectCode}
                    </span>
                    <span
                      className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                        d.status === 'APPROVED'
                          ? 'bg-emerald-100 text-emerald-800'
                          : d.status === 'UNDER_REVIEW'
                          ? 'bg-indigo-100 text-indigo-800'
                          : 'bg-rose-100 text-rose-800'
                      }`}
                    >
                      {d.status === 'APPROVED' ? 'Đã duyệt' : d.status === 'UNDER_REVIEW' ? 'Chờ thẩm định' : 'Cần sửa'}
                    </span>
                  </div>

                  <h3 className="text-sm font-bold text-slate-900 mt-2 line-clamp-1">
                    {d.title}
                  </h3>

                  <div className="text-xs text-slate-500 mt-1 flex justify-between">
                    <span>GV: {d.lecturerName}</span>
                    <span>{d.totalQuestions} câu • {d.durationMinutes}p</span>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* Right Column: Detailed Review & Matrix Check (7 cols) */}
        <div className="lg:col-span-7">
          {selectedDraft ? (
            <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
              <div className="space-y-2 pb-4 border-b border-slate-100">
                <span className="text-xs font-bold text-slate-400 uppercase tracking-wider">
                  Chi tiết hồ sơ đề thi
                </span>
                <h2 className="text-xl font-extrabold text-dau-navy leading-snug">
                  {selectedDraft.title}
                </h2>
                <div className="flex flex-wrap gap-3 text-xs text-slate-600">
                  <span>Môn: <strong>{selectedDraft.subjectName} ({selectedDraft.subjectCode})</strong></span>
                  <span>•</span>
                  <span>Giảng viên nộp: <strong>{selectedDraft.lecturerName}</strong></span>
                  <span>•</span>
                  <span>Thời lượng: <strong>{selectedDraft.durationMinutes} phút</strong></span>
                </div>
              </div>

              {/* Matrix Compliance Card */}
              <div className="bg-slate-50 rounded-2xl p-5 border border-slate-200 space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="text-sm font-bold text-dau-navy flex items-center gap-1.5">
                    <FileCheck className="w-4 h-4 text-emerald-600" />
                    <span>Kết quả đối chiếu ma trận chuẩn môn học</span>
                  </h3>
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800 border border-emerald-200">
                    Đạt 100% Ma Trận
                  </span>
                </div>

                <div className="grid grid-cols-3 gap-3 text-center">
                  <div className="p-3 bg-white rounded-xl border border-slate-200">
                    <div className="text-[11px] text-slate-500 font-semibold">Nhận biết (Dễ)</div>
                    <div className="text-xl font-black text-slate-800 mt-1">3 / 3 câu</div>
                    <div className="text-[10px] text-emerald-600 font-bold">Chuẩn 30%</div>
                  </div>
                  <div className="p-3 bg-white rounded-xl border border-slate-200">
                    <div className="text-[11px] text-slate-500 font-semibold">Thông hiểu (Vừa)</div>
                    <div className="text-xl font-black text-slate-800 mt-1">3 / 3 câu</div>
                    <div className="text-[10px] text-emerald-600 font-bold">Chuẩn 40%</div>
                  </div>
                  <div className="p-3 bg-white rounded-xl border border-slate-200">
                    <div className="text-[11px] text-slate-500 font-semibold">Vận dụng (Khó)</div>
                    <div className="text-xl font-black text-slate-800 mt-1">2 / 2 câu</div>
                    <div className="text-[10px] text-emerald-600 font-bold">Chuẩn 30%</div>
                  </div>
                </div>

                <div className="text-xs text-slate-600 bg-white p-3 rounded-xl border border-slate-200 flex items-start gap-2">
                  <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                  <span>Cấu trúc đề thi hoàn toàn phù hợp với đề cương chi tiết học phần Lập trình mạng DAU. Toàn bộ câu hỏi đều có phương án trả lời duy nhất hợp lệ.</span>
                </div>
              </div>

              {/* Review History / Note */}
              {selectedDraft.reviewComment && (
                <div className="p-4 rounded-2xl bg-blue-50 border border-blue-200 text-xs text-blue-900 space-y-1">
                  <strong className="block font-bold">Ý kiến thẩm định:</strong>
                  <p>{selectedDraft.reviewComment}</p>
                </div>
              )}

              {/* Action Buttons: Approve / Return */}
              <div className="flex items-center justify-end space-x-3 pt-4 border-t border-slate-100">
                {selectedDraft.status !== 'APPROVED' ? (
                  <>
                    <button
                      type="button"
                      onClick={() => setShowRejectModal(true)}
                      className="px-4 py-2.5 rounded-xl border border-rose-300 text-rose-700 hover:bg-rose-50 text-xs font-bold flex items-center space-x-1.5"
                    >
                      <RotateCcw className="w-4 h-4" />
                      <span>Trả lại yêu cầu sửa</span>
                    </button>

                    <button
                      type="button"
                      onClick={() => handleApprove(selectedDraft.id)}
                      className="px-6 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold flex items-center space-x-1.5 shadow-md shadow-emerald-600/20"
                    >
                      <Check className="w-4 h-4" />
                      <span>Phê duyệt đề chính thức</span>
                    </button>
                  </>
                ) : (
                  <div className="px-4 py-2 rounded-xl bg-emerald-50 text-emerald-700 border border-emerald-200 text-xs font-bold flex items-center gap-1.5">
                    <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                    <span>Đề thi đã được chuyển sang kho đề chính thức của Phòng Khảo thí</span>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="bg-white rounded-3xl p-12 text-center text-slate-400 border border-slate-200">
              Chọn một đề thi từ danh sách bên trái để bắt đầu thẩm định.
            </div>
          )}
        </div>
      </div>

      {/* Modal Reject / Return reason */}
      <AnimatePresence>
        {showRejectModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setShowRejectModal(false)}
              className="absolute inset-0 bg-slate-900/60 backdrop-blur-sm"
            />

            <motion.div
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="relative w-full max-w-md bg-white rounded-3xl p-6 shadow-2xl border border-slate-100 z-10 space-y-4"
            >
              <h3 className="text-base font-bold text-dau-navy">
                Ghi chú lý do trả đề thi cho Giảng viên
              </h3>

              <textarea
                required
                rows={4}
                value={rejectReason}
                onChange={(e) => setRejectReason(e.target.value)}
                placeholder="Nhập lý do cụ thể (ví dụ: Thiếu câu hỏi mức độ vận dụng, câu hỏi số 3 trùng đáp án...)"
                className="w-full p-3 rounded-xl border border-slate-300 text-xs focus:outline-none focus:border-dau-blue"
              />

              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowRejectModal(false)}
                  className="px-4 py-2 rounded-xl border text-xs font-bold text-slate-600 hover:bg-slate-50"
                >
                  Hủy
                </button>
                <button
                  type="button"
                  onClick={handleReject}
                  className="px-4 py-2 rounded-xl bg-rose-600 text-white text-xs font-bold hover:bg-rose-700 shadow"
                >
                  Xác nhận trả đề
                </button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};
