# QUY TRÌNH NGHIỆP VỤ & STATE MACHINES
## HỆ THỐNG THI TRẮC NGHIỆM TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG (DAU)

---

## 1. QUY TRÌNH DUYỆT ĐỀ THI (EXAM DRAFT LIFECYCLE)

```mermaid
stateDiagram-v2
    [*] --> DRAFT: Giảng viên tạo đề
    DRAFT --> SUBMITTED: Giảng viên nộp đề
    SUBMITTED --> UNDER_REVIEW: Phòng Quản lý tiếp nhận
    UNDER_REVIEW --> NEEDS_REVISION: Không đạt ma trận / Trả lại kèm lý do
    NEEDS_REVISION --> DRAFT: Giảng viên chỉnh sửa
    UNDER_REVIEW --> APPROVED: Phòng Quản lý phê duyệt
    APPROVED --> ARCHIVED: Lưu kho đề chính thức
```

### Các trạng thái đề:
- `DRAFT`: Đề nháp do Giảng viên khởi tạo và biên soạn.
- `SUBMITTED`: Đã nộp lên Phòng Quản lý, giảng viên không được tự ý sửa đổi.
- `UNDER_REVIEW`: Đang được chuyên viên Phòng Quản lý thẩm định & đối chiếu ma trận.
- `NEEDS_REVISION`: Bị trả lại do thiếu số câu, sai ma trận, hoặc lỗi nội dung.
- `APPROVED`: Đã được phê duyệt chính thức, trở thành đề thi chuẩn (`OfficialExam`).
- `ARCHIVED`: Đề thi lưu kho hoặc đã sử dụng qua các kỳ thi.

---

## 2. QUY TRÌNH TỔ CHỨC CA THI (EXAM SESSION LIFECYCLE)

```mermaid
stateDiagram-v2
    [*] --> DRAFT: Khảo thí tạo ca thi
    DRAFT --> SCHEDULED: Xếp phòng & Gắn đề duyệt
    SCHEDULED --> READY: Khoa xác nhận phân công giám thị
    READY --> IN_PROGRESS: Đến giờ mở ca thi
    IN_PROGRESS --> COMPLETED: Hết giờ thi & Đóng nộp bài
    SCHEDULED --> CANCELLED: Ca thi bị hủy
    READY --> CANCELLED: Ca thi bị hủy
```

### Các trạng thái ca thi:
- `DRAFT`: Ca thi đang được lên kế hoạch (chưa gắn phòng hoặc đề).
- `SCHEDULED`: Đã có ngày giờ, phòng thi, danh sách sinh viên dự kiến.
- `READY`: Đã đủ đề duyệt, phòng thi và giám sát viên được Khoa phân công.
- `IN_PROGRESS`: Đang diễn ra, sinh viên được phép vào phòng thi làm bài.
- `COMPLETED`: Đã kết thúc, toàn bộ bài thi được khóa lại để chấm điểm.
- `CANCELLED`: Ca thi bị hủy bỏ do sự cố bất khả kháng.

---

## 3. QUY TRÌNH LÀM BÀI CỦA THÍ SINH (EXAM ATTEMPT LIFECYCLE)

```mermaid
stateDiagram-v2
    [*] --> NOT_STARTED: Sinh viên có tên trong ca thi
    NOT_STARTED --> IN_PROGRESS: Bắt đầu làm bài (Server sinh deadline)
    IN_PROGRESS --> SUBMITTED: Sinh viên chủ động nộp bài
    IN_PROGRESS --> AUTO_SUBMITTED: Hết giờ (Server tự động khóa & nộp)
    SUBMITTED --> GRADED: Hệ thống tự động chấm điểm trắc nghiệm
    AUTO_SUBMITTED --> GRADED: Hệ thống tự động chấm điểm trắc nghiệm
    GRADED --> PUBLISHED: Phòng Đào tạo công bố điểm
```

### Nguyên tắc bảo mật bài làm:
1. `deadline_at` do máy chủ tính toán dựa trên `started_at + duration_minutes`.
2. Trình duyệt tải lại (F5) không sinh lượt thi mới mà phục hồi lượt thi hiện tại.
3. Khi đã chuyển sang `SUBMITTED` hoặc `AUTO_SUBMITTED`, mọi cập nhật câu trả lời đều bị từ chối với lỗi `HTTP 400 - Exam Already Submitted`.
