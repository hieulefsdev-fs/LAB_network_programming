import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { User, ExamResult } from '../../types';
import { MOCK_RESULTS } from '../../app/store';
import { 
  ShieldCheck, 
  BarChart3, 
  Send, 
  CheckCircle, 
  AlertCircle, 
  Award, 
  FileCheck,
  TrendingUp,
  Download
} from 'lucide-react';

interface TrainingOfficeViewProps {
  user: User;
}

export const TrainingOfficeView: React.FC<TrainingOfficeViewProps> = ({ user }) => {
  const [results, setResults] = useState<ExamResult[]>(MOCK_RESULTS);
  const [isPublished, setIsPublished] = useState(true);
  const [publishMessage, setPublishMessage] = useState(false);

  const handleTogglePublish = () => {
    setIsPublished(!isPublished);
    setPublishMessage(true);
    setTimeout(() => setPublishMessage(false), 3000);
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Phòng Đào Tạo - Chấm Thi, Thống Kê & Công Bố Điểm
          </h1>
          <p className="text-xs text-slate-500">
            Chuyên viên quản lý điểm: <strong className="text-slate-800">{user.fullName}</strong> • Phòng Đào tạo DAU
          </p>
        </div>

        <button
          onClick={handleTogglePublish}
          className={`px-5 py-2.5 rounded-xl font-bold text-xs shadow flex items-center space-x-2 transition-colors self-start sm:self-auto ${
            isPublished
              ? 'bg-emerald-600 hover:bg-emerald-700 text-white shadow-emerald-600/20'
              : 'bg-dau-orange hover:bg-orange-600 text-white shadow-dau-orange/20'
          }`}
        >
          <Send className="w-4 h-4" />
          <span>{isPublished ? 'Điểm đã công bố (Nhấn để ẩn)' : 'Xác nhận công bố điểm cho Sinh viên'}</span>
        </button>
      </div>

      {publishMessage && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl text-emerald-800 text-xs font-semibold flex items-center gap-2"
        >
          <CheckCircle className="w-5 h-5 text-emerald-600" />
          <span>Cập nhật trạng thái công bố điểm thành công! Sinh viên đã có thể tra cứu điểm thi trên cổng cá nhân.</span>
        </motion.div>
      )}

      {/* Analytics Overview Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
        <div className="p-5 bg-white rounded-2xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-xs text-slate-500 font-semibold">Tổng số bài thi đã chấm</span>
          <div className="text-2xl font-black text-slate-900">42 / 42</div>
          <span className="text-[11px] text-emerald-600 font-bold">Hoàn tất 100% tự động</span>
        </div>

        <div className="p-5 bg-white rounded-2xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-xs text-slate-500 font-semibold">Điểm trung bình (ĐTB)</span>
          <div className="text-2xl font-black text-dau-blue">7.85</div>
          <span className="text-[11px] text-slate-400">Thang điểm 10</span>
        </div>

        <div className="p-5 bg-white rounded-2xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-xs text-slate-500 font-semibold">Tỷ lệ đạt (&gt;= 5.0)</span>
          <div className="text-2xl font-black text-emerald-600">95.2%</div>
          <span className="text-[11px] text-emerald-700 font-bold">40 SV đạt chuẩn</span>
        </div>

        <div className="p-5 bg-white rounded-2xl border border-slate-200 shadow-sm space-y-1">
          <span className="text-xs text-slate-500 font-semibold">Yêu cầu phúc khảo</span>
          <div className="text-2xl font-black text-amber-600">0 đơn</div>
          <span className="text-[11px] text-slate-400">Kênh phúc khảo đang mở</span>
        </div>
      </div>

      {/* Grade Roster Table */}
      <div className="bg-white rounded-3xl border border-slate-200 overflow-hidden shadow-sm space-y-2">
        <div className="p-4 border-b border-slate-100 flex items-center justify-between">
          <h3 className="font-bold text-sm text-dau-navy flex items-center gap-2">
            <BarChart3 className="w-4 h-4 text-dau-blue" />
            <span>Bảng điểm chi tiết - Học phần Lập trình mạng (IT302)</span>
          </h3>
          <button className="px-3 py-1.5 rounded-xl border text-xs font-bold text-slate-700 hover:bg-slate-50 flex items-center space-x-1.5">
            <Download className="w-3.5 h-3.5" />
            <span>Xuất bảng điểm Excel</span>
          </button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 text-slate-500 uppercase tracking-wider font-semibold border-b border-slate-200">
              <tr>
                <th className="py-3 px-4">MSSV</th>
                <th className="py-3 px-4">Họ và tên thí sinh</th>
                <th className="py-3 px-4">Môn thi</th>
                <th className="py-3 px-4">Thời điểm nộp</th>
                <th className="py-3 px-4">Điểm số</th>
                <th className="py-3 px-4">Trạng thái</th>
                <th className="py-3 px-4">Công bố</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-slate-700">
              {results.map((r) => (
                <tr key={r.id} className="hover:bg-slate-50/80">
                  <td className="py-3 px-4 font-mono font-bold text-dau-blue">{r.studentCode}</td>
                  <td className="py-3 px-4 font-bold text-slate-900">{r.fullName}</td>
                  <td className="py-3 px-4">{r.subjectName}</td>
                  <td className="py-3 px-4 text-slate-500">{r.submittedAt}</td>
                  <td className="py-3 px-4 font-black text-sm text-emerald-600">{r.score.toFixed(2)}</td>
                  <td className="py-3 px-4">
                    <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-100 text-emerald-800">
                      Đạt học phần
                    </span>
                  </td>
                  <td className="py-3 px-4">
                    <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${isPublished ? 'bg-blue-100 text-dau-blue' : 'bg-slate-100 text-slate-600'}`}>
                      {isPublished ? 'Đã công bố' : 'Chưa công bố'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
