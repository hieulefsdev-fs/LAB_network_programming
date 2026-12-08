-- V2: dữ liệu mẫu để chạy thử. Mật khẩu mọi tài khoản: 123456 (băm bcrypt)

INSERT INTO hoc_ky (ten_hoc_ky, nam_hoc, ngay_bat_dau, ngay_ket_thuc)
VALUES ('Học kỳ 1', '2026-2027', '2026-08-15', '2027-01-15');

INSERT INTO khoa (ky_hieu_khoa, ten_khoa) VALUES ('CNTT', 'Khoa Công nghệ thông tin');

INSERT INTO hoc_phan (ky_hieu_hoc_phan, ten_hoc_phan, so_tin_chi, nam_dua_vao_giang_day) VALUES
  ('LTM', 'Lập trình mạng', 3, 2020),
  ('CSDLNC', 'Cơ sở dữ liệu nâng cao', 3, 2026);

INSERT INTO phong_thi (ten_phong, toa_nha, suc_chua) VALUES
  ('A101', 'Nhà A', 40),
  ('A102', 'Nhà A', 40);

INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, email, vai_tro)
SELECT t.ten, '$2a$10$FNaX.OWWtNM/jPH8Zlurs.4NTMp1y.TC6bBcIqUOKT8jbr.R/0PRC', t.ten || '@dau.edu.vn', t.vai_tro
FROM (VALUES
  ('admin',    'ADMIN'),
  ('gv01',     'GIANG_VIEN'),
  ('kt01',     'KHAO_THI'),
  ('khoa01',   'KHOA'),
  ('coithi01', 'COI_THI'),
  ('dt01',     'DAO_TAO'),
  ('sv01',     'SINH_VIEN'),
  ('sv02',     'SINH_VIEN'),
  ('sv03',     'SINH_VIEN')) AS t(ten, vai_tro);

INSERT INTO quan_tri_vien (ma_tai_khoan, ma_so_can_bo, ho_va_ten)
SELECT ma_tai_khoan, 'QTV01', 'Quản trị hệ thống' FROM tai_khoan WHERE ten_dang_nhap = 'admin';

INSERT INTO giang_vien (ma_tai_khoan, ma_so_giang_vien, ho_va_ten, hoc_ham_hoc_vi)
SELECT ma_tai_khoan, 'GV01', 'Nguyễn Văn An', 'ThS.' FROM tai_khoan WHERE ten_dang_nhap = 'gv01';

INSERT INTO can_bo_khao_thi (ma_tai_khoan, ma_so_can_bo, ho_va_ten, chuc_vu)
SELECT ma_tai_khoan, 'KT01', 'Trần Thị Bình', 'Chuyên viên' FROM tai_khoan WHERE ten_dang_nhap = 'kt01';

INSERT INTO can_bo_khoa (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten, chuc_vu)
SELECT t.ma_tai_khoan, k.ma_khoa, 'KH01', 'Lê Văn Cường', 'Trưởng bộ môn'
FROM tai_khoan t, khoa k WHERE t.ten_dang_nhap = 'khoa01' AND k.ky_hieu_khoa = 'CNTT';

INSERT INTO can_bo_coi_thi (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten)
SELECT t.ma_tai_khoan, k.ma_khoa, 'CT01', 'Phạm Thị Dung'
FROM tai_khoan t, khoa k WHERE t.ten_dang_nhap = 'coithi01' AND k.ky_hieu_khoa = 'CNTT';

INSERT INTO can_bo_dao_tao (ma_tai_khoan, ma_so_can_bo, ho_va_ten)
SELECT ma_tai_khoan, 'DT01', 'Hoàng Văn Em' FROM tai_khoan WHERE ten_dang_nhap = 'dt01';

INSERT INTO sinh_vien (ma_tai_khoan, ma_so_sinh_vien, ho_va_ten, lop)
SELECT t.ma_tai_khoan, s.mssv, s.ten, '23CT1'
FROM (VALUES ('sv01', '2351220001', 'Trần Minh Quân'),
             ('sv02', '2351220002', 'Lê Thu Hà'),
             ('sv03', '2351220003', 'Võ Quốc Huy')) AS s(dn, mssv, ten)
JOIN tai_khoan t ON t.ten_dang_nhap = s.dn;

-- Giảng viên gv01 dạy cả 2 học phần trong học kỳ 1
INSERT INTO phan_cong_giang_day (ma_giang_vien, ma_hoc_phan, ma_hoc_ky)
SELECT g.ma_giang_vien, h.ma_hoc_phan, k.ma_hoc_ky
FROM giang_vien g, hoc_phan h, hoc_ky k WHERE g.ma_so_giang_vien = 'GV01';

-- Đăng ký học phần Lập trình mạng: sv01 đủ điều kiện, sv02 chưa nộp học phí, sv03 vắng quá 20%
INSERT INTO dang_ky_hoc_phan (ma_sinh_vien, ma_hoc_phan, ma_hoc_ky, da_nop_hoc_phi, so_buoi_vang, tong_so_buoi, diem_qua_trinh)
SELECT sv.ma_sinh_vien, h.ma_hoc_phan, k.ma_hoc_ky, d.hp, d.vang, 15, d.qt
FROM (VALUES ('2351220001', TRUE, 1, 7.5),
             ('2351220002', FALSE, 0, 8.0),
             ('2351220003', TRUE, 4, 6.0)) AS d(mssv, hp, vang, qt)
JOIN sinh_vien sv ON sv.ma_so_sinh_vien = d.mssv
CROSS JOIN hoc_phan h CROSS JOIN hoc_ky k
WHERE h.ky_hieu_hoc_phan = 'LTM';