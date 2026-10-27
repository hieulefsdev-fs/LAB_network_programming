# HỆ THỐNG THI TRẮC NGHIỆM TRỰC TUYẾN - TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG (DAU)

Hệ thống quản lý và tổ chức thi trắc nghiệm trực tuyến dành cho **Trường Đại học Kiến trúc Đà Nẵng (DAU)** phục vụ 8 nhóm đối tượng: Giảng viên, Phòng Quản lý, Phòng Khảo thí, Khoa chuyên môn, Giám sát phòng thi, Sinh viên, Phòng Đào tạo và Quản trị viên.

---

## 1. CẤU TRÚC THƯ MỤC DỰ ÁN

```text
dau-exam-system/
├── client/          # Ứng dụng Frontend React + TypeScript + Vite + Tailwind CSS + Framer Motion
├── server/          # Ứng dụng Backend Java (Spring Boot / REST API & Socket)
├── docs/            # Toàn bộ tài liệu phân tích, kiến trúc, phân quyền và đặc tả API
│   ├── requirements.md
│   ├── role-permissions.md
│   ├── workflows.md
│   ├── architecture.md
│   ├── erd.md
│   └── api-specification.md
└── README.md
```

---

## 2. HƯỚNG DẪN KHỞI CHẠY NHANH FRONTEND (CLIENT)

### Yêu cầu môi trường:
- Node.js >= 18.x
- npm >= 9.x

### Các bước khởi chạy:
```bash
# 1. Di chuyển vào thư mục client
cd client

# 2. Cài đặt các thư viện phụ thuộc
npm install

# 3. Khởi chạy môi trường phát triển (Dev Server)
npm run dev
```

Truy cập ứng dụng tại: `http://localhost:5173`

---

## 3. TÀI KHOẢN TRẢI NGHIỆM DEMO (8 VAI TRÒ)

Tại màn hình đăng nhập, bạn có thể nhấn trực tiếp vào thanh chọn vai trò morphing để tự động điền tài khoản:

1. **Sinh viên**: `student` / `dau@12345` (Trải nghiệm phòng thi, làm bài trắc nghiệm với hiệu ứng morphing selector, đồng hồ đếm ngược, nộp bài).
2. **Giảng viên**: `lecturer` / `dau@12345` (Quản lý ngân hàng câu hỏi, tạo đề thi, nộp đề).
3. **Phòng Quản lý**: `management` / `dau@12345` (Thẩm định đề, đối chiếu ma trận, phê duyệt đề).
4. **Phòng Khảo thí**: `exam_office` / `dau@12345` (Lập lịch ca thi, bố trí phòng thi, gán đề duyệt).
5. **Khoa chuyên môn**: `faculty` / `dau@12345` (Phân công cán bộ coi thi, kiểm tra trùng lịch).
6. **Giám sát phòng thi**: `proctor` / `dau@12345` (Điểm danh thí sinh theo MSSV, ghi nhận vi phạm, lập biên bản sự cố).
7. **Phòng Đào tạo**: `training` / `dau@12345` (Thống kê kết quả thi, công bố điểm, xử lý phúc khảo).
8. **Admin hệ thống**: `admin` / `dau@12345` (Quản trị tài khoản, danh mục tổ chức, audit logs).
