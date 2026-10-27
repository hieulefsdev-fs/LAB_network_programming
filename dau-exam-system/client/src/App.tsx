import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { User, ExamSession } from './types';
import { Navbar } from './components/common/Navbar';
import { ProfileModal } from './components/common/ProfileModal';
import { LoginView } from './features/auth/LoginView';
import { StudentDashboard } from './features/dashboard/StudentDashboard';
import { StudentExamView } from './features/taking-exam/StudentExamView';
import { LecturerView } from './features/question-bank/LecturerView';
import { ExamManagementView } from './features/exam-management/ExamManagementView';
import { ExamOfficeView } from './features/scheduling/ExamOfficeView';
import { FacultyView } from './features/scheduling/FacultyView';
import { ProctorView } from './features/proctoring/ProctorView';
import { TrainingOfficeView } from './features/results/TrainingOfficeView';
import { AdminView } from './features/administration/AdminView';

export const App: React.FC = () => {
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [activeExamSession, setActiveExamSession] = useState<ExamSession | null>(null);
  const [isProfileOpen, setIsProfileOpen] = useState(false);

  // Dark / Light Theme state with LocalStorage persistence
  const [isDarkMode, setIsDarkMode] = useState<boolean>(() => {
    if (typeof window !== 'undefined') {
      const saved = localStorage.getItem('dau_theme_mode');
      if (saved) return saved === 'dark';
      return window.matchMedia('(prefers-color-scheme: dark)').matches;
    }
    return false;
  });

  useEffect(() => {
    if (isDarkMode) {
      document.documentElement.classList.add('dark');
      localStorage.setItem('dau_theme_mode', 'dark');
    } else {
      document.documentElement.classList.remove('dark');
      localStorage.setItem('dau_theme_mode', 'light');
    }
  }, [isDarkMode]);

  const toggleDarkMode = () => {
    setIsDarkMode((prev) => !prev);
  };

  const handleLoginSuccess = (user: User) => {
    setCurrentUser(user);
    setActiveExamSession(null);
  };

  const handleLogout = () => {
    setCurrentUser(null);
    setActiveExamSession(null);
    setIsProfileOpen(false);
  };

  const handleUpdateUser = (updated: User) => {
    setCurrentUser(updated);
  };

  const handleStartExam = (session: ExamSession) => {
    setActiveExamSession(session);
  };

  const handleFinishExam = (_score: number) => {
    // Recorded in session state
  };

  const handleExitExam = () => {
    setActiveExamSession(null);
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-[#080E1E] text-slate-800 dark:text-slate-100 flex flex-col font-sans selection:bg-dau-blue selection:text-white transition-colors duration-300">
      {/* Top Navigation */}
      <Navbar
        currentUser={currentUser}
        onLogout={handleLogout}
        onNavigateHome={() => setActiveExamSession(null)}
        onOpenProfile={() => setIsProfileOpen(true)}
        isTakingExam={activeExamSession !== null}
        isDarkMode={isDarkMode}
        onToggleDarkMode={toggleDarkMode}
      />

      {/* Profile Modal */}
      {currentUser && (
        <ProfileModal
          isOpen={isProfileOpen}
          onClose={() => setIsProfileOpen(false)}
          user={currentUser}
          onUpdateUser={handleUpdateUser}
        />
      )}

      {/* Main App Content with Page Morphing Transitions */}
      <main className="flex-1 flex flex-col">
        <AnimatePresence mode="wait">
          {!currentUser ? (
            <motion.div
              key="login"
              initial={{ opacity: 0, y: 15 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -15 }}
              transition={{ duration: 0.25 }}
              className="flex-1"
            >
              <LoginView
                onLoginSuccess={handleLoginSuccess}
                isDarkMode={isDarkMode}
                onToggleDarkMode={toggleDarkMode}
              />
            </motion.div>
          ) : activeExamSession ? (
            <motion.div
              key="exam-taking"
              initial={{ opacity: 0, scale: 0.98 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.98 }}
              transition={{ duration: 0.3 }}
              className="flex-1"
            >
              <StudentExamView
                user={currentUser}
                session={activeExamSession}
                onFinishExam={handleFinishExam}
                onExitExam={handleExitExam}
              />
            </motion.div>
          ) : (
            <motion.div
              key={`dashboard-${currentUser.role}`}
              initial={{ opacity: 0, y: 12 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -12 }}
              transition={{ duration: 0.25 }}
              className="flex-1"
            >
              {currentUser.role === 'STUDENT' && (
                <StudentDashboard user={currentUser} onStartExam={handleStartExam} />
              )}
              {currentUser.role === 'LECTURER' && (
                <LecturerView user={currentUser} />
              )}
              {currentUser.role === 'EXAM_MANAGEMENT' && (
                <ExamManagementView user={currentUser} />
              )}
              {currentUser.role === 'EXAM_OFFICE' && (
                <ExamOfficeView user={currentUser} />
              )}
              {currentUser.role === 'FACULTY' && (
                <FacultyView user={currentUser} />
              )}
              {currentUser.role === 'EXAM_SUPERVISOR' && (
                <ProctorView user={currentUser} />
              )}
              {currentUser.role === 'TRAINING_OFFICE' && (
                <TrainingOfficeView user={currentUser} />
              )}
              {currentUser.role === 'ADMIN' && (
                <AdminView user={currentUser} />
              )}
            </motion.div>
          )}
        </AnimatePresence>
      </main>

      {/* Footer */}
      {!activeExamSession && (
        <footer className="bg-white dark:bg-slate-900 border-t border-slate-200 dark:border-slate-800 py-6 text-center text-xs text-slate-500 dark:text-slate-400 transition-colors duration-300">
          <div className="max-w-7xl mx-auto px-4 flex flex-col sm:flex-row items-center justify-between gap-3">
            <div className="flex items-center space-x-2">
              <img
                src="/logo-dau.png"
                alt="DAU Logo"
                className="w-5 h-5 object-contain"
              />
              <strong className="text-dau-navy dark:text-slate-200">TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG (DAU)</strong>
              <span>• Hệ thống Thi Trắc Nghiệm Trực Tuyến</span>
            </div>
            <div className="text-slate-400 dark:text-slate-500">
              Nhóm phát triển Lớp 23CT1 • Học phần Lập trình mạng
            </div>
          </div>
        </footer>
      )}
    </div>
  );
};
export default App;
