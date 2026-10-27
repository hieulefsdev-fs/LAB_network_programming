# KẾ HOẠCH KIỂM THỬ HỆ THỐNG THI TRẮC NGHIỆM DAU
## QUALITY ASSURANCE & TEST PLAN

---

## 1. MỤC TIÊU KIỂM THỬ
Đảm bảo tính chính xác tuyệt đối trong việc tính toán thời gian thi, chống gian lận nộp bài nhiều lần, phân quyền 8 nhóm đối tượng (RBAC) và kiểm tra tính nhất quán của cơ sở dữ liệu và giao diện.

---

## 2. CÁC HẠNG MỤC TEST CASES CỐT LÕI

### 2.1. Kiểm thử Phân quyền (RBAC Test)
- `TC_AUTH_01`: Sinh viên không được phép gọi các API tạo câu hỏi, duyệt đề hoặc xếp phòng (kỳ vọng: `HTTP 403 Forbidden`).
- `TC_AUTH_02`: Giảng viên chỉ được xem và sửa câu hỏi thuộc quyền sở hữu của mình hoặc thuộc bộ môn mình phụ trách.
- `TC_AUTH_03`: Cán bộ coi thi chỉ được thao tác trên danh sách thí sinh thuộc đúng phòng thi được phân công.
- `TC_AUTH_04`: Admin kỹ thuật không được tự ý sửa điểm bài thi đã công bố nếu không có quyết định phê duyệt phúc khảo.

### 2.2. Kiểm thử Tính toàn vẹn Bài thi Sinh viên (Exam Integrity Test)
- `TC_EXAM_01`: Đồng hồ đếm ngược server-synchronized không thể bị gia hạn bằng cách F5 hoặc chỉnh sửa giờ trên máy tính cá nhân thí sinh.
- `TC_EXAM_02`: Sau khi bài thi đã được nộp (`SUBMITTED` hoặc `AUTO_SUBMITTED`), mọi request gửi thêm câu trả lời đều bị từ chối với mã lỗi `HTTP 400 Bad Request`.
- `TC_EXAM_03`: Kiểm thử nộp bài đồng thời (Idempotent Submit): Nếu thí sinh click liên tục vào nút nộp bài, hệ thống chỉ ghi nhận 1 giao dịch tính điểm duy nhất.
- `TC_EXAM_04`: Không trả trường `is_correct` hoặc đáp án đúng trong JSON đề thi gửi xuống trình duyệt trong suốt thời gian ca thi đang diễn ra.

### 2.3. Kiểm thử Giao diện & Hiệu ứng (UI & Motion Test)
- `TC_UI_01`: Kiểm tra thanh chọn vai trò chuyển đổi mượt mà với hiệu ứng morphing pill mà không bị giật lag khung hình.
- `TC_UI_02`: Kiểm tra khi chọn các đáp án A/B/C/D, khung active indicator morphing trượt chính xác theo kích thước của thẻ đáp án.
- `TC_UI_03`: Kiểm tra đồng hồ đếm ngược khi thời gian thi còn dưới 5 phút kích hoạt hiệu ứng cảnh báo nhịp tim (pulse alert).
- `TC_UI_04`: Kiểm tra giao diện hiển thị đầy đủ và co dãn linh hoạt trên cả màn hình Desktop (1920x1080), Tablet và Mobile.
