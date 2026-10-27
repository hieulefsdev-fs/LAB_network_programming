import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User, CandidateInRoom } from '../../types';
import { MOCK_CANDIDATES } from '../../app/store';
import { 
  UserCheck, 
  UserX, 
  AlertTriangle, 
  CheckCircle2, 
  Clock, 
  FileText, 
  Search, 
  ShieldAlert,
  Send
} from 'lucide-react';

interface ProctorViewProps {
  user: User;
}

export const ProctorView: React.FC<ProctorViewProps> = ({ user }) => {
  const [candidates, setCandidates] = useState<CandidateInRoom[]>(MOCK_CANDIDATES);
  const [searchMSSV, setSearchMSSV] = useState('');
  const [selectedCandidate, setSelectedCandidate] = useState<CandidateInRoom | null>(null);
  const [violationDesc, setViolationDesc] = useState('');
  const [showViolationModal, setShowViolationModal] = useState(false);
  const [showIncidentModal, setShowIncidentModal] = useState(false);
  const [incidentText, setIncidentText] = useState('');
  const [incidentSubmitted, setIncidentSubmitted] = useState(false);

  const handleAttendance = (id: string, status: 'PRESENT' | 'ABSENT') => {
    setCandidates((prev) =>
      prev.map((c) => (c.id === id ? { ...c, attendanceStatus: status } : c))
    );
  };

  const handleRecordViolation = () => {
    if (!selectedCandidate || !violationDesc.trim()) return;
    setCandidates((prev) =>
      prev.map((c) =>
        c.id === selectedCandidate.id
          ? { ...c, violationCount: c.violationCount + 1, examStatus: 'VIOLATED' }
          : c
      )
    );
    setShowViolationModal(false);
    setViolationDesc('');
    setSelectedCandidate(null);
  };

  const filtered = candidates.filter((c) =>
    c.fullName.toLowerCase().includes(searchMSSV.toLowerCase()) ||
    c.studentCode.toLowerCase().includes(searchMSSV.toLowerCase())
  );

  const presentCount = candidates.filter((c) => c.attendanceStatus === 'PRESENT').length;
  const absentCount = candidates.filter((c) => c.attendanceStatus === 'ABSENT').length;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Giám Sát Phòng Thi - Phòng PM04 (Tòa nhà A2)
          </h1>
          <p className="text-xs text-slate-500">
            Cán bộ coi thi: <strong className="text-slate-800">{user.fullName}</strong> • Ca thi môn Lập trình mạng
          </p>
        </div>

        <button
          onClick={() => setShowIncidentModal(true)}
          className="px-4 py-2.5 rounded-xl bg-amber-500 hover:bg-amber-600 text-white font-bold text-xs shadow flex items-center space-x-1.5 self-start sm:self-auto"
        >
          <FileText className="w-4 h-4" />
          <span>Lập biên bản sự cố phòng thi</span>
        </button>
      </div>

      {/* Summary stats */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="p-4 bg-white rounded-2xl border border-slate-200">
          <span className="text-xs text-slate-500 font-semibold block">Tổng thí sinh</span>
          <span className="text-2xl font-black text-slate-900">{candidates.length}</span>
        </div>
        <div className="p-4 bg-emerald-50 rounded-2xl border border-emerald-200">
          <span className="text-xs text-emerald-700 font-semibold block">Có mặt điểm danh</span>
          <span className="text-2xl font-black text-emerald-700">{presentCount}</span>
        </div>
        <div className="p-4 bg-rose-50 rounded-2xl border border-rose-200">
          <span className="text-xs text-rose-700 font-semibold block">Vắng mặt</span>
          <span className="text-2xl font-black text-rose-700">{absentCount}</span>
        </div>
        <div className="p-4 bg-blue-50 rounded-2xl border border-blue-200">
          <span className="text-xs text-blue-700 font-semibold block">Đang làm bài</span>
          <span className="text-2xl font-black text-dau-blue">
            {candidates.filter((c) => c.examStatus === 'TESTING').length}
          </span>
        </div>
      </div>

      {/* Candidate List Table */}
      <div className="bg-white rounded-3xl border border-slate-200 overflow-hidden shadow-sm">
        <div className="p-4 border-b border-slate-100 flex items-center justify-between">
          <div className="relative w-72">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Tìm theo MSSV, Họ tên thí sinh..."
              value={searchMSSV}
              onChange={(e) => setSearchMSSV(e.target.value)}
              className="w-full pl-9 pr-4 py-2 rounded-xl text-xs border border-slate-200 focus:outline-none focus:border-dau-blue"
            />
          </div>
          <span className="text-xs text-slate-400">Đối chiếu thẻ SV trước khi xác nhận</span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-500 uppercase tracking-wider font-semibold border-b border-slate-200">
              <tr>
                <th className="py-3.5 px-4">MSSV</th>
                <th className="py-3.5 px-4">Họ và tên thí sinh</th>
                <th className="py-3.5 px-4">Lớp</th>
                <th className="py-3.5 px-4">Điểm danh</th>
                <th className="py-3.5 px-4">Trạng thái thi</th>
                <th className="py-3.5 px-4 text-right">Thao tác giám sát</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-slate-700">
              {filtered.map((c) => (
                <tr key={c.id} className="hover:bg-slate-50/80 transition-colors">
                  <td className="py-3.5 px-4 font-mono font-bold text-dau-blue">{c.studentCode}</td>
                  <td className="py-3.5 px-4 font-semibold text-slate-900">{c.fullName}</td>
                  <td className="py-3.5 px-4 font-medium">{c.className}</td>
                  <td className="py-3.5 px-4">
                    <div className="flex items-center space-x-1.5">
                      <button
                        onClick={() => handleAttendance(c.id, 'PRESENT')}
                        className={`px-2.5 py-1 rounded-lg font-bold text-[11px] border transition-colors ${
                          c.attendanceStatus === 'PRESENT'
                            ? 'bg-emerald-600 text-white border-emerald-600'
                            : 'border-slate-200 text-slate-500 hover:bg-emerald-50'
                        }`}
                      >
                        Có mặt
                      </button>
                      <button
                        onClick={() => handleAttendance(c.id, 'ABSENT')}
                        className={`px-2.5 py-1 rounded-lg font-bold text-[11px] border transition-colors ${
                          c.attendanceStatus === 'ABSENT'
                            ? 'bg-rose-600 text-white border-rose-600'
                            : 'border-slate-200 text-slate-500 hover:bg-rose-50'
                        }`}
                      >
                        Vắng
                      </button>
                    </div>
                  </td>
                  <td className="py-3.5 px-4">
                    <span
                      className={`px-2.5 py-0.5 rounded-full font-bold text-[10px] ${
                        c.examStatus === 'TESTING'
                          ? 'bg-blue-100 text-dau-blue'
                          : c.examStatus === 'SUBMITTED'
                          ? 'bg-emerald-100 text-emerald-800'
                          : c.examStatus === 'VIOLATED'
                          ? 'bg-rose-100 text-rose-800'
                          : 'bg-slate-100 text-slate-500'
                      }`}
                    >
                      {c.examStatus === 'TESTING'
                        ? 'Đang làm bài'
                        : c.examStatus === 'SUBMITTED'
                        ? 'Đã nộp bài'
                        : c.examStatus === 'VIOLATED'
                        ? 'Đã lập biên bản'
                        : 'Chưa bắt đầu'}
                    </span>
                  </td>
                  <td className="py-3.5 px-4 text-right">
                    <button
                      onClick={() => {
                        setSelectedCandidate(c);
                        setShowViolationModal(true);
                      }}
                      className="px-2.5 py-1 rounded-lg border border-amber-300 text-amber-700 hover:bg-amber-50 font-bold text-[11px]"
                    >
                      Ghi nhận vi phạm
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Violation Modal */}
      <AnimatePresence>
        {showViolationModal && selectedCandidate && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setShowViolationModal(false)}
              className="absolute inset-0 bg-slate-900/60 backdrop-blur-sm"
            />
            <motion.div
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="relative w-full max-w-md bg-white rounded-3xl p-6 shadow-2xl border border-slate-100 z-10 space-y-4"
            >
              <h3 className="text-base font-bold text-dau-navy flex items-center gap-2">
                <ShieldAlert className="w-5 h-5 text-rose-600" />
                <span>Ghi nhận vi phạm quy chế thi</span>
              </h3>
              <div className="p-3 bg-slate-50 rounded-xl text-xs text-slate-600">
                Thí sinh: <strong>{selectedCandidate.fullName}</strong> ({selectedCandidate.studentCode})
              </div>
              <textarea
                required
                rows={3}
                value={violationDesc}
                onChange={(e) => setViolationDesc(e.target.value)}
                placeholder="Mô tả hành vi vi phạm (ví dụ: Mở tab khác tra cứu tài liệu, nhìn bài thí sinh bên cạnh...)"
                className="w-full p-3 rounded-xl border border-slate-300 text-xs focus:outline-none focus:border-dau-blue"
              />
              <div className="flex justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowViolationModal(false)}
                  className="px-4 py-2 rounded-xl border text-xs font-bold text-slate-600"
                >
                  Hủy
                </button>
                <button
                  type="button"
                  onClick={handleRecordViolation}
                  className="px-4 py-2 rounded-xl bg-rose-600 text-white text-xs font-bold hover:bg-rose-700 shadow"
                >
                  Xác nhận lập biên bản
                </button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>

      {/* Incident Modal */}
      <AnimatePresence>
        {showIncidentModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setShowIncidentModal(false)}
              className="absolute inset-0 bg-slate-900/60 backdrop-blur-sm"
            />
            <motion.div
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="relative w-full max-w-lg bg-white rounded-3xl p-6 sm:p-8 shadow-2xl border border-slate-100 z-10 space-y-4"
            >
              <h3 className="text-lg font-bold text-dau-navy flex items-center gap-2">
                <AlertTriangle className="w-5 h-5 text-amber-500" />
                <span>Lập biên bản sự cố phòng thi (Phòng PM04)</span>
              </h3>

              {incidentSubmitted ? (
                <div className="p-6 text-center space-y-3">
                  <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto" />
                  <h4 className="text-base font-bold text-slate-800">Đã gửi biên bản sự cố tới Phòng Khảo thí!</h4>
                  <p className="text-xs text-slate-500">Phòng Khảo thí sẽ điều phối hỗ trợ kỹ thuật kịp thời.</p>
                  <button
                    onClick={() => {
                      setShowIncidentModal(false);
                      setIncidentSubmitted(false);
                    }}
                    className="mt-2 px-5 py-2 rounded-xl bg-dau-navy text-white text-xs font-bold"
                  >
                    Đóng
                  </button>
                </div>
              ) : (
                <>
                  <p className="text-xs text-slate-500">
                    Sử dụng để báo cáo các sự cố như mất điện, lỗi mạng cục bộ hoặc máy trạm hỏng hóc để Phòng Khảo thí ghi nhận và có phương án bù giờ.
                  </p>
                  <textarea
                    rows={4}
                    value={incidentText}
                    onChange={(e) => setIncidentText(e.target.value)}
                    placeholder="Mô tả sự cố chi tiết (thời điểm xảy ra, số lượng máy trạm bị ảnh hưởng...)"
                    className="w-full p-3 rounded-xl border border-slate-300 text-xs focus:outline-none focus:border-dau-blue"
                  />
                  <div className="flex justify-end space-x-2 pt-2">
                    <button
                      type="button"
                      onClick={() => setShowIncidentModal(false)}
                      className="px-4 py-2 rounded-xl border text-xs font-bold text-slate-600"
                    >
                      Hủy
                    </button>
                    <button
                      type="button"
                      onClick={() => setIncidentSubmitted(true)}
                      className="px-5 py-2 rounded-xl bg-amber-500 hover:bg-amber-600 text-white text-xs font-bold shadow"
                    >
                      Gửi báo cáo sự cố
                    </button>
                  </div>
                </>
              )}
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};
