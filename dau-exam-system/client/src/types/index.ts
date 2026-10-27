export type UserRole =
  | 'STUDENT'
  | 'LECTURER'
  | 'EXAM_MANAGEMENT'
  | 'EXAM_OFFICE'
  | 'FACULTY'
  | 'EXAM_SUPERVISOR'
  | 'TRAINING_OFFICE'
  | 'ADMIN';

export interface User {
  id: string;
  username: string;
  fullName: string;
  email: string;
  role: UserRole;
  studentCode?: string;
  employeeCode?: string;
  facultyName?: string;
  className?: string;
  avatarUrl?: string;
  dob?: string;
}

export type QuestionDifficulty = 'EASY' | 'MEDIUM' | 'HARD';
export type QuestionType = 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE';

export interface QuestionOption {
  id: string;
  label: 'A' | 'B' | 'C' | 'D';
  content: string;
}

export interface Question {
  id: string;
  code: string;
  content: string;
  type: QuestionType;
  subjectName: string;
  subjectCode: string;
  chapter: string;
  difficulty: QuestionDifficulty;
  points: number;
  options: QuestionOption[];
  correctOptionId?: string; // Hidden for students during exam
  imageUrl?: string;
}

export interface ExamSession {
  id: string;
  title: string;
  subjectName: string;
  subjectCode: string;
  examDate: string; // DD/MM/YYYY
  startTime: string; // HH:mm
  endTime: string; // HH:mm
  durationMinutes: number;
  totalQuestions: number;
  roomName: string;
  building: string;
  status: 'SCHEDULED' | 'READY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  supervisorName?: string;
  isEligible: boolean;
}

export interface StudentAttempt {
  attemptId: string;
  sessionId: string;
  startedAt: string;
  deadlineAt: string;
  durationMinutes: number;
  answers: Record<string, string>; // questionId -> optionId
  flaggedQuestionIds: string[];
  isSubmitted: boolean;
  score?: number;
  totalScore?: number;
}

export interface CandidateInRoom {
  id: string;
  studentCode: string;
  fullName: string;
  className: string;
  roomName: string;
  attendanceStatus: 'PRESENT' | 'ABSENT' | 'NOT_CHECKED';
  examStatus: 'NOT_STARTED' | 'TESTING' | 'SUBMITTED' | 'VIOLATED';
  violationCount: number;
}

export interface ExamDraft {
  id: string;
  title: string;
  subjectName: string;
  subjectCode: string;
  lecturerName: string;
  durationMinutes: number;
  totalQuestions: number;
  status: 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'NEEDS_REVISION' | 'APPROVED';
  submittedAt: string;
  reviewComment?: string;
  matrixScore?: {
    easyCount: number;
    mediumCount: number;
    hardCount: number;
    isMatrixMatched: boolean;
  };
}

export interface ExamResult {
  id: string;
  examTitle: string;
  subjectName: string;
  subjectCode: string;
  studentCode: string;
  fullName: string;
  score: number;
  maxScore: number;
  submittedAt: string;
  isPublished: boolean;
  status: 'PASSED' | 'FAILED';
  hasAppealed?: boolean;
}
