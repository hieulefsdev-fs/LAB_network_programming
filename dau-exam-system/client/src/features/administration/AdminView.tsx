import React, { useState } from 'react';
import { motion } from 'framer-motion';
import { User, UserRole } from '../../types';
import { DEMO_USERS } from '../../app/store';
import { 
  ShieldCheck, 
  Users, 
  Building2, 
  History, 
  Lock, 
  Unlock, 
  CheckCircle, 
  AlertCircle,
  Database,
  RefreshCw
} from 'lucide-react';

interface AdminViewProps {
  user: User;
}

interface AuditLogItem {
  id: string;
  actorName: string;
  action: string;
  resource: string;
  timestamp: string;
  status: 'SUCCESS' | 'WARNING';
}

export const AdminView: React.FC<AdminViewProps> = ({ user }) => {
  const [activeTab, setActiveTab] = useState<'USERS' | 'LOGS' | 'BACKUP'>('USERS');
  const userList = Object.values(DEMO_USERS);

  const logs: AuditLogItem[] = [
    { id: 'log_1', actorName: 'ThS. Đặng Hùng Vũ (GV)', action: 'Nộp đề thi thẩm định', resource: 'Đề thi LTM_2026', timestamp: '19/10/2026 08:30:12', status: 'SUCCESS' },
    { id: 'log_2', actorName: 'Nguyễn Thị Bích Ngọc (PQL)', action: 'Phê duyệt đề thi chính thức', resource: 'Đề thi LTM_2026', timestamp: '19/10/2026 08:42:05', status: 'SUCCESS' },
    { id: 'log_3', actorName: 'Trần Văn Nam (PKT)', action: 'Khởi tạo ca thi & xếp phòng PM04', resource: 'Ca thi IT302', timestamp: '19/10/2026 08:45:22', status: 'SUCCESS' },
    { id: 'log_4', actorName: 'Lê Thanh Hoàng (SV)', action: 'Bắt đầu làm bài thi', resource: 'Lượt thi cand_01', timestamp: '19/10/2026 08:50:00', status: 'SUCCESS' },
    { id: 'log_5', actorName: 'Phạm Anh Tú (SV)', action: 'Ghi nhận cảnh cáo vi phạm', resource: 'Biên bản phòng PM04', timestamp: '19/10/2026 09:05:14', status: 'WARNING' },
    { id: 'log_6', actorName: 'Hệ thống tự động', action: 'Chấm điểm nguyên tử (Atomic Grade)', resource: 'Bài thi cand_01', timestamp: '19/10/2026 09:35:00', status: 'SUCCESS' },
  ];

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-dau-navy tracking-tight">
            Quản Trị Hệ Thống - Phân Quyền & Nhật Ký Kiểm Toán
          </h1>
          <p className="text-xs text-slate-500">
            Quản trị viên: <strong className="text-slate-800">{user.fullName}</strong> • Trung tâm CNTT & Truyền thông DAU
          </p>
        </div>

        {/* Tab switch */}
        <div className="flex bg-slate-200/80 p-1 rounded-2xl">
          <button
            onClick={() => setActiveTab('USERS')}
            className={`px-3 py-1.5 text-xs font-bold rounded-xl transition-all ${
              activeTab === 'USERS' ? 'bg-white text-dau-blue shadow-sm' : 'text-slate-600'
            }`}
          >
            Tài khoản (8 Nhóm)
          </button>
          <button
            onClick={() => setActiveTab('LOGS')}
            className={`px-3 py-1.5 text-xs font-bold rounded-xl transition-all ${
              activeTab === 'LOGS' ? 'bg-white text-dau-blue shadow-sm' : 'text-slate-600'
            }`}
          >
            Nhật ký kiểm toán (Audit Logs)
          </button>
          <button
            onClick={() => setActiveTab('BACKUP')}
            className={`px-3 py-1.5 text-xs font-bold rounded-xl transition-all ${
              activeTab === 'BACKUP' ? 'bg-white text-dau-blue shadow-sm' : 'text-slate-600'
            }`}
          >
            Sao lưu dữ liệu
          </button>
        </div>
      </div>

      {/* Tab 1: Users */}
      {activeTab === 'USERS' && (
        <div className="bg-white rounded-3xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-100 flex justify-between items-center">
            <h3 className="font-bold text-sm text-dau-navy flex items-center gap-2">
              <Users className="w-4 h-4 text-dau-blue" />
              <span>Danh sách tài khoản & Phân quyền RBAC</span>
            </h3>
            <span className="text-xs text-slate-500 font-semibold">{userList.length} Tài khoản mẫu</span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 text-slate-500 uppercase tracking-wider font-semibold border-b border-slate-200">
                <tr>
                  <th className="py-3 px-4">Tài khoản</th>
                  <th className="py-3 px-4">Họ và tên</th>
                  <th className="py-3 px-4">Email</th>
                  <th className="py-3 px-4">Đơn vị / Khoa</th>
                  <th className="py-3 px-4">Mã phân quyền (Role)</th>
                  <th className="py-3 px-4 text-right">Trạng thái</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-slate-700">
                {userList.map((u) => (
                  <tr key={u.id} className="hover:bg-slate-50">
                    <td className="py-3 px-4 font-mono font-bold text-dau-blue">{u.username}</td>
                    <td className="py-3 px-4 font-bold text-slate-900">{u.fullName}</td>
                    <td className="py-3 px-4 text-slate-500">{u.email}</td>
                    <td className="py-3 px-4">{u.facultyName}</td>
                    <td className="py-3 px-4">
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-blue-100 text-dau-blue">
                        {u.role}
                      </span>
                    </td>
                    <td className="py-3 px-4 text-right">
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-100 text-emerald-800">
                        Hoạt động
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Tab 2: Audit Logs */}
      {activeTab === 'LOGS' && (
        <div className="bg-white rounded-3xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-100 flex items-center justify-between">
            <h3 className="font-bold text-sm text-dau-navy flex items-center gap-2">
              <History className="w-4 h-4 text-dau-blue" />
              <span>Nhật ký kiểm toán thời gian thực (Server Audit Logs)</span>
            </h3>
            <span className="text-xs text-slate-400">Không thể sửa đổi hoặc xóa nhật ký</span>
          </div>

          <div className="divide-y divide-slate-100">
            {logs.map((log) => (
              <div key={log.id} className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2 hover:bg-slate-50 text-xs">
                <div className="space-y-1">
                  <div className="flex items-center space-x-2">
                    <strong className="text-slate-900">{log.actorName}</strong>
                    <span className="text-slate-400">•</span>
                    <span className="font-semibold text-dau-blue">{log.action}</span>
                  </div>
                  <div className="text-slate-500 font-mono text-[11px]">{log.resource}</div>
                </div>

                <div className="flex items-center space-x-3 shrink-0">
                  <span className="text-slate-400 font-mono text-[11px]">{log.timestamp}</span>
                  <span
                    className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      log.status === 'SUCCESS' ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'
                    }`}
                  >
                    {log.status}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Tab 3: Backup */}
      {activeTab === 'BACKUP' && (
        <div className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-bold text-dau-navy flex items-center gap-2">
              <Database className="w-5 h-5 text-dau-blue" />
              <span>Sao Lưu Cơ Sở Dữ Liệu Thi Trắc Nghiệm</span>
            </h3>
            <button className="px-4 py-2 rounded-xl bg-dau-blue text-white font-bold text-xs flex items-center space-x-1.5 shadow">
              <RefreshCw className="w-4 h-4" />
              <span>Tạo bản sao lưu ngay</span>
            </button>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-200 text-xs space-y-1">
              <strong className="block text-slate-800 font-bold">Bản sao lưu gần nhất:</strong>
              <div>Thời gian: <strong>19/10/2026 01:00 (Hàng ngày)</strong></div>
              <div>Dung lượng: <strong>248 MB (PostgreSQL Dump .sql.gz)</strong></div>
              <div>Trạng thái: <strong className="text-emerald-600">Toàn vẹn (SHA-256 verified)</strong></div>
            </div>

            <div className="p-4 bg-slate-50 rounded-2xl border border-slate-200 text-xs space-y-1">
              <strong className="block text-slate-800 font-bold">Chính sách sao lưu:</strong>
              <div>Tần suất: <strong>Tự động mỗi 06 tiếng trong tuần thi</strong></div>
              <div>Vị trí lưu trữ: <strong>Lưu trữ cách ly an toàn nội bộ DAU</strong></div>
              <div>Quy trình phục hồi: <strong>Được kiểm thử định kỳ</strong></div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
