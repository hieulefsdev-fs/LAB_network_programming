# HỆ THỐNG THI TRẮC NGHIỆM ĐẠI HỌC KIẾN TRÚC (DAU EXAM SYSTEM)

Hệ thống thi trắc nghiệm trực tuyến phân quyền 8 vai trò nghiệp vụ hoàn chỉnh, xây dựng trên nền tảng **Laravel 9 (PHP 8.0+)**, cơ sở dữ liệu **SQLite**, giao diện tối ưu với **TailwindCSS, Blade, Alpine.js**.

---

## 🎯 8 Vai trò nghiệp vụ trong hệ thống

Mật khẩu mặc định cho tất cả các tài khoản demo: `password123`

| STT | Vai trò | Email đăng nhập | Mô tả nhiệm vụ |
|---|---|---|---|
| 1 | **Giảng viên** (`teacher`) | `teacher1@dau.edu.vn` | Quản lý ngân hàng câu hỏi môn học, Import JSON, soạn đề thi, nộp duyệt |
| 2 | **Phòng Quản lý** (`manager`) | `manager@dau.edu.vn` | Kiểm duyệt ngân hàng đề thi, duyệt hoặc yêu cầu sửa đổi đề thi |
| 3 | **Phòng Khảo thí** (`examination`) | `exam_dept@dau.edu.vn` | Lập đợt thi, ca thi, gán phòng thi, chọn đề thi đã được duyệt |
| 4 | **Khoa** (`faculty`) | `faculty_kt@dau.edu.vn` | Phân công cán bộ coi thi vào từng phòng thi (chống trùng lịch) |
| 5 | **Giám sát thi** (`invigilator`) | `invigilator1@dau.edu.vn` | Điểm danh thí sinh, mở/khóa phòng, lập biên bản vi phạm quy chế |
| 6 | **Sinh viên** (`student`) | `student1@dau.edu.vn` | Xem lịch thi, vào phòng thi đúng giờ, làm bài thi trực tuyến |
| 7 | **Phòng Đào tạo** (`training`) | `training@dau.edu.vn` | Tiếp nhận điểm thi, thống kê phổ điểm, công bố điểm, duyệt phúc khảo |
| 8 | **Quản trị hệ thống** (`admin`) | `admin@dau.edu.vn` | Quản trị kỹ thuật (người dùng, khoa, môn học, phân quyền, sao lưu) |

---

## 🚀 Hướng dẫn cài đặt và chạy dự án (Dành cho thành viên nhóm)

### Bước 1: Clone dự án về máy
```bash
git clone <URL_KHO_LƯU_TRỮ_GITHUB_CỦA_BẠN>
cd tracnghiem_app
```

### Bước 2: Cài đặt thư viện Composer & NPM
```bash
composer install
npm install
npm run build
```

### Bước 3: Cấu hình môi trường (.env)
```bash
# Trên Windows (PowerShell/CMD)
copy .env.example .env

# Tạo Application Key
php artisan key:generate
```

### Bước 4: Khởi tạo Cơ sở dữ liệu SQLite & Nạp dữ liệu mẫu
```bash
# Tạo file SQLite (nếu chưa có)
# Trên PowerShell:
New-Item -ItemType File -Path database/database.sqlite -Force

# Chạy migration và nạp toàn bộ 8 tài khoản mẫu cùng dữ liệu kiểm thử
php artisan migrate:fresh --seed
```

### Bước 5: Chạy máy chủ cục bộ
```bash
php artisan serve
```
👉 Mở trình duyệt truy cập: **`http://127.0.0.1:8000`**

---

## 🧪 Chạy bộ kiểm thử tự động 20 kịch bản nghiệp vụ

Để kiểm tra tính toàn vẹn của quy trình nghiệp vụ và import JSON:

```bash
# Chạy bộ test 20 bước quy trình hoàn chỉnh từ soạn đề đến phúc khảo
php artisan test --filter=AcceptanceWorkflowTest

# Chạy bộ test tính năng Import câu hỏi bằng File JSON & Dán chuỗi JSON
php artisan test --filter=QuestionImportJsonTest
```

---

## 📂 Các tính năng cốt lõi đã hoàn thiện

1. **Import Câu Hỏi Linh Hoạt:**
   - Tải file `.json` hoặc dán trực tiếp chuỗi JSON từ ChatGPT/Notepad.
   - Nút tải file mẫu `.json` chuẩn hóa ngay trên giao diện.
2. **Quy trình Phê duyệt Đề thi:**
   - Giảng viên soạn đề $\rightarrow$ Gửi duyệt $\rightarrow$ Phòng Quản lý duyệt/yêu cầu sửa.
3. **Chống trùng lịch Giám thị:**
   - Hệ thống tự động phát hiện và ngăn chặn Khoa phân công một cán bộ vào 2 ca thi bị trùng thời gian trong cùng một ngày.
4. **Phòng thi Sinh viên bảo mật:**
   - Ẩn toàn bộ đáp án đúng trên Frontend để chống gian lận qua F12.
   - Xáo trộn ngẫu nhiên thứ tự câu hỏi và đáp án cho từng sinh viên.
   - Tự động lưu tiến trình (Autosave) theo từng lựa chọn.
   - Khóa điểm tuyệt đối cho đến khi Phòng Đào tạo bấm mở công bố.
