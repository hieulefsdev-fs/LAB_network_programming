import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User } from '../../types';
import { findUserByUsername, QUICK_ACCOUNTS } from '../../app/store';
import { 
  Lock, 
  User as UserIcon, 
  ArrowRight,
  Sun,
  Moon,
  Sparkles,
  AlertCircle,
  CheckCircle2,
  HelpCircle,
  GraduationCap,
  BookOpen,
  Layers,
  ClipboardCheck,
  Building2,
  UserCheck,
  ShieldCheck
} from 'lucide-react';

interface LoginViewProps {
  onLoginSuccess: (user: User) => void;
  isDarkMode: boolean;
  onToggleDarkMode: () => void;
}

const ROLE_ICONS: Record<string, React.ReactNode> = {
  STUDENT: <GraduationCap className="w-4 h-4" />,
  LECTURER: <BookOpen className="w-4 h-4" />,
  EXAM_MANAGEMENT: <Layers className="w-4 h-4" />,
  EXAM_OFFICE: <ClipboardCheck className="w-4 h-4" />,
  FACULTY: <Building2 className="w-4 h-4" />,
  EXAM_SUPERVISOR: <UserCheck className="w-4 h-4" />,
  TRAINING_OFFICE: <ShieldCheck className="w-4 h-4" />,
  ADMIN: <ShieldCheck className="w-4 h-4" />,
};

export const LoginView: React.FC<LoginViewProps> = ({
  onLoginSuccess,
  isDarkMode,
  onToggleDarkMode,
}) => {
  const [username, setUsername] = useState('student');
  const [password, setPassword] = useState('dau@12345');
  const [rememberMe, setRememberMe] = useState(true);
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [showDemoChips, setShowDemoChips] = useState(true);

  // Dynamically detect user role while typing
  const detectedUser = findUserByUsername(username);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);

    const user = findUserByUsername(username);
    if (!user) {
      setErrorMessage('Tên đăng nhập không tồn tại trên hệ thống DAU. Vui lòng thử các tài khoản demo được liệt kê bên dưới.');
      return;
    }

    setIsLoading(true);
    setTimeout(() => {
      setIsLoading(false);
      onLoginSuccess(user);
    }, 400);
  };

  const handleFillAccount = (userKey: string) => {
    setUsername(userKey);
    setPassword('dau@12345');
    setErrorMessage(null);
  };

  return (
    <div className="min-h-[calc(100vh-4rem)] flex flex-col items-center justify-center p-4 sm:p-6 lg:p-8 relative overflow-hidden bg-gradient-to-br from-slate-100 via-sky-50 to-amber-50/40 dark:from-[#080E1E] dark:via-[#0B152B] dark:to-[#0F2042] transition-colors duration-300">
      
      {/* Decorative architectural background glows */}
      <div className="absolute top-0 right-0 w-[550px] h-[550px] bg-dau-blue/5 dark:bg-blue-500/10 rounded-full blur-3xl pointer-events-none -mr-32 -mt-32" />
      <div className="absolute bottom-0 left-0 w-[450px] h-[450px] bg-dau-orange/5 dark:bg-amber-500/10 rounded-full blur-3xl pointer-events-none -ml-32 -mb-32" />

      {/* Top Floating Dark/Light Toggle */}
      <div className="absolute top-4 right-4 z-20">
        <button
          type="button"
          onClick={onToggleDarkMode}
          className="p-2.5 rounded-2xl bg-white/80 dark:bg-slate-800/80 backdrop-blur-md border border-slate-200 dark:border-slate-700 shadow-sm text-slate-700 dark:text-slate-200 hover:scale-105 transition-all flex items-center gap-2 text-xs font-semibold"
          title="Chuyển chế độ Giao diện Sáng / Tối"
        >
          {isDarkMode ? (
            <>
              <Sun className="w-4 h-4 text-amber-400" />
              <span className="hidden sm:inline">Chế độ Sáng</span>
            </>
          ) : (
            <>
              <Moon className="w-4 h-4 text-dau-blue" />
              <span className="hidden sm:inline">Chế độ Tối</span>
            </>
          )}
        </button>
      </div>

      <div className="w-full max-w-md relative z-10 space-y-6">
        
        {/* Main Login Card */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.35, ease: 'easeOut' }}
          className="bg-white dark:bg-slate-900 rounded-3xl shadow-xl border border-slate-200/90 dark:border-slate-800 p-6 sm:p-8 backdrop-blur-md relative overflow-hidden transition-colors duration-300"
        >
          {/* Top accent bar */}
          <div className="absolute top-0 left-0 right-0 h-2 bg-gradient-to-r from-dau-orange via-dau-blue to-indigo-600" />

          {/* DAU Official Logo & School Header */}
          <div className="text-center space-y-3 pb-6 border-b border-slate-100 dark:border-slate-800">
            <div className="flex justify-center">
              <div className="w-20 h-20 rounded-2xl bg-white dark:bg-slate-800 p-2 shadow-md border border-slate-100 dark:border-slate-700 flex items-center justify-center">
                <img
                  src="/logo-dau.png"
                  alt="Trường Đại học Kiến trúc Đà Nẵng Logo"
                  className="w-full h-full object-contain"
                />
              </div>
            </div>
            <div>
              <span className="text-[11px] font-bold text-dau-orange dark:text-amber-400 tracking-wider uppercase block">
                Trường Đại học Kiến trúc Đà Nẵng
              </span>
              <h1 className="text-xl sm:text-2xl font-black text-dau-navy dark:text-white tracking-tight mt-0.5">
                CỔNG THI TRẮC NGHIỆM
              </h1>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                Đăng nhập tài khoản trường cấp để tự động chuyển vào phân hệ tương ứng
              </p>
            </div>
          </div>

          {/* Form */}
          <form onSubmit={handleSubmit} className="space-y-4 pt-5">
            {/* Dynamic Role Detected Pill */}
            <AnimatePresence>
              {detectedUser && (
                <motion.div
                  initial={{ opacity: 0, height: 0, y: -5 }}
                  animate={{ opacity: 1, height: 'auto', y: 0 }}
                  exit={{ opacity: 0, height: 0, y: -5 }}
                  className="p-2.5 rounded-2xl bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800 flex items-center space-x-3 text-xs"
                >
                  <img
                    src={detectedUser.avatarUrl}
                    alt={detectedUser.fullName}
                    className="w-8 h-8 rounded-full object-cover border border-dau-orange"
                  />
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center space-x-1.5 font-bold text-dau-blue dark:text-blue-400">
                      {ROLE_ICONS[detectedUser.role]}
                      <span>Vai trò nhận diện: {detectedUser.role}</span>
                    </div>
                    <div className="text-slate-700 dark:text-slate-300 font-semibold truncate">
                      {detectedUser.fullName}
                    </div>
                  </div>
                  <CheckCircle2 className="w-4 h-4 text-emerald-500 shrink-0" />
                </motion.div>
              )}
            </AnimatePresence>

            {/* Error Message */}
            {errorMessage && (
              <motion.div
                initial={{ opacity: 0, y: -5 }}
                animate={{ opacity: 1, y: 0 }}
                className="p-3 rounded-xl bg-rose-50 dark:bg-rose-950/50 border border-rose-200 dark:border-rose-800 text-rose-700 dark:text-rose-300 text-xs flex items-start gap-2"
              >
                <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                <span>{errorMessage}</span>
              </motion.div>
            )}

            {/* Username Field */}
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 uppercase tracking-wider mb-1.5">
                Tài khoản / MSSV
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400 dark:text-slate-500">
                  <UserIcon className="w-4 h-4" />
                </div>
                <input
                  type="text"
                  required
                  value={username}
                  onChange={(e) => {
                    setUsername(e.target.value);
                    setErrorMessage(null);
                  }}
                  className="w-full pl-9 pr-4 py-2.5 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm font-medium focus:border-dau-blue focus:ring-2 focus:ring-dau-blue/20 outline-none transition-all"
                  placeholder="Ví dụ: student, teacher, admin..."
                />
              </div>
            </div>

            {/* Password Field */}
            <div>
              <div className="flex items-center justify-between mb-1.5">
                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 uppercase tracking-wider">
                  Mật khẩu
                </label>
                <a href="#" className="text-xs font-medium text-dau-blue dark:text-blue-400 hover:underline">
                  Quên mật khẩu?
                </a>
              </div>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-slate-400 dark:text-slate-500">
                  <Lock className="w-4 h-4" />
                </div>
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-9 pr-4 py-2.5 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm font-medium focus:border-dau-blue focus:ring-2 focus:ring-dau-blue/20 outline-none transition-all"
                  placeholder="••••••••"
                />
              </div>
            </div>

            <div className="flex items-center justify-between pt-1">
              <label className="flex items-center space-x-2 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                  className="rounded text-dau-blue focus:ring-dau-blue w-4 h-4"
                />
                <span className="text-xs text-slate-600 dark:text-slate-400 font-medium">Ghi nhớ đăng nhập</span>
              </label>
              <span className="text-xs text-emerald-600 dark:text-emerald-400 font-semibold bg-emerald-50 dark:bg-emerald-950/60 px-2 py-0.5 rounded border border-emerald-200 dark:border-emerald-800">
                Máy chủ sẵn sàng
              </span>
            </div>

            {/* Submit Button */}
            <motion.button
              whileHover={{ scale: 1.015 }}
              whileTap={{ scale: 0.985 }}
              type="submit"
              disabled={isLoading}
              className="w-full py-3 px-4 rounded-xl font-bold text-white bg-gradient-to-r from-dau-blue to-indigo-600 hover:from-blue-700 hover:to-indigo-700 shadow-lg shadow-dau-blue/25 flex items-center justify-center space-x-2 transition-all mt-4"
            >
              {isLoading ? (
                <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
              ) : (
                <>
                  <span>Đăng nhập hệ thống</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </motion.button>
          </form>
        </motion.div>

        {/* Demo Accounts Quick-Fill Box */}
        <div className="bg-white/80 dark:bg-slate-900/80 rounded-2xl p-4 border border-slate-200 dark:border-slate-800 backdrop-blur-md space-y-3">
          <div className="flex items-center justify-between text-xs">
            <span className="font-bold text-slate-700 dark:text-slate-300 flex items-center gap-1.5">
              <Sparkles className="w-3.5 h-3.5 text-dau-orange" />
              <span>Gợi ý tài khoản demo (Nhấn để điền nhanh):</span>
            </span>
            <button
              onClick={() => setShowDemoChips(!showDemoChips)}
              className="text-dau-blue dark:text-blue-400 font-semibold hover:underline"
            >
              {showDemoChips ? 'Thu gọn' : 'Mở rộng'}
            </button>
          </div>

          {showDemoChips && (
            <div className="grid grid-cols-2 gap-1.5 pt-1">
              {QUICK_ACCOUNTS.map((acc) => {
                const isSelected = username === acc.username;
                return (
                  <button
                    key={acc.username}
                    type="button"
                    onClick={() => handleFillAccount(acc.username)}
                    className={`p-2 rounded-xl text-left border text-[11px] transition-all flex items-center justify-between ${
                      isSelected
                        ? 'bg-dau-blue text-white border-dau-blue font-bold shadow-sm'
                        : 'bg-slate-50 dark:bg-slate-800 text-slate-700 dark:text-slate-300 border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-700'
                    }`}
                  >
                    <div>
                      <div className="font-semibold">{acc.roleLabel}</div>
                      <div className={`text-[10px] font-mono ${isSelected ? 'text-blue-100' : 'text-slate-400'}`}>
                        {acc.username}
                      </div>
                    </div>
                    {isSelected && <CheckCircle2 className="w-3.5 h-3.5" />}
                  </button>
                );
              })}
            </div>
          )}
        </div>

      </div>
    </div>
  );
};
