-- V4: 20 câu hỏi cũ tiếp theo của học phần Lập trình mạng (chương 3-5).

CREATE TEMP TABLE tmp_cau (stt SERIAL, chuong INT, muc VARCHAR(20), nd TEXT, a TEXT, b TEXT, c TEXT, d TEXT, dung CHAR(1));
INSERT INTO tmp_cau (chuong, muc, nd, a, b, c, d, dung) VALUES
  (3, 'Thông hiểu', 'Vì sao cần gọi flush() sau khi ghi qua BufferedWriter vào socket?', 'Để đóng socket', 'Để đẩy dữ liệu trong bộ đệm đi ngay', 'Để mã hóa dữ liệu', 'Để chờ phản hồi', 'B'),
  (3, 'Vận dụng', 'Quy ước mỗi thông điệp JSON nằm trên một dòng giải quyết vấn đề gì?', 'Mã hóa dữ liệu', 'Xác định ranh giới thông điệp trên luồng byte của TCP', 'Nén dữ liệu', 'Chọn cổng kết nối', 'B'),
  (3, 'Vận dụng', 'Server cần phục vụ 300 sinh viên thi cùng lúc qua TCP. Cách làm phù hợp là?', 'Xử lý lần lượt từng client trong một luồng', 'Mỗi client một luồng (hoặc luồng ảo) riêng', 'Mở 300 cổng khác nhau', 'Dùng UDP broadcast', 'B'),
  (3, 'Nhận biết', 'Lớp nào trong Java dùng làm client kết nối tới server TCP?', 'ServerSocket', 'Socket', 'DatagramPacket', 'HttpServer', 'B'),
  (4, 'Nhận biết', 'Lớp nào dùng để gửi và nhận gói tin UDP trong Java?', 'Socket', 'DatagramSocket', 'ServerSocket', 'MulticastGroup', 'B'),
  (4, 'Nhận biết', 'Đơn vị dữ liệu gửi qua UDP trong Java là?', 'DatagramPacket', 'Stream', 'Frame', 'Segment', 'A'),
  (4, 'Thông hiểu', 'UDP phù hợp với loại ứng dụng nào?', 'Truyền file cần chính xác tuyệt đối', 'Gọi video, game trực tuyến chấp nhận mất gói', 'Giao dịch ngân hàng', 'Gửi email', 'B'),
  (4, 'Thông hiểu', 'Gói tin UDP có thể gặp vấn đề nào?', 'Không bao giờ bị mất', 'Mất gói, trùng gói, sai thứ tự', 'Luôn đến đúng thứ tự', 'Phải bắt tay trước khi gửi', 'B'),
  (4, 'Vận dụng', 'Muốn tìm server trong mạng LAN khi chưa biết IP, có thể dùng cách nào?', 'Gửi gói UDP broadcast', 'Kết nối TCP tới 0.0.0.0', 'Gọi accept() ở client', 'Gửi email cho server', 'A'),
  (4, 'Nhận biết', 'Dữ liệu tối đa trong một gói UDP qua IPv4 xấp xỉ bao nhiêu?', '1500 byte', '65 507 byte', '1 MB', '512 byte', 'B'),
  (4, 'Thông hiểu', 'Vì sao hệ thống thi trắc nghiệm chọn TCP thay vì UDP?', 'TCP luôn nhanh hơn UDP', 'Đáp án của sinh viên không được mất hay sai thứ tự', 'UDP không chạy được trên Java', 'TCP không cần cổng', 'B'),
  (4, 'Vận dụng', 'Gửi 3 gói UDP liên tiếp A, B, C. Phía nhận có thể nhận được gì?', 'Chỉ đúng thứ tự A, B, C', 'Có thể là C, A và thiếu B', 'Luôn nhận đủ 3 gói', 'Không bao giờ nhận được gói nào', 'B'),
  (5, 'Nhận biết', 'Từ khóa nào trong Java dùng để đồng bộ hóa truy cập giữa các luồng?', 'static', 'transient', 'synchronized', 'final', 'C'),
  (5, 'Nhận biết', 'Mật khẩu người dùng nên lưu trong CSDL dưới dạng nào?', 'Văn bản thường', 'Mã hóa Base64', 'Băm một chiều có salt (như bcrypt)', 'Mã hóa Caesar', 'C'),
  (5, 'Thông hiểu', 'Vì sao không gửi đáp án đúng cho máy sinh viên khi đang làm bài?', 'Để giảm dung lượng', 'Để sinh viên không đọc được đáp án qua dữ liệu mạng', 'Vì JSON không có kiểu boolean', 'Để server chạy nhanh hơn', 'B'),
  (5, 'Thông hiểu', 'Dùng PreparedStatement thay vì nối chuỗi SQL giúp chống tấn công nào?', 'DDoS', 'SQL Injection', 'Phishing', 'Nghe lén', 'B'),
  (5, 'Thông hiểu', 'Luồng ảo (virtual thread) của Java 21 có lợi gì cho server TCP?', 'Tạo được rất nhiều luồng với chi phí thấp', 'Tự mã hóa dữ liệu', 'Không cần socket', 'Thay thế cơ sở dữ liệu', 'A'),
  (5, 'Vận dụng', 'Hai luồng cùng ghi vào một socket mà không đồng bộ có thể gây ra điều gì?', 'Dữ liệu của hai thông điệp bị chen lẫn nhau', 'Socket tự đóng', 'Tăng tốc độ gửi', 'Không ảnh hưởng gì', 'A'),
  (5, 'Vận dụng', 'Một tài khoản bị nhập sai mật khẩu 5 lần liên tiếp. Hệ thống nên làm gì?', 'Xóa tài khoản', 'Khóa tạm và tạo cảnh báo cho Admin', 'Bỏ qua', 'Gửi mật khẩu qua email', 'B'),
  (5, 'Nhận biết', 'Đồng hồ làm bài thi nên lấy theo giờ ở đâu?', 'Giờ máy sinh viên', 'Giờ server', 'Giờ máy cán bộ coi thi', 'Giờ điện thoại', 'B');

INSERT INTO cau_hoi (ma_ngan_hang, ma_chuong, noi_dung, muc_do, nam_bo_sung, trang_thai, thoi_diem_tao)
SELECT n.ma_ngan_hang, ch.ma_chuong, t.nd, t.muc, 2025, 'Đã gửi', '2025-11-20 08:00'
FROM tmp_cau t
JOIN hoc_phan h ON h.ky_hieu_hoc_phan = 'LTM'
JOIN chuong ch ON ch.ma_hoc_phan = h.ma_hoc_phan AND ch.so_chuong = t.chuong
JOIN ngan_hang_cau_hoi n ON n.ma_hoc_phan = h.ma_hoc_phan
ORDER BY t.stt;

INSERT INTO phuong_an (ma_cau_hoi, ky_hieu, noi_dung, la_dap_an_dung)
SELECT q.ma_cau_hoi, p.k, p.nd, p.k = t.dung
FROM tmp_cau t JOIN cau_hoi q ON q.noi_dung = t.nd
CROSS JOIN LATERAL (VALUES ('A', t.a), ('B', t.b), ('C', t.c), ('D', t.d)) AS p(k, nd);

DROP TABLE tmp_cau;