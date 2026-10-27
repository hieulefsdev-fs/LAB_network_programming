import React, { useState, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User } from '../../types';
import { 
  Camera, 
  X, 
  Check, 
  Calendar, 
  IdCard, 
  Mail, 
  Building2, 
  GraduationCap, 
  Lock,
  Upload,
  User as UserIcon,
  ShieldAlert
} from 'lucide-react';

interface ProfileModalProps {
  isOpen: boolean;
  onClose: () => void;
  user: User;
  onUpdateUser: (updatedUser: User) => void;
}

const PRESET_AVATARS = [
  'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200',
  'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&q=80&w=200',
  'https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&q=80&w=200',
  'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200',
];

export const ProfileModal: React.FC<ProfileModalProps> = ({
  isOpen,
  onClose,
  user,
  onUpdateUser,
}) => {
  const [avatarUrl, setAvatarUrl] = useState(user.avatarUrl || PRESET_AVATARS[0]);
  const [showSavedToast, setShowSavedToast] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  if (!isOpen) return null;

  const isAvatarChanged = avatarUrl !== user.avatarUrl;

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        if (typeof reader.result === 'string') {
          setAvatarUrl(reader.result);
        }
      };
      reader.readAsDataURL(file);
    }
  };

  const handleSaveAvatar = (e: React.FormEvent) => {
    e.preventDefault();
    const updated: User = {
      ...user,
      avatarUrl,
    };
    onUpdateUser(updated);
    setShowSavedToast(true);
    setTimeout(() => {
      setShowSavedToast(false);
      onClose();
    }, 1000);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        onClick={onClose}
        className="absolute inset-0 bg-slate-900/60 dark:bg-slate-950/80 backdrop-blur-sm"
      />

      {/* Modal Dialog */}
      <motion.div
        initial={{ opacity: 0, scale: 0.95, y: 15 }}
        animate={{ opacity: 1, scale: 1, y: 0 }}
        exit={{ opacity: 0, scale: 0.95, y: 15 }}
        transition={{ type: 'spring', stiffness: 450, damping: 30 }}
        className="relative w-full max-w-lg bg-white dark:bg-slate-900 rounded-3xl p-6 sm:p-8 shadow-2xl border border-slate-100 dark:border-slate-800 z-10 space-y-5 text-slate-800 dark:text-slate-100 overflow-hidden"
      >
        {/* Top Accent Ribbon */}
        <div className="absolute top-0 left-0 right-0 h-2 bg-gradient-to-r from-dau-orange via-dau-blue to-indigo-600" />

        {/* Header */}
        <div className="flex items-center justify-between pb-3 border-b border-slate-100 dark:border-slate-800">
          <div className="flex items-center space-x-2.5">
            <div className="w-8 h-8 rounded-xl bg-dau-blue/10 dark:bg-blue-950/80 text-dau-blue dark:text-blue-400 flex items-center justify-center font-bold">
              <IdCard className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-base font-bold text-dau-navy dark:text-white leading-tight">
                Hồ Sơ Thí Sinh & Ảnh Dự Thi
              </h2>
              <p className="text-[11px] text-slate-400">
                Thông tin hồ sơ chính thức Trường Đại học Kiến trúc Đà Nẵng
              </p>
            </div>
          </div>

          <button
            onClick={onClose}
            className="p-1.5 rounded-xl text-slate-400 hover:text-slate-600 dark:hover:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Save success toast */}
        {showSavedToast && (
          <motion.div
            initial={{ opacity: 0, y: -10 }}
            animate={{ opacity: 1, y: 0 }}
            className="p-3 bg-emerald-50 dark:bg-emerald-950/60 border border-emerald-200 dark:border-emerald-800 rounded-xl text-emerald-800 dark:text-emerald-300 text-xs font-semibold flex items-center justify-center gap-2"
          >
            <Check className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />
            <span>Đã cập nhật ảnh đại diện thẻ dự thi thành công!</span>
          </motion.div>
        )}

        <form onSubmit={handleSaveAvatar} className="space-y-5">
          {/* Avatar Section - THE ONLY EDITABLE AREA */}
          <div className="p-4 rounded-2xl bg-gradient-to-br from-slate-50 to-blue-50/50 dark:from-slate-800/80 dark:to-blue-950/30 border border-dau-blue/20 dark:border-blue-900/40 space-y-3">
            <div className="flex flex-col sm:flex-row items-center gap-4">
              <div className="relative group shrink-0">
                <img
                  src={avatarUrl}
                  alt="Ảnh dự thi"
                  className="w-20 h-20 rounded-2xl object-cover border-2 border-dau-orange shadow-md group-hover:brightness-90 transition-all"
                />
                <button
                  type="button"
                  onClick={() => fileInputRef.current?.click()}
                  className="absolute inset-0 rounded-2xl bg-black/50 text-white flex flex-col items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity text-[10px] font-bold"
                  title="Nhấn để tải ảnh mới"
                >
                  <Camera className="w-5 h-5 mb-0.5" />
                  <span>Đổi ảnh</span>
                </button>
                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  onChange={handleFileUpload}
                  className="hidden"
                />
              </div>

              <div className="space-y-1.5 text-center sm:text-left flex-1 min-w-0">
                <div className="flex items-center justify-center sm:justify-start gap-1.5">
                  <span className="text-xs font-bold text-slate-800 dark:text-slate-200">
                    Ảnh đại diện thẻ dự thi
                  </span>
                  <span className="px-2 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/80 text-emerald-700 dark:text-emerald-400 text-[10px] font-bold">
                    Được phép đổi
                  </span>
                </div>
                <p className="text-[11px] text-slate-500 dark:text-slate-400 leading-relaxed">
                  Bấm trực tiếp vào ảnh để tải ảnh chân dung rõ mặt từ máy tính.
                </p>
                
                {/* Presets quick pick */}
                <div className="flex items-center justify-center sm:justify-start gap-1.5 pt-1">
                  <span className="text-[10px] text-slate-400 font-semibold mr-1">Hoặc chọn mẫu:</span>
                  {PRESET_AVATARS.map((url, idx) => (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => setAvatarUrl(url)}
                      className={`w-6 h-6 rounded-lg overflow-hidden border transition-all ${
                        avatarUrl === url ? 'ring-2 ring-dau-blue scale-110' : 'border-slate-200 dark:border-slate-700 opacity-70 hover:opacity-100'
                      }`}
                    >
                      <img src={url} alt={`Preset ${idx}`} className="w-full h-full object-cover" />
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* Official Information (READ-ONLY) */}
          <div className="space-y-3">
            <div className="flex items-center justify-between text-xs font-bold text-slate-500 dark:text-slate-400 px-0.5">
              <span className="flex items-center gap-1">
                <Lock className="w-3.5 h-3.5 text-slate-400" />
                <span>Thông tin nhân thân chính thức (Chỉ đọc)</span>
              </span>
              <span className="text-[10px] text-slate-400 font-normal">Đồng bộ từ Phòng Đào tạo</span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {/* Full Name - Read only */}
              <div className="p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-200/80 dark:border-slate-700/80">
                <span className="text-[11px] text-slate-400 font-medium block">Họ và tên</span>
                <span className="text-xs font-bold text-slate-800 dark:text-slate-100 flex items-center justify-between mt-0.5">
                  <span>{user.fullName}</span>
                  <Lock className="w-3 h-3 text-slate-400" />
                </span>
              </div>

              {/* Student Code - Read only */}
              <div className="p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-200/80 dark:border-slate-700/80">
                <span className="text-[11px] text-slate-400 font-medium block">
                  {user.studentCode ? 'Mã số sinh viên (MSSV)' : 'Mã cán bộ'}
                </span>
                <span className="text-xs font-mono font-bold text-dau-blue dark:text-blue-400 flex items-center justify-between mt-0.5">
                  <span>{user.studentCode || user.employeeCode}</span>
                  <Lock className="w-3 h-3 text-slate-400" />
                </span>
              </div>

              {/* Date of Birth - Read only */}
              <div className="p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-200/80 dark:border-slate-700/80">
                <span className="text-[11px] text-slate-400 font-medium block flex items-center gap-1">
                  <Calendar className="w-3 h-3 text-dau-orange" />
                  <span>Ngày tháng năm sinh</span>
                </span>
                <span className="text-xs font-medium text-slate-800 dark:text-slate-100 flex items-center justify-between mt-0.5">
                  <span>{user.dob || '15/08/2004'}</span>
                  <Lock className="w-3 h-3 text-slate-400" />
                </span>
              </div>

              {/* Class - Read only */}
              <div className="p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-200/80 dark:border-slate-700/80">
                <span className="text-[11px] text-slate-400 font-medium block flex items-center gap-1">
                  <GraduationCap className="w-3 h-3 text-dau-blue" />
                  <span>Lớp sinh hoạt</span>
                </span>
                <span className="text-xs font-medium text-slate-800 dark:text-slate-100 flex items-center justify-between mt-0.5">
                  <span>{user.className || '23CT1'}</span>
                  <Lock className="w-3 h-3 text-slate-400" />
                </span>
              </div>
            </div>

            {/* Email & Faculty info */}
            <div className="p-3 bg-slate-50 dark:bg-slate-800/40 rounded-xl border border-slate-200/80 dark:border-slate-700/80 flex items-center justify-between text-xs text-slate-600 dark:text-slate-300">
              <div className="flex items-center space-x-2 truncate">
                <Mail className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                <span className="truncate">Email trường: <strong className="font-mono text-slate-800 dark:text-slate-100">{user.email}</strong></span>
              </div>
              <span className="text-[10px] text-slate-400 shrink-0 hidden sm:inline">{user.facultyName}</span>
            </div>
          </div>

          {/* Policy Notice */}
          <div className="p-2.5 rounded-xl bg-amber-50 dark:bg-amber-950/40 border border-amber-200 dark:border-amber-900/60 text-[11px] text-amber-800 dark:text-amber-300 flex items-start gap-2">
            <ShieldAlert className="w-4 h-4 shrink-0 text-dau-orange mt-0.5" />
            <span>Họ tên, MSSV và ngày sinh là dữ liệu nhân thân chính thức do Phòng Đào tạo quản lý. Sinh viên chỉ được phép cập nhật ảnh đại diện thẻ thi.</span>
          </div>

          {/* Action buttons */}
          <div className="flex justify-end space-x-3 pt-2 border-t border-slate-100 dark:border-slate-800">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-xl border border-slate-300 dark:border-slate-700 text-xs font-bold text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors"
            >
              Đóng
            </button>
            <button
              type="submit"
              disabled={!isAvatarChanged}
              className={`px-5 py-2 rounded-xl text-xs font-bold shadow-md transition-all flex items-center space-x-1.5 ${
                isAvatarChanged
                  ? 'bg-dau-blue hover:bg-blue-700 text-white shadow-dau-blue/20 cursor-pointer'
                  : 'bg-slate-200 dark:bg-slate-800 text-slate-400 dark:text-slate-500 cursor-not-allowed shadow-none'
              }`}
            >
              <Check className="w-4 h-4" />
              <span>Lưu ảnh đại diện</span>
            </button>
          </div>
        </form>
      </motion.div>
    </div>
  );
};
