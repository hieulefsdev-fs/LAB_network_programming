import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { User, ExamSession } from '../../types';
import { MOCK_EXAM_SESSIONS } from '../../app/store';
import { 
  Calendar, 
  Clock, 
  MapPin, 
  Users, 
  Plus, 
  Send, 
  CheckCircle, 
  AlertTriangle,
  Building2,
  FileCheck
} from 'lucide-react';

interface ExamOfficeViewProps {
  user: User;
}

export const ExamOfficeView: React.FC<ExamOfficeViewProps> = ({ user }) => {
  const [sessions, setSessions] = useState<ExamSession[]>(MOCK_EXAM_SESSIONS);
  const [showAddModal, setShowAddModal] = useState(false);
  const [proctorRequested, setProctorRequested] = useState<Record<string, boolean>>({});

  const handleRequestProctor = (sessionId: string) => {
    setProctorRequested((prev) => ({ ...prev, [sessionId]: true }));
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Phòng Khảo Thí - Tổ Chức Ca Thi & Bố Trí Phòng Thi
          </h1>
          <p className="text-xs text-slate-500">
            Chuyên viên: <strong className="text-slate-800">{user.fullName}</strong> • Phòng Khảo thí & ĐBCL DAU
          </p>
        </div>

        <button
          onClick={() => setShowAddModal(true)}
          className="px-4 py-2.5 rounded-xl bg-dau-blue text-white font-bold text-xs shadow-md shadow-dau-blue/20 flex items-center space-x-1.5 self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>Lập ca thi mới</span>
        </button>
      </div>

      {/* Sessions Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {sessions.map((sess) => {
          const isRequested = proctorRequested[sess.id];
          return (
            <div key={sess.id} className="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
              <div className="flex justify-between items-start gap-2">
                <span className="text-xs font-bold text-dau-blue bg-blue-50 px-2.5 py-1 rounded-full border border-blue-200">
                  {sess.subjectCode}
                </span>
                <span className="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-emerald-100 text-emerald-800">
                  {sess.status === 'IN_PROGRESS' ? 'Đang mở thi' : 'Đã xếp lịch'}
                </span>
              </div>

              <h3 className="text-base font-bold text-dau-navy">
                {sess.title}
              </h3>

              <div className="grid grid-cols-2 gap-3 text-xs text-slate-600 bg-slate-50 p-4 rounded-2xl border border-slate-200/80">
                <div className="flex items-center space-x-2">
                  <Calendar className="w-4 h-4 text-slate-400" />
                  <span>Ngày: <strong>{sess.examDate}</strong></span>
                </div>
                <div className="flex items-center space-x-2">
                  <Clock className="w-4 h-4 text-slate-400" />
                  <span>Giờ: <strong>{sess.startTime} - {sess.endTime}</strong></span>
                </div>
                <div className="flex items-center space-x-2">
                  <MapPin className="w-4 h-4 text-slate-400" />
                  <span>Phòng: <strong>{sess.roomName}</strong></span>
                </div>
                <div className="flex items-center space-x-2">
                  <Users className="w-4 h-4 text-slate-400" />
                  <span>Sức chứa: <strong>45 máy</strong></span>
                </div>
              </div>

              {/* Status and Action */}
              <div className="pt-2 flex items-center justify-between">
                <div className="text-xs text-slate-500">
                  Giám sát: <strong className="text-slate-800">{sess.supervisorName || 'Chưa phân công'}</strong>
                </div>

                {!isRequested ? (
                  <button
                    onClick={() => handleRequestProctor(sess.id)}
                    className="px-3.5 py-2 rounded-xl bg-slate-900 text-white font-bold text-xs hover:bg-slate-800 transition-colors flex items-center space-x-1"
                  >
                    <Send className="w-3.5 h-3.5" />
                    <span>Yêu cầu Khoa phân công</span>
                  </button>
                ) : (
                  <span className="px-3 py-1 rounded-xl bg-purple-50 text-purple-700 text-xs font-semibold border border-purple-200 flex items-center gap-1">
                    <CheckCircle className="w-3.5 h-3.5" />
                    <span>Đã gửi yêu cầu tới Khoa</span>
                  </span>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};
