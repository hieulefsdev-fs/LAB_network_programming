# ĐẶC TẢ API BACKEND (REST API v1)
## DAU EXAM SYSTEM API CONTRACT

---

## 1. TIÊU CHUẨN CHUNG
- Base URL: `/api/v1`
- Định dạng dữ liệu: `application/json; charset=utf-8`
- Xác thực: `Authorization: Bearer <JWT_ACCESS_TOKEN>`
- Xử lý lỗi chuẩn:
```json
{
  "statusCode": 403,
  "error": "FORBIDDEN",
  "message": "Bạn không có quyền thực hiện thao tác này",
  "timestamp": "2026-10-19T02:00:00Z"
}
```

---

## 2. DANH SÁCH ENDPOINTS CỐT LÕI

### 2.1. Xác thực (Auth)
- `POST /api/v1/auth/login` - Đăng nhập (username, password, selected_role)
- `GET /api/v1/auth/me` - Lấy thông tin tài khoản hiện hành & danh sách quyền
- `POST /api/v1/auth/logout` - Đăng xuất & thu hồi token

### 2.2. Ngân hàng câu hỏi (Questions)
- `GET /api/v1/questions` - Danh sách câu hỏi (hỗ trợ lọc theo subjectId, chapter, difficulty)
- `POST /api/v1/questions` - Thêm mới câu hỏi
- `PATCH /api/v1/questions/:id` - Cập nhật câu hỏi
- `DELETE /api/v1/questions/:id` - Xóa mềm câu hỏi

### 2.3. Đề thi & Duyệt đề (Exam Drafts & Reviews)
- `GET /api/v1/exam-drafts` - Danh sách đề nháp của giảng viên
- `POST /api/v1/exam-drafts` - Tạo đề thi mới
- `POST /api/v1/exam-drafts/:id/submit` - Giảng viên nộp đề cho Phòng Quản lý
- `POST /api/v1/exam-drafts/:id/review` - Phòng Quản lý duyệt hoặc trả đề

### 2.4. Ca thi & Phòng thi (Exam Sessions)
- `GET /api/v1/exam-sessions` - Danh sách ca thi
- `POST /api/v1/exam-sessions` - Khảo thí tạo ca thi mới
- `POST /api/v1/exam-sessions/:id/assign-room` - Bố trí phòng thi
- `POST /api/v1/proctor-assignments` - Khoa phân công cán bộ coi thi

### 2.5. Phòng thi & Làm bài Sinh viên (Exam Attempts)
- `GET /api/v1/student/exam-sessions` - Danh sách ca thi của sinh viên
- `POST /api/v1/exam-attempts/start` - Bắt đầu làm bài (khởi tạo deadline)
- `PUT /api/v1/exam-attempts/:id/answers/:questionId` - Lưu tạm câu trả lời
- `POST /api/v1/exam-attempts/:id/submit` - Nộp bài thi chính thức (Idempotent)

### 2.6. Điểm số & Phúc khảo (Results & Appeals)
- `GET /api/v1/results` - Xem kết quả thi (cho Phòng Đào tạo)
- `POST /api/v1/results/publish` - Phòng Đào tạo công bố điểm
- `GET /api/v1/student/results` - Sinh viên tra cứu điểm đã công bố
- `POST /api/v1/appeals` - Sinh viên gửi đơn phúc khảo
- `PATCH /api/v1/appeals/:id/resolve` - Xử lý đơn phúc khảo
