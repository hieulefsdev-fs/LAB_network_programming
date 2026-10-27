# MA TRẬN PHÂN QUYỀN HỆ THỐNG THI TRẮC NGHIỆM DAU
## ROLE-BASED ACCESS CONTROL (RBAC) MATRIX

---

## 1. DANH SÁCH VAI TRÒ (ROLES)

| Mã Role | Tên hiển thị tiếng Việt | Mục đích & Trách nhiệm chính |
| :--- | :--- | :--- |
| `LECTURER` | Giảng viên | Soạn câu hỏi, tạo đề thi, nộp đề thẩm định |
| `EXAM_MANAGEMENT` | Phòng Quản lý | Thẩm định đề, đối chiếu ma trận, duyệt đề chính thức |
| `EXAM_OFFICE` | Phòng Khảo thí | Lập lịch thi, xếp phòng, gán đề, yêu cầu coi thi |
| `FACULTY` | Khoa chuyên môn | Phân công cán bộ coi thi, quản lý giảng viên khoa |
| `EXAM_SUPERVISOR` | Giám sát phòng thi | Điểm danh MSSV, giám sát làm bài, lập biên bản vi phạm |
| `STUDENT` | Sinh viên | Xem lịch thi, làm bài thi, nộp bài, xem điểm đã công bố |
| `TRAINING_OFFICE` | Phòng Đào tạo | Thống kê kết quả thi, công bố điểm thi, xử lý phúc khảo |
| `ADMIN` | Quản trị hệ thống | Quản trị tài khoản, danh mục tổ chức, log kiểm toán |

---

## 2. MA TRẬN QUYỀN HẠN CHI TIẾT (PERMISSION MATRIX)

| Mã Quyền (Permission) | LECTURER | EXAM_MANAGEMENT | EXAM_OFFICE | FACULTY | EXAM_SUPERVISOR | STUDENT | TRAINING_OFFICE | ADMIN |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **NGÂN HÀNG CÂU HỎI** | | | | | | | | |
| `question.create` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `question.edit_own` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `question.delete_own` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `question.view_subject` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| **ĐỀ THI & DUYỆT ĐỀ** | | | | | | | | |
| `exam_draft.create` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `exam_draft.submit` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `exam_draft.review` | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `exam_draft.approve` | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `exam_draft.return` | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `official_exam.view` | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| **TỔ CHỨC CA THI & PHÒNG THI** | | | | | | | | |
| `exam_session.create` | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `exam_session.assign_exam`| ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `room.schedule` | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `proctor.request` | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `proctor.assign` | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ | ❌ |
| **GIÁM SÁT & ĐIỂM DANH** | | | | | | | | |
| `proctor.view_room` | ❌ | ❌ | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| `candidate.verify_attend` | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ |
| `violation.record` | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ |
| `incident.report` | ❌ | ❌ | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| **LÀM BÀI THI SINH VIÊN** | | | | | | | | |
| `exam.start_attempt` | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `exam.save_answer` | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `exam.submit_attempt` | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `exam.view_schedule` | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| **ĐIỂM SỐ & PHÚC KHẢO** | | | | | | | | |
| `grade.view_all` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| `grade.publish` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| `grade.view_own_published`| ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ |
| `appeal.submit` | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `appeal.resolve` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| **QUẢN TRỊ KỸ THUẬT** | | | | | | | | |
| `user.manage` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `organization.manage` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `audit_log.view` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `backup.execute` | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
