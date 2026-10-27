# ĐẶC TẢ YÊU CẦU HỆ THỐNG THI TRẮC NGHIỆM TRỰC TUYẾN
## TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG (DAU)

---

## 1. TỔNG QUAN HỆ THỐNG
Hệ thống Quản lý và Tổ chức thi trắc nghiệm trực tuyến cho Trường Đại học Kiến trúc Đà Nẵng (DAU) phục vụ toàn diện vòng đời của một kỳ thi: từ khâu giảng viên xây dựng ngân hàng câu hỏi, tạo đề, phòng Quản lý thẩm định và đối chiếu ma trận đề, phòng Khảo thí lập lịch và bố trí phòng thi, khoa phân công cán bộ coi thi, giám sát kiểm tra thí sinh, sinh viên làm bài và nộp bài, cho đến phòng Đào tạo chấm thi, công bố điểm và giải quyết phúc khảo.

### Thông tin chung:
- **Đơn vị chủ quản**: Trường Đại học Kiến trúc Đà Nẵng (DAU).
- **Múi giờ nghiệp vụ**: Asia/Ho_Chi_Minh (GMT+7).
- **Ngôn ngữ hiển thị**: Tiếng Việt.
- **Định dạng ngày giờ**: DD/MM/YYYY, HH:mm.

---

## 2. CÁC NHÓM NGƯỜI DÙNG VÀ YÊU CẦU NGHIỆP VỤ

### 2.1. Giảng viên (LECTURER)
1. Quản lý ngân hàng câu hỏi thuộc môn học được phân công.
2. Thêm mới, chỉnh sửa, xóa mềm câu hỏi.
3. Phân loại câu hỏi theo Môn học, Chương/Chủ đề, Độ khó (Nhận biết, Thông hiểu, Vận dụng, Vận dụng cao).
4. Thiết lập đáp án đúng, điểm số, hình ảnh đính kèm (hỗ trợ đặc thù hình vẽ, bản vẽ kiến trúc).
5. Tạo đề thi nháp từ ngân hàng câu hỏi hoặc theo ma trận đề.
6. Xem trước đề thi, lưu nháp và nộp đề cho Phòng Quản lý thẩm định.
7. Theo dõi trạng thái đề thi (Nháp -> Đã nộp -> Cần chỉnh sửa -> Đã duyệt).

### 2.2. Phòng Quản lý (EXAM_MANAGEMENT)
1. Tiếp nhận đề thi do Giảng viên nộp lên.
2. Thẩm định cấu trúc, nội dung và đáp án đề thi.
3. Chuẩn hóa định dạng và đối chiếu ma trận đề thi (số câu theo chương, tỷ lệ độ khó).
4. Phê duyệt đề thi hoặc trả lại đề kèm ghi chú lý do chi tiết.
5. Quản lý kho đề thi chính thức đã duyệt, chuyển giao cho Phòng Khảo thí sử dụng.

### 2.3. Phòng Khảo thí (EXAM_OFFICE)
1. Tạo kỳ thi, đợt thi, năm học và học kỳ.
2. Tạo ca thi (môn thi, ngày thi, giờ bắt đầu, giờ kết thúc, thời lượng).
3. Quản lý danh mục phòng thi và sức chứa từng phòng.
4. Bố trí phòng thi cho ca thi, kiểm tra phát hiện trùng lịch phòng và vượt sức chứa.
5. Gắn đề thi chính thức đã được duyệt vào ca thi / phòng thi.
6. Gửi yêu cầu phân công giám thị tới các Khoa chuyên môn.
7. Theo dõi tiến độ tổ chức thi toàn trường, cảnh báo ca thi chưa có phòng hoặc thiếu giám thị.

### 2.4. Khoa chuyên môn (FACULTY)
1. Tiếp nhận yêu cầu phân công cán bộ coi thi từ Phòng Khảo thí.
2. Xem danh sách giảng viên trực thuộc khoa và lịch bận của từng người.
3. Phân công giảng viên coi thi vào các ca thi, phòng thi tương ứng.
4. Kiểm tra và ngăn chặn phân công trùng ca thi cho cùng một giảng viên.
5. Xác nhận danh sách phân công gửi lại Phòng Khảo thí.

### 2.5. Giám sát phòng thi (EXAM_SUPERVISOR / PROCTOR)
1. Xem danh sách các ca thi và phòng thi được phân công giám sát.
2. Xem danh sách thí sinh trong phòng thi được chỉ định.
3. Xác minh danh tính thí sinh qua Mã số sinh viên (MSSV) hoặc thẻ sinh viên.
4. Điểm danh: xác nhận Có mặt / Vắng mặt / Đủ điều kiện vào thi.
5. Theo dõi trạng thái làm bài thời gian thực của thí sinh trong phòng.
6. Ghi nhận vi phạm quy chế thi (nhắc nhở, khiển trách, lập biên bản, đình chỉ).
7. Lập biên bản sự cố phòng thi và gửi báo cáo về Phòng Khảo thí.

### 2.6. Sinh viên (STUDENT)
1. Đăng nhập tài khoản trường cấp, xem thông tin cá nhân và lịch thi.
2. Xem danh sách môn thi, ngày giờ thi, phòng thi và trạng thái đủ điều kiện.
3. Đọc quy định, hướng dẫn thi trước khi bắt đầu.
4. Vào phòng thi trực tuyến khi đến giờ thi được phép.
5. Nhận đề thi, đồng hồ đếm ngược đồng bộ với server.
6. Làm bài trắc nghiệm: Chọn đáp án với hiệu ứng trực quan, chuyển câu, đánh dấu xem lại.
7. Lưới theo dõi trạng thái tất cả câu hỏi (Đã làm, Chưa làm, Đánh dấu).
8. Tự động lưu bài làm và tự động nộp bài khi hết thời gian.
9. Nộp bài chủ động kèm hộp thoại xác nhận tổng số câu đã hoàn thành.
10. Xem kết quả điểm số sau khi Phòng Đào tạo chính thức công bố.
11. Gửi đơn khiếu nại / phúc khảo khi có thắc mắc về điểm thi.

### 2.7. Phòng Đào tạo (TRAINING_OFFICE)
1. Tiếp nhận kết quả thi sau khi ca thi kết thúc.
2. Quản lý hệ thống chấm tự động và xử lý các trường hợp bất thường.
3. Thống kê điểm trung bình, phổ điểm, tỷ lệ đạt/không đạt theo lớp, khoa, môn học.
4. Chuẩn bị và thực hiện công bố điểm chính thức cho toàn thể sinh viên.
5. Tiếp nhận, điều phối và xử lý đơn xin phúc khảo điểm thi.
6. Ghi nhận lịch sử điều chỉnh điểm có lưu vết kiểm toán (Audit Trail).

### 2.8. Quản trị hệ thống (ADMIN)
1. Quản trị tài khoản người dùng, phân quyền RBAC cho 8 nhóm đối tượng.
2. Khóa / mở khóa tài khoản, kích hoạt 2FA.
3. Quản lý cơ cấu tổ chức: Khoa, Ngành, Lớp sinh viên, Môn học, Phòng học.
4. Giám sát nhật ký hoạt động (Audit Logs) và nhật ký đăng nhập.
5. Quản lý sao lưu (Backup) và phục hồi dữ liệu hệ thống.
