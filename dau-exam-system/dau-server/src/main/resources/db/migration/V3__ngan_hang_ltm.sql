-- V3: chương và 40 câu hỏi cũ (năm 2025, đã gửi) của học phần Lập trình mạng, giảng viên gv01.
-- Học phần LTM là học phần cũ: chỉ tiêu năm nay = 10% của 40 = 4 câu. Học phần CSDLNC là học phần mới (60 câu).

INSERT INTO chuong (ma_hoc_phan, so_chuong, ten_chuong)
SELECT h.ma_hoc_phan, c.so, c.ten FROM hoc_phan h,
  (VALUES (1, 'Tổng quan mạng máy tính'), (2, 'Mô hình TCP/IP và socket'), (3, 'Lập trình TCP'),
          (4, 'Lập trình UDP'), (5, 'Đa luồng và bảo mật ứng dụng mạng')) AS c(so, ten)
WHERE h.ky_hieu_hoc_phan = 'LTM';

INSERT INTO ngan_hang_cau_hoi (ma_giang_vien, ma_hoc_phan, chi_tieu_so_cau, trang_thai, thoi_diem_gui_kt, ngay_tao)
SELECT g.ma_giang_vien, h.ma_hoc_phan, 60, 'Đã gửi', '2025-12-01 09:00', '2025-09-01'
FROM giang_vien g, hoc_phan h WHERE g.ma_so_giang_vien = 'GV01' AND h.ky_hieu_hoc_phan = 'LTM';

CREATE TEMP TABLE tmp_cau (stt SERIAL, chuong INT, muc VARCHAR(20), nd TEXT, a TEXT, b TEXT, c TEXT, d TEXT, dung CHAR(1));
INSERT INTO tmp_cau (chuong, muc, nd, a, b, c, d, dung) VALUES
  (1, 'Nhận biết', 'Mô hình OSI có bao nhiêu tầng?', '5', '7', '4', '6', 'B'),
  (1, 'Nhận biết', 'Thiết bị nào hoạt động ở tầng Mạng (Network) của mô hình OSI?', 'Hub', 'Switch lớp 2', 'Router', 'Repeater', 'C'),
  (1, 'Nhận biết', 'Địa chỉ IPv4 có độ dài bao nhiêu bit?', '32', '64', '128', '48', 'A'),
  (1, 'Thông hiểu', 'Địa chỉ 127.0.0.1 dùng để làm gì?', 'Địa chỉ broadcast của mạng', 'Địa chỉ loopback trỏ về chính máy đang chạy', 'Địa chỉ của gateway mặc định', 'Địa chỉ của DNS server', 'B'),
  (1, 'Thông hiểu', 'Mạng 192.168.1.0/24 có tối đa bao nhiêu địa chỉ host dùng được?', '256', '255', '254', '252', 'C'),
  (1, 'Nhận biết', 'Giao thức nào phân giải tên miền thành địa chỉ IP?', 'DHCP', 'DNS', 'ARP', 'ICMP', 'B'),
  (1, 'Thông hiểu', 'Lệnh ping sử dụng giao thức nào?', 'TCP', 'UDP', 'ICMP', 'HTTP', 'C'),
  (1, 'Vận dụng', 'Máy có địa chỉ 10.0.5.20/16 thuộc mạng nào?', '10.0.0.0', '10.0.5.0', '10.5.0.0', '10.0.5.20', 'A'),
  (2, 'Nhận biết', 'Socket được xác định bởi cặp thông tin nào?', 'Địa chỉ MAC và cổng', 'Địa chỉ IP và số cổng', 'Tên miền và địa chỉ MAC', 'Giao thức và tên máy', 'B'),
  (2, 'Nhận biết', 'Số cổng (port) là số nguyên không dấu bao nhiêu bit?', '8', '16', '32', '64', 'B'),
  (2, 'Nhận biết', 'Cổng mặc định của giao thức HTTP là?', '21', '25', '80', '443', 'C'),
  (2, 'Thông hiểu', 'Điểm khác nhau chính giữa TCP và UDP là?', 'TCP hướng kết nối, tin cậy và giữ thứ tự; UDP thì không', 'UDP có kiểm soát tắc nghẽn nên nhanh hơn', 'TCP không cần bắt tay', 'UDP đảm bảo gói đến đúng thứ tự', 'A'),
  (2, 'Thông hiểu', 'Bắt tay ba bước (three-way handshake) của TCP gồm các gói nào?', 'SYN, ACK, FIN', 'SYN, SYN-ACK, ACK', 'ACK, SYN, RST', 'SYN, FIN, ACK', 'B'),
  (2, 'Nhận biết', 'Trong Java, lớp nào biểu diễn một địa chỉ IP?', 'URL', 'InetAddress', 'SocketAddress', 'NetworkInterface', 'B'),
  (2, 'Thông hiểu', 'Các cổng từ 0 đến 1023 được gọi là gì?', 'Cổng động', 'Cổng đăng ký', 'Cổng phổ biến (well-known)', 'Cổng riêng tư', 'C'),
  (2, 'Vận dụng', 'Server chạy trên cloud chỉ mở cổng TCP 5000. Client cần biết gì để kết nối?', 'Địa chỉ MAC của server', 'Địa chỉ IP hoặc tên miền của server và cổng 5000', 'Tài khoản hệ điều hành của server', 'Mật khẩu cơ sở dữ liệu', 'B'),
  (3, 'Nhận biết', 'Phía server trong Java dùng lớp nào để chờ kết nối TCP?', 'Socket', 'ServerSocket', 'DatagramSocket', 'URLConnection', 'B'),
  (3, 'Nhận biết', 'Phương thức nào của ServerSocket chờ và nhận một kết nối từ client?', 'listen()', 'connect()', 'accept()', 'bind()', 'C'),
  (3, 'Thông hiểu', 'Phương thức accept() có đặc điểm gì?', 'Trả về ngay kể cả khi chưa có client', 'Chặn cho tới khi có client kết nối', 'Gửi dữ liệu cho client', 'Đóng cổng đang lắng nghe', 'B'),
  (3, 'Thông hiểu', 'Khi đọc theo dòng từ socket, readLine() trả về null nghĩa là gì?', 'Dòng rỗng', 'Phía bên kia đã đóng kết nối', 'Hết thời gian chờ', 'Dữ liệu sai định dạng', 'B');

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