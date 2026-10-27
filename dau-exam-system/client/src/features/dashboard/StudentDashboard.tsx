import React from 'react';
import { motion } from 'framer-motion';
import { User, ExamSession } from '../../types';
import { MOCK_EXAM_SESSIONS, MOCK_RESULTS } from '../../app/store';
import { 
  Calendar, 
  Clock, 
  MapPin, 
  PlayCircle, 
  AlertCircle, 
  Award
} from 'lucide-react';

interface StudentDashboardProps {
  user: User;
  onStartExam: (session: ExamSession) => void;
}

export const StudentDashboard: React.FC<StudentDashboardProps> = ({ user, onStartExam }) => {
  const sessions = MOCK_EXAM_SESSIONS;
  const results = MOCK_RESULTS;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-8">
      {/* Welcome Banner */}
      <div className="bg-gradient-to-r from-dau-navy via-slate-900 to-dau-blue rounded-3xl p-6 sm:p-8 text-white shadow-xl relative overflow-hidden border border-white/10">
        <div className="absolute right-0 top-0 w-96 h-96 bg-dau-orange/15 rounded-full blur-3xl pointer-events-none -mr-20 -mt-20" />
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-white/10 text-dau-orange text-xs font-semibold backdrop-blur-md">
              <span className="w-2 h-2 rounded-full bg-dau-orange animate-ping" />
              <span>HỌC KỲ 1 - NĂM HỌC 2026 - 2027</span>
            </div>
            <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
              Xin chào, {user.fullName}!
            </h1>
            <p className="text-slate-300 text-xs sm:text-sm max-w-xl">
              Mã sinh viên: <strong className="text-white">{user.studentCode}</strong> • Lớp: <strong className="text-white">{user.className}</strong> • Khoa: <strong className="text-white">{user.facultyName}</strong>
            </p>
          </div>

          <div className="flex items-center space-x-3 bg-white/10 backdrop-blur-md p-4 rounded-2xl border border-white/15">
            <div className="p-3 bg-dau-orange rounded-xl text-white shadow-glow-orange">
              <Calendar className="w-6 h-6" />
            </div>
            <div>
              <div className="text-xs text-slate-300 font-medium">Ca thi sắp tới</div>
              <div className="text-sm font-bold text-white">Lập trình mạng (IT302)</div>
              <div className="text-xs text-emerald-400 font-semibold flex items-center gap-1">
                <span className="w-2 h-2 rounded-full bg-emerald-400" />
                Đang diễn ra phòng PM04
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Main Grid: Scheduled Exams & History */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        
        {/* Left (8 cols): Scheduled Exams */}
        <div className="lg:col-span-8 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-dau-navy dark:text-white flex items-center gap-2">
              <Calendar className="w-5 h-5 text-dau-blue dark:text-blue-400" />
              <span>Lịch thi & Ca thi chính thức</span>
            </h2>
            <span className="text-xs text-slate-500 dark:text-slate-400 font-medium">Cập nhật bởi Phòng Khảo thí DAU</span>
          </div>

          <div className="space-y-4">
            {sessions.map((sess) => {
              const isLive = sess.status === 'IN_PROGRESS';
              return (
                <motion.div
                  key={sess.id}
                  whileHover={{ y: -2 }}
                  className={`bg-white dark:bg-slate-900 rounded-2xl p-5 sm:p-6 border transition-all shadow-sm ${
                    isLive ? 'border-dau-blue dark:border-blue-500 ring-2 ring-dau-blue/10 dark:ring-blue-500/10' : 'border-slate-200 dark:border-slate-800'
                  }`}
                >
                  <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                    <div className="space-y-2">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="px-2.5 py-0.5 rounded-full bg-blue-100 dark:bg-blue-950 text-dau-blue dark:text-blue-400 text-xs font-bold">
                          {sess.subjectCode}
                        </span>
                        {isLive ? (
                          <span className="px-2.5 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/80 text-emerald-700 dark:text-emerald-300 text-xs font-bold flex items-center gap-1">
                            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" />
                            ĐANG MỞ THI
                          </span>
                        ) : (
                          <span className="px-2.5 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400 text-xs font-medium">
                            SẮP DIỄN RA
                          </span>
                        )}
                        <span className="px-2 py-0.5 rounded text-[11px] font-semibold bg-emerald-50 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-800">
                          Đủ điều kiện dự thi
                        </span>
                      </div>

                      <h3 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white leading-snug">
                        {sess.title}
                      </h3>

                      <div className="grid grid-cols-2 sm:grid-cols-3 gap-2 text-xs text-slate-500 dark:text-slate-400 pt-1">
                        <div className="flex items-center space-x-1.5">
                          <Calendar className="w-4 h-4 text-slate-400" />
                          <span>{sess.examDate}</span>
                        </div>
                        <div className="flex items-center space-x-1.5">
                          <Clock className="w-4 h-4 text-slate-400" />
                          <span>{sess.startTime} - {sess.endTime} ({sess.durationMinutes}p)</span>
                        </div>
                        <div className="flex items-center space-x-1.5">
                          <MapPin className="w-4 h-4 text-slate-400" />
                          <span>{sess.roomName}</span>
                        </div>
                      </div>
                    </div>

                    {/* Action button */}
                    <div className="sm:self-center shrink-0">
                      {isLive ? (
                        <motion.button
                          whileHover={{ scale: 1.03 }}
                          whileTap={{ scale: 0.97 }}
                          onClick={() => onStartExam(sess)}
                          className="w-full sm:w-auto px-5 py-2.5 rounded-xl bg-gradient-to-r from-dau-orange to-amber-500 text-white font-bold text-xs sm:text-sm shadow-lg shadow-dau-orange/25 flex items-center justify-center space-x-2"
                        >
                          <PlayCircle className="w-4 h-4" />
                          <span>Vào làm bài ngay</span>
                        </motion.button>
                      ) : (
                        <button
                          disabled
                          className="w-full sm:w-auto px-4 py-2 rounded-xl bg-slate-100 dark:bg-slate-800 text-slate-400 dark:text-slate-500 font-semibold text-xs border border-slate-200 dark:border-slate-700 cursor-not-allowed"
                        >
                          Chưa đến giờ thi
                        </button>
                      )}
                    </div>
                  </div>
                </motion.div>
              );
            })}
          </div>
        </div>

        {/* Right (4 cols): Exam Results & Regulation summary */}
        <div className="lg:col-span-4 space-y-6">
          {/* Published Results Card */}
          <div className="bg-white dark:bg-slate-900 rounded-3xl p-6 border border-slate-200 dark:border-slate-800 shadow-sm space-y-4 transition-colors duration-300">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100 dark:border-slate-800">
              <h3 className="font-bold text-sm text-dau-navy dark:text-white flex items-center gap-2">
                <Award className="w-4 h-4 text-dau-orange" />
                <span>Điểm thi đã công bố</span>
              </h3>
              <span className="text-[11px] font-semibold text-slate-400">Phòng Đào tạo</span>
            </div>

            <div className="space-y-3">
              {results.map((res) => (
                <div key={res.id} className="p-3.5 rounded-2xl bg-slate-50 dark:bg-slate-800/80 border border-slate-200/80 dark:border-slate-700 space-y-1">
                  <div className="flex justify-between items-start">
                    <span className="text-xs font-bold text-slate-800 dark:text-slate-200 line-clamp-1">{res.subjectName}</span>
                    <span className="text-sm font-black text-emerald-600 dark:text-emerald-400 bg-emerald-50 dark:bg-emerald-950/50 px-2 py-0.5 rounded border border-emerald-200 dark:border-emerald-800">
                      {res.score.toFixed(1)}
                    </span>
                  </div>
                  <div className="flex justify-between text-[11px] text-slate-400">
                    <span>Nộp: {res.submittedAt}</span>
                    <span className="text-emerald-700 dark:text-emerald-400 font-medium">Đã đạt</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Exam Regulations Notice */}
          <div className="bg-amber-50/80 dark:bg-amber-950/40 rounded-3xl p-6 border border-amber-200 dark:border-amber-900/60 text-xs text-amber-900 dark:text-amber-200 space-y-2.5">
            <div className="font-bold flex items-center gap-1.5 text-amber-950 dark:text-amber-100">
              <AlertCircle className="w-4 h-4 text-dau-orange" />
              <span>Quy chế thi trực tuyến DAU</span>
            </div>
            <ul className="space-y-1.5 text-[11px] text-amber-800 dark:text-amber-300 list-disc list-inside">
              <li>Thí sinh xuất trình Thẻ sinh viên khi cán bộ coi thi điểm danh.</li>
              <li>Bài thi tự động khóa và nộp khi đồng hồ đếm ngược hết giờ.</li>
              <li>Mọi thao tác thoát trình duyệt đều được ghi nhận vào nhật ký giám sát.</li>
              <li>Sinh viên có quyền gửi đơn phúc khảo trong vòng 7 ngày sau công bố điểm.</li>
            </ul>
          </div>
        </div>

      </div>
    </div>
  );
};
