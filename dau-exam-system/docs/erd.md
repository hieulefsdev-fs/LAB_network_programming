# THIẾT KẾ CƠ SỞ DỮ LIỆU & ERD
## DATABASE DESIGN - POSTGRESQL SCHEMA

---

## 1. SƠ ĐỒ THỰC THỂ QUAN HỆ (ERD)

```mermaid
erDiagram
    User ||--o{ UserRole : has
    Role ||--o{ UserRole : assigned_to
    Faculty ||--o{ Department : has
    Faculty ||--o{ Major : has
    Major ||--o{ StudentClass : has
    Subject ||--o{ Question : contains
    Question ||--o{ QuestionOption : has
    ExamDraft ||--o{ ExamDraftQuestion : includes
    Question ||--o{ ExamDraftQuestion : referenced_in
    ExamDraft ||--o{ ExamReview : reviewed_by
    ExamDraft ||--o| OfficialExam : approved_into
    OfficialExam ||--o{ ExamVariant : generates
    ExamPeriod ||--o{ ExamSession : has
    Subject ||--o{ ExamSession : scheduled_for
    ExamSession ||--o{ SessionRoom : allocates
    ExamRoom ||--o{ SessionRoom : used_in
    OfficialExam ||--o{ SessionRoom : assigned_to
    ExamSession ||--o{ ExamCandidate : registers
    User ||--o{ ExamCandidate : student_record
    ExamCandidate ||--o{ ExamAttempt : takes
    ExamAttempt ||--o{ AttemptAnswer : contains
    ExamAttempt ||--o| GradeRecord : evaluated_into
    ExamSession ||--o{ ProctorAssignment : assigns
    User ||--o{ ProctorAssignment : supervisor
```

---

## 2. BẢNG DỮ LIỆU CỐT LÕI

### 2.1. Nhóm Người dùng & Tổ chức
- `users`: id, username, email, password_hash, full_name, student_code, employee_code, status.
- `roles`: id, code (`LECTURER`, `STUDENT`, `EXAM_OFFICE`, v.v.), name.
- `user_roles`: user_id, role_id, scope_id.
- `faculties`, `departments`, `majors`, `student_classes`, `subjects`, `semesters`.

### 2.2. Nhóm Ngân hàng Câu hỏi & Đề thi
- `questions`: id, code, content, question_type, subject_id, chapter, difficulty (`EASY`, `MEDIUM`, `HARD`), default_points, status.
- `question_options`: id, question_id, option_label (A, B, C, D), content, is_correct.
- `exam_drafts`: id, title, subject_id, duration_minutes, total_points, status, submitted_at.
- `exam_reviews`: id, exam_draft_id, reviewer_id, action (`APPROVE`, `REJECT`), comment.
- `official_exams`: id, source_draft_id, approved_by, approved_at, version.

### 2.3. Nhóm Ca thi & Phòng thi
- `exam_sessions`: id, period_id, subject_id, exam_date, start_time, end_time, duration_minutes, status.
- `exam_rooms`: id, room_code, building, capacity.
- `session_rooms`: id, session_id, room_id, official_exam_id.
- `exam_candidates`: id, session_id, student_id, room_id, attendance_status.
- `proctor_assignments`: id, session_id, room_id, user_id, status.

### 2.4. Nhóm Bài thi & Điểm số
- `exam_attempts`: id, candidate_id, started_at, deadline_at, submitted_at, status (`IN_PROGRESS`, `SUBMITTED`, `GRADED`).
- `attempt_answers`: id, attempt_id, question_id, selected_option_id, answered_at.
- `grade_records`: id, attempt_id, total_score, grading_status, graded_at.
- `audit_logs`: id, actor_id, action, resource_type, resource_id, timestamp, metadata.
