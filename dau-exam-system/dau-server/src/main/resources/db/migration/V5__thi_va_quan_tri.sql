-- V5: bổ sung cột / bảng cần khi cài đặt MOD-02-06 .. MOD-07 và dữ liệu mẫu cho phân công coi thi

-- MOD-02-07: ERD chưa có cột đánh dấu lịch thi đã công bố (ghi chú bảng 4.14)
ALTER TABLE lich_thi ADD COLUMN thoi_diem_cong_bo TIMESTAMP;

-- MOD-07-01: khóa bí mật TOTP của tài khoản bật xác thực 2 lớp
ALTER TABLE tai_khoan ADD COLUMN ma_bi_mat_2_lop VARCHAR(64);

-- MOD-07-04: phiên kết thúc khi đăng xuất / ngắt kết nối
ALTER TABLE phien_dang_nhap ADD COLUMN thoi_diem_ket_thuc TIMESTAMP;
ALTER TABLE phien_dang_nhap DROP CONSTRAINT phien_dang_nhap_trang_thai_check;
ALTER TABLE phien_dang_nhap ADD CONSTRAINT phien_dang_nhap_trang_thai_check
  CHECK (trang_thai IN ('Hoạt động', 'Bị khóa', 'Đã kết thúc'));

-- MOD-05-07: phản hồi đơn phúc khảo
ALTER TABLE don_phuc_khao ADD COLUMN phan_hoi TEXT;
ALTER TABLE don_phuc_khao ADD COLUMN thoi_diem_xu_ly TIMESTAMP;
ALTER TABLE don_phuc_khao ADD CONSTRAINT don_phuc_khao_trang_thai_check CHECK (trang_thai IN ('Đã gửi', 'Đã xử lý'));

-- MOD-03-02: lịch dạy của cán bộ coi thi (dùng để loại người trùng lịch)
CREATE TABLE lich_day (
  ma_lich_day SERIAL PRIMARY KEY,
  ma_can_bo_coi_thi INTEGER NOT NULL REFERENCES can_bo_coi_thi,
  ngay DATE NOT NULL,
  gio_bat_dau TIME NOT NULL,
  gio_ket_thuc TIME NOT NULL,
  noi_dung VARCHAR(150) NOT NULL,
  CHECK (gio_ket_thuc > gio_bat_dau)
);

-- Thêm 2 cán bộ coi thi khoa CNTT (mật khẩu 123456)
INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, email, vai_tro)
SELECT t.ten, '$2a$10$FNaX.OWWtNM/jPH8Zlurs.4NTMp1y.TC6bBcIqUOKT8jbr.R/0PRC', t.ten || '@dau.edu.vn', 'COI_THI'
FROM (VALUES ('coithi02'), ('coithi03')) AS t(ten);

INSERT INTO can_bo_coi_thi (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten)
SELECT t.ma_tai_khoan, k.ma_khoa, c.ma, c.ten
FROM (VALUES ('coithi02', 'CT02', 'Đỗ Minh Giang'), ('coithi03', 'CT03', 'Ngô Thị Hạnh')) AS c(dn, ma, ten)
JOIN tai_khoan t ON t.ten_dang_nhap = c.dn CROSS JOIN khoa k WHERE k.ky_hieu_khoa = 'CNTT';

-- coithi03 có lịch dạy cả ngày hôm nay nên phân công tự động sẽ loại người này
INSERT INTO lich_day (ma_can_bo_coi_thi, ngay, gio_bat_dau, gio_ket_thuc, noi_dung)
SELECT ma_can_bo_coi_thi, (NOW() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date, '00:00', '23:59', 'Dạy học phần CSDLNC lớp 23CT2 (cả ngày)'
FROM can_bo_coi_thi WHERE ma_so_can_bo = 'CT03';