import React from 'react';
import { User } from '../../types';
import { 
  LogOut, 
  Sun,
  Moon,
  IdCard
} from 'lucide-react';

interface NavbarProps {
  currentUser: User | null;
  onLogout: () => void;
  onNavigateHome: () => void;
  onOpenProfile: () => void;
  isTakingExam?: boolean;
  isDarkMode: boolean;
  onToggleDarkMode: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({
  currentUser,
  onLogout,
  onNavigateHome,
  onOpenProfile,
  isTakingExam = false,
  isDarkMode,
  onToggleDarkMode,
}) => {
  return (
    <header className="sticky top-0 z-40 bg-dau-navy dark:bg-[#071124] text-white shadow-md border-b border-dau-navy/80 dark:border-slate-800 transition-colors duration-300">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        
        {/* Brand & Logo with Official DAU Crest */}
        <div 
          onClick={isTakingExam ? undefined : onNavigateHome}
          className={`flex items-center space-x-3 select-none ${isTakingExam ? 'cursor-default' : 'cursor-pointer group'}`}
        >
          <div className="w-11 h-11 rounded-2xl bg-white p-1 shadow-md flex items-center justify-center shrink-0 group-hover:scale-105 transition-transform">
            <img
              src="/logo-dau.png"
              alt="Logo Đại học Kiến trúc Đà Nẵng"
              className="w-full h-full object-contain"
            />
          </div>
          <div>
            <div className="flex items-center space-x-2">
              <span className="font-bold text-sm sm:text-base tracking-tight text-white">
                ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG
              </span>
              <span className="hidden sm:inline-block px-2 py-0.5 text-[10px] font-extrabold bg-dau-orange text-white rounded shadow-sm">
                THI TRỰC TUYẾN
              </span>
            </div>
            <p className="text-[11px] text-slate-300 font-light hidden sm:block">
              Hệ thống Quản lý & Tổ chức Thi Trắc Nghiệm Toàn Trường
            </p>
          </div>
        </div>

        {/* Right action group */}
        <div className="flex items-center space-x-2 sm:space-x-3">
          {/* Dark / Light Mode Toggle Button */}
          <button
            type="button"
            onClick={onToggleDarkMode}
            className="p-2 rounded-xl bg-white/10 hover:bg-white/15 text-slate-200 hover:text-white transition-all flex items-center justify-center"
            title={isDarkMode ? 'Chuyển sang chế độ Sáng' : 'Chuyển sang chế độ Tối'}
          >
            {isDarkMode ? (
              <Sun className="w-4 h-4 text-amber-400" />
            ) : (
              <Moon className="w-4 h-4 text-sky-200" />
            )}
          </button>

          {currentUser && (
            <>
              {/* User Avatar & Info Button -> Click opens Profile Modal */}
              <button
                type="button"
                onClick={onOpenProfile}
                className="flex items-center space-x-2.5 p-1 sm:px-2.5 sm:py-1.5 rounded-2xl hover:bg-white/10 border border-transparent hover:border-white/15 transition-all text-left group"
                title="Bấm vào để xem hồ sơ và cập nhật ảnh đại diện"
              >
                <div className="relative shrink-0">
                  <img
                    src={currentUser.avatarUrl}
                    alt={currentUser.fullName}
                    className="w-9 h-9 rounded-full border-2 border-dau-orange object-cover shadow group-hover:scale-105 transition-transform"
                  />
                  <div className="absolute -bottom-0.5 -right-0.5 w-3.5 h-3.5 bg-dau-blue rounded-full border border-white flex items-center justify-center text-[8px] text-white">
                    <IdCard className="w-2.5 h-2.5" />
                  </div>
                </div>

                <div className="hidden sm:block">
                  <div className="text-xs font-bold text-white leading-tight group-hover:text-amber-300 transition-colors flex items-center gap-1">
                    <span>{currentUser.fullName}</span>
                  </div>
                  <div className="text-[10px] text-slate-300 font-medium">
                    {currentUser.studentCode ? `MSSV: ${currentUser.studentCode}` : currentUser.employeeCode || currentUser.role}
                  </div>
                </div>
              </button>

              {/* Logout button */}
              {!isTakingExam && (
                <button
                  onClick={onLogout}
                  title="Đăng xuất khỏi hệ thống"
                  className="p-2 text-slate-300 hover:text-white hover:bg-white/10 rounded-xl transition-colors ml-0.5"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              )}
            </>
          )}
        </div>
      </div>
    </header>
  );
};
