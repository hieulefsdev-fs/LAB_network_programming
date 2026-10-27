import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { User } from '../../types';
import { 
  Building2, 
  Users, 
  Calendar, 
  Clock, 
  CheckCircle, 
  UserPlus, 
  AlertCircle 
} from 'lucide-react';

interface FacultyViewProps {
  user: User;
}

interface LecturerStaff {
  id: string;
  name: string;
  code: string;
  email: string;
  assignedSessions: string[];
}

export const FacultyView: React.FC<FacultyViewProps> = ({ user }) => {
  const [lecturers, setLecturers] = useState<LecturerStaff[]>([
    { id: 'l1', name: 'ThS. Đặng Hùng Vũ', code: 'GV201809', email: 'vudh@dau.edu.vn', assignedSessions: [] },
    { id: 'l2', name: 'TS. Võ Tấn Duy', code: 'KCNTT01', email: 'duy.vt@dau.edu.vn', assignedSessions: ['Ca 1 (Lập trình mạng)'] },
    { id: 'l3', name: 'ThS. Nguyễn Tấn Đạt', code: 'CBCT2026', email: 'dat.nt@dau.edu.vn', assignedSessions: ['P.PM04 - Lập trình mạng'] },
    { id: 'l4', name: 'ThS. Bùi Át Du', code: 'GV202011', email: 'duba@dau.edu.vn', assignedSessions: [] },
  ]);

  const [assignedSuccess, setAssignedSuccess] = useState(false);

  const handleAssign = (lecturerId: string) => {
    setLecturers((prev) =>
      prev.map((l) =>
        l.id === lecturerId
          ? { ...l, assignedSessions: [...l.assignedSessions, 'P.H301 - Kiến trúc máy tính'] }
          : l
      )
    );
    setAssignedSuccess(true);
    setTimeout(() => setAssignedSuccess(false), 3000);
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Khoa Công Nghệ Thông Tin - Phân Công Cán Bộ Coi Thi
          </h1>
          <p className="text-xs text-slate-500">
            Lãnh đạo Khoa: <strong className="text-slate-800">{user.fullName}</strong> • Quản lý nhân sự & điều phối lịch thi
          </p>
        </div>
      </div>

      {assignedSuccess && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl text-emerald-800 text-xs font-semibold flex items-center gap-2"
        >
          <CheckCircle className="w-5 h-5 text-emerald-600" />
          <span>Đã hoàn tất phân công giảng viên vào ca thi! Lịch coi thi đã tự động đồng bộ sang Phòng Khảo thí.</span>
        </motion.div>
      )}

      {/* Pending Request Card from Exam Office */}
      <div className="bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 rounded-3xl p-6 space-y-3">
        <div className="flex items-center space-x-2 text-xs font-bold text-dau-blue">
          <Calendar className="w-4 h-4" />
          <span>YÊU CẦU PHÂN CÔNG TỪ PHÒNG KHẢO THÍ</span>
        </div>
        <h2 className="text-base font-bold text-slate-900">
          Ca thi môn Kiến trúc máy tính (IT205) - Ngày 24/10/2026 (13:30 - 14:30)
        </h2>
        <div className="text-xs text-slate-600 flex flex-wrap gap-4">
          <span>Phòng thi: <strong>P.H301 - Tòa nhà H</strong></span>
          <span>Số lượng giám thị cần: <strong>01 Giảng viên</strong></span>
          <span className="text-emerald-700 font-bold">Hệ thống tự động kiểm tra chống trùng lịch</span>
        </div>
      </div>

      {/* Lecturers Roster */}
      <div className="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="p-4 border-b border-slate-100 flex justify-between items-center">
          <h3 className="font-bold text-sm text-dau-navy flex items-center gap-2">
            <Users className="w-4 h-4 text-dau-blue" />
            <span>Danh sách Giảng viên Khoa CNTT</span>
          </h3>
          <span className="text-xs text-slate-500">{lecturers.length} Giảng viên</span>
        </div>

        <div className="divide-y divide-slate-100">
          {lecturers.map((lec) => {
            const isBusy = lec.assignedSessions.length >= 2;
            return (
              <div key={lec.id} className="p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4 hover:bg-slate-50">
                <div className="space-y-1">
                  <div className="flex items-center space-x-2">
                    <span className="font-bold text-sm text-slate-900">{lec.name}</span>
                    <span className="text-[11px] font-mono bg-slate-100 px-2 py-0.5 rounded text-slate-600">{lec.code}</span>
                  </div>
                  <div className="text-xs text-slate-500">{lec.email}</div>
                  <div className="flex flex-wrap gap-1.5 pt-1">
                    {lec.assignedSessions.length > 0 ? (
                      lec.assignedSessions.map((sess, idx) => (
                        <span key={idx} className="text-[10px] font-semibold bg-blue-50 text-dau-blue px-2 py-0.5 rounded border border-blue-200">
                          {sess}
                        </span>
                      ))
                    ) : (
                      <span className="text-[10px] text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded font-semibold">
                        Lịch rảnh (Sẵn sàng nhận ca)
                      </span>
                    )}
                  </div>
                </div>

                <button
                  onClick={() => handleAssign(lec.id)}
                  className="px-4 py-2 rounded-xl bg-dau-blue hover:bg-blue-700 text-white text-xs font-bold shadow self-start sm:self-auto flex items-center space-x-1"
                >
                  <UserPlus className="w-4 h-4" />
                  <span>Phân công vào ca này</span>
                </button>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};
