-- V1: tạo 42 bảng – Hệ thống thi trắc nghiệm DAU (theo mục 6.2 báo cáo)

-- Tài khoản
CREATE TABLE tai_khoan (
  ma_tai_khoan SERIAL PRIMARY KEY,
  ma_dot_import INTEGER,
  ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
  mat_khau_bam VARCHAR(100) NOT NULL,
  email VARCHAR(100) UNIQUE,
  vai_tro VARCHAR(20) NOT NULL CHECK (vai_tro IN ('GIANG_VIEN', 'KHAO_THI', 'KHOA', 'COI_THI', 'SINH_VIEN', 'DAO_TAO', 'ADMIN')),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Hoạt động' CHECK (trang_thai IN ('Hoạt động', 'Khóa')),
  bat_xac_thuc_2_lop BOOLEAN NOT NULL DEFAULT FALSE,
  so_lan_sai SMALLINT NOT NULL DEFAULT 0,
  khoa_tam_den TIMESTAMP
);

-- Giảng viên
CREATE TABLE giang_vien (
  ma_giang_vien SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_so_giang_vien VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL,
  hoc_ham_hoc_vi VARCHAR(50)
);

-- Học kỳ
CREATE TABLE hoc_ky (
  ma_hoc_ky SERIAL PRIMARY KEY,
  ten_hoc_ky VARCHAR(50) NOT NULL,
  nam_hoc VARCHAR(9) NOT NULL,
  ngay_bat_dau DATE NOT NULL,
  ngay_ket_thuc DATE NOT NULL
);

-- Học phần
CREATE TABLE hoc_phan (
  ma_hoc_phan SERIAL PRIMARY KEY,
  ky_hieu_hoc_phan VARCHAR(20) NOT NULL UNIQUE,
  ten_hoc_phan VARCHAR(150) NOT NULL,
  so_tin_chi SMALLINT NOT NULL CHECK (so_tin_chi > 0),
  nam_dua_vao_giang_day SMALLINT NOT NULL
);

-- Phân công giảng dạy
CREATE TABLE phan_cong_giang_day (
  ma_phan_cong SERIAL PRIMARY KEY,
  ma_giang_vien INTEGER NOT NULL REFERENCES giang_vien,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  ma_hoc_ky INTEGER NOT NULL REFERENCES hoc_ky,
  UNIQUE (ma_giang_vien, ma_hoc_phan, ma_hoc_ky)
);

-- Ngân hàng câu hỏi của giảng viên
CREATE TABLE ngan_hang_cau_hoi (
  ma_ngan_hang SERIAL PRIMARY KEY,
  ma_giang_vien INTEGER NOT NULL REFERENCES giang_vien,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  chi_tieu_so_cau INTEGER NOT NULL DEFAULT 0 CHECK (chi_tieu_so_cau >= 0),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Đang soạn' CHECK (trang_thai IN ('Đang soạn', 'Đã gửi')),
  thoi_diem_gui_kt TIMESTAMP,
  ngay_tao DATE NOT NULL DEFAULT CURRENT_DATE,
  UNIQUE (ma_giang_vien, ma_hoc_phan)
);

-- Chương
CREATE TABLE chuong (
  ma_chuong SERIAL PRIMARY KEY,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  so_chuong SMALLINT NOT NULL CHECK (so_chuong >= 0),
  ten_chuong VARCHAR(150) NOT NULL,
  UNIQUE (ma_hoc_phan, so_chuong)
);

-- Câu hỏi
CREATE TABLE cau_hoi (
  ma_cau_hoi SERIAL PRIMARY KEY,
  ma_ngan_hang INTEGER NOT NULL REFERENCES ngan_hang_cau_hoi,
  ma_chuong INTEGER NOT NULL REFERENCES chuong,
  noi_dung TEXT NOT NULL,
  loai_cau_hoi VARCHAR(20) NOT NULL DEFAULT 'Một đáp án' CHECK (loai_cau_hoi IN ('Một đáp án', 'Nhiều đáp án', 'Đúng/Sai', 'Điền khuyết')),
  anh_minh_hoa VARCHAR(255),
  muc_do VARCHAR(20) NOT NULL CHECK (muc_do IN ('Nhận biết', 'Thông hiểu', 'Vận dụng')),
  nam_bo_sung SMALLINT NOT NULL,
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Nháp' CHECK (trang_thai IN ('Nháp', 'Đã gửi', 'Ẩn')),
  thoi_diem_tao TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Phương án trả lời
CREATE TABLE phuong_an (
  ma_phuong_an SERIAL PRIMARY KEY,
  ma_cau_hoi INTEGER NOT NULL REFERENCES cau_hoi,
  ky_hieu CHAR(1) NOT NULL CHECK (ky_hieu IN ('A', 'B', 'C', 'D')),
  noi_dung TEXT NOT NULL,
  la_dap_an_dung BOOLEAN NOT NULL DEFAULT FALSE,
  UNIQUE (ma_cau_hoi, ky_hieu)
);

-- Cán bộ Phòng Khảo thí
CREATE TABLE can_bo_khao_thi (
  ma_can_bo_khao_thi SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_so_can_bo VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL,
  chuc_vu VARCHAR(50)
);

-- Lịch thi
CREATE TABLE lich_thi (
  ma_lich_thi SERIAL PRIMARY KEY,
  ma_hoc_ky INTEGER NOT NULL REFERENCES hoc_ky,
  ma_can_bo_kt_tao INTEGER NOT NULL REFERENCES can_bo_khao_thi,
  ten_lich_thi VARCHAR(150) NOT NULL,
  loai VARCHAR(20) NOT NULL CHECK (loai IN ('Giữa kỳ', 'Cuối kỳ', 'Thi lại')),
  tu_ngay DATE NOT NULL,
  den_ngay DATE NOT NULL
);

-- Đề thi
CREATE TABLE de_thi (
  ma_de_thi SERIAL PRIMARY KEY,
  ma_lich_thi INTEGER NOT NULL REFERENCES lich_thi,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  ma_can_bo_kt_tao INTEGER NOT NULL REFERENCES can_bo_khao_thi,
  cach_tao_de VARCHAR(20) NOT NULL DEFAULT 'Random' CHECK (cach_tao_de IN ('Random', 'GV duyệt')),
  so_cau INTEGER NOT NULL CHECK (so_cau >= 0),
  thoi_luong_phut SMALLINT NOT NULL CHECK (thoi_luong_phut > 0),
  ti_le_nhan_biet SMALLINT NOT NULL,
  ti_le_thong_hieu SMALLINT NOT NULL,
  ti_le_van_dung SMALLINT NOT NULL,
  CHECK (ti_le_nhan_biet + ti_le_thong_hieu + ti_le_van_dung = 100),
  UNIQUE (ma_lich_thi, ma_hoc_phan)
);

-- Ca thi
CREATE TABLE ca_thi (
  ma_ca_thi SERIAL PRIMARY KEY,
  ma_de_thi INTEGER NOT NULL REFERENCES de_thi,
  ngay_thi DATE NOT NULL,
  gio_bat_dau TIME NOT NULL,
  gio_ket_thuc TIME NOT NULL
);

-- Phòng thi
CREATE TABLE phong_thi (
  ma_phong SERIAL PRIMARY KEY,
  ten_phong VARCHAR(50) NOT NULL UNIQUE,
  toa_nha VARCHAR(50),
  suc_chua SMALLINT NOT NULL CHECK (suc_chua > 0)
);

-- Phòng thi của ca
CREATE TABLE phong_thi_ca (
  ma_phong_thi_cua_ca SERIAL PRIMARY KEY,
  ma_ca_thi INTEGER NOT NULL REFERENCES ca_thi,
  ma_phong INTEGER NOT NULL REFERENCES phong_thi,
  ma_code VARCHAR(10),
  thoi_diem_phat_ma TIMESTAMP,
  UNIQUE (ma_ca_thi, ma_phong)
);

-- Khoa
CREATE TABLE khoa (
  ma_khoa SERIAL PRIMARY KEY,
  ky_hieu_khoa VARCHAR(20) NOT NULL UNIQUE,
  ten_khoa VARCHAR(150) NOT NULL
);
-- Cán bộ coi thi
CREATE TABLE can_bo_coi_thi (
  ma_can_bo_coi_thi SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_khoa INTEGER NOT NULL REFERENCES khoa,
  ma_so_can_bo VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL
);

-- Cán bộ Khoa / Trưởng bộ môn
CREATE TABLE can_bo_khoa (
  ma_can_bo_khoa SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_khoa INTEGER NOT NULL REFERENCES khoa,
  ma_so_can_bo VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL,
  chuc_vu VARCHAR(50)
);

-- Yêu cầu cán bộ coi thi
CREATE TABLE yeu_cau_coi_thi (
  ma_yeu_cau SERIAL PRIMARY KEY,
  ma_lich_thi INTEGER NOT NULL REFERENCES lich_thi,
  ma_khoa INTEGER NOT NULL REFERENCES khoa,
  ma_can_bo_kt_gui INTEGER NOT NULL REFERENCES can_bo_khao_thi,
  ma_can_bo_khoa INTEGER REFERENCES can_bo_khoa,
  so_can_bo_moi_phong SMALLINT NOT NULL CHECK (so_can_bo_moi_phong >= 0),
  so_can_bo_con_thieu SMALLINT NOT NULL DEFAULT 0 CHECK (so_can_bo_con_thieu >= 0),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Chờ' CHECK (trang_thai IN ('Chờ', 'Đã gửi', 'Đã xác nhận', 'Cần sửa')),
  phan_hoi_cua_khao_thi TEXT,
  thoi_diem_kt_xac_nhan TIMESTAMP
);

-- Phân công coi thi
CREATE TABLE phan_cong_coi_thi (
  ma_phan_cong SERIAL PRIMARY KEY,
  ma_yeu_cau INTEGER NOT NULL REFERENCES yeu_cau_coi_thi,
  ma_phong_thi_cua_ca INTEGER NOT NULL REFERENCES phong_thi_ca,
  ma_can_bo_coi_thi INTEGER NOT NULL REFERENCES can_bo_coi_thi,
  cach_phan_cong VARCHAR(20) NOT NULL CHECK (cach_phan_cong IN ('Tự động', 'Thủ công')),
  ly_do_doi_can_bo TEXT,
  UNIQUE (ma_phong_thi_cua_ca, ma_can_bo_coi_thi)
);

-- Sinh viên / Học viên
CREATE TABLE sinh_vien (
  ma_sinh_vien SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_so_sinh_vien VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL,
  lop VARCHAR(20)
);

-- Đăng ký học phần
CREATE TABLE dang_ky_hoc_phan (
  ma_dang_ky SERIAL PRIMARY KEY,
  ma_sinh_vien INTEGER NOT NULL REFERENCES sinh_vien,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  ma_hoc_ky INTEGER NOT NULL REFERENCES hoc_ky,
  da_nop_hoc_phi BOOLEAN NOT NULL DEFAULT FALSE,
  so_buoi_vang SMALLINT NOT NULL DEFAULT 0 CHECK (so_buoi_vang >= 0),
  tong_so_buoi SMALLINT NOT NULL CHECK (tong_so_buoi > 0),
  diem_qua_trinh NUMERIC(4,2) CHECK (diem_qua_trinh BETWEEN 0 AND 10),
  UNIQUE (ma_sinh_vien, ma_hoc_phan, ma_hoc_ky)
);

-- Cán bộ Phòng Đào tạo
CREATE TABLE can_bo_dao_tao (
  ma_can_bo_dao_tao SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_so_can_bo VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL
);

-- Danh sách thi
CREATE TABLE danh_sach_thi (
  ma_danh_sach SERIAL PRIMARY KEY,
  ma_lich_thi INTEGER NOT NULL REFERENCES lich_thi,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  ma_can_bo_dt_xac_nhan INTEGER REFERENCES can_bo_dao_tao,
  thoi_diem_xet TIMESTAMP,
  thoi_diem_xac_nhan TIMESTAMP,
  thoi_diem_gui_kt TIMESTAMP,
  UNIQUE (ma_lich_thi, ma_hoc_phan)
);

-- Xét điều kiện dự thi
CREATE TABLE xet_dieu_kien (
  ma_xet_dieu_kien SERIAL PRIMARY KEY,
  ma_danh_sach INTEGER NOT NULL REFERENCES danh_sach_thi,
  ma_dang_ky INTEGER NOT NULL REFERENCES dang_ky_hoc_phan,
  ket_qua VARCHAR(10) NOT NULL CHECK (ket_qua IN ('Đủ', 'Không đủ')),
  ly_do_khong_du TEXT,
  dieu_chinh_ngoai_le BOOLEAN NOT NULL DEFAULT FALSE,
  ghi_chu_dieu_chinh TEXT,
  UNIQUE (ma_danh_sach, ma_dang_ky)
);

-- Thí sinh
CREATE TABLE thi_sinh (
  ma_thi_sinh SERIAL PRIMARY KEY,
  ma_phong_thi_cua_ca INTEGER NOT NULL REFERENCES phong_thi_ca,
  ma_xet_dieu_kien INTEGER NOT NULL REFERENCES xet_dieu_kien UNIQUE,
  so_bao_danh VARCHAR(10) NOT NULL,
  UNIQUE (ma_phong_thi_cua_ca, so_bao_danh)
);

-- Bài làm
CREATE TABLE bai_lam (
  ma_bai_lam SERIAL PRIMARY KEY,
  ma_thi_sinh INTEGER NOT NULL REFERENCES thi_sinh UNIQUE,
  thoi_diem_bat_dau TIMESTAMP NOT NULL DEFAULT NOW(),
  han_nop TIMESTAMP NOT NULL,
  thoi_diem_ket_thuc TIMESTAMP,
  cach_ket_thuc VARCHAR(20) CHECK (cach_ket_thuc IN ('Tự nộp', 'Hết giờ', 'Bị dừng')),
  diem NUMERIC(4,2) CHECK (diem BETWEEN 0 AND 10),
  thoi_diem_gui_diem TIMESTAMP
);

-- Chi tiết bài làm
CREATE TABLE chi_tiet_bai_lam (
  ma_chi_tiet SERIAL PRIMARY KEY,
  ma_bai_lam INTEGER NOT NULL REFERENCES bai_lam,
  ma_cau_hoi INTEGER NOT NULL REFERENCES cau_hoi,
  thu_tu_cau SMALLINT NOT NULL CHECK (thu_tu_cau >= 1),
  dap_an_da_chon VARCHAR(255),
  dung_sai BOOLEAN,
  UNIQUE (ma_bai_lam, thu_tu_cau)
);

-- Biên bản vi phạm
CREATE TABLE bien_ban_vi_pham (
  ma_bien_ban SERIAL PRIMARY KEY,
  ma_bai_lam INTEGER NOT NULL REFERENCES bai_lam UNIQUE,
  ma_can_bo_coi_thi INTEGER NOT NULL REFERENCES can_bo_coi_thi,
  noi_dung_vi_pham TEXT NOT NULL,
  thoi_diem_lap TIMESTAMP NOT NULL DEFAULT NOW(),
  thoi_diem_sinh_vien_ky TIMESTAMP,
  thoi_diem_gui_dt TIMESTAMP
);

-- Xử lý vi phạm
CREATE TABLE xu_ly_vi_pham (
  ma_xu_ly SERIAL PRIMARY KEY,
  ma_bien_ban INTEGER NOT NULL REFERENCES bien_ban_vi_pham UNIQUE,
  ma_can_bo_dt_xu_ly INTEGER NOT NULL REFERENCES can_bo_dao_tao,
  hinh_thuc VARCHAR(20) NOT NULL CHECK (hinh_thuc IN ('Hủy kết quả', 'Điểm 0', 'Kỷ luật')),
  thoi_diem_xu_ly TIMESTAMP NOT NULL DEFAULT NOW()
);
-- Kết quả học tập
CREATE TABLE ket_qua_hoc_tap (
  ma_ket_qua SERIAL PRIMARY KEY,
  ma_dang_ky INTEGER NOT NULL REFERENCES dang_ky_hoc_phan UNIQUE,
  ma_bai_lam INTEGER REFERENCES bai_lam UNIQUE,
  diem_thi NUMERIC(4,2) CHECK (diem_thi BETWEEN 0 AND 10),
  diem_tong_ket NUMERIC(4,2) CHECK (diem_tong_ket BETWEEN 0 AND 10),
  thoi_diem_cap_nhat TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Thông báo
CREATE TABLE thong_bao (
  ma_thong_bao SERIAL PRIMARY KEY,
  ma_tai_khoan_nhan INTEGER NOT NULL REFERENCES tai_khoan,
  tieu_de VARCHAR(200) NOT NULL,
  noi_dung TEXT NOT NULL,
  gui_email BOOLEAN NOT NULL DEFAULT FALSE,
  da_doc BOOLEAN NOT NULL DEFAULT FALSE,
  thoi_diem_gui TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Đơn phúc khảo
CREATE TABLE don_phuc_khao (
  ma_don SERIAL PRIMARY KEY,
  ma_sinh_vien INTEGER NOT NULL REFERENCES sinh_vien,
  ma_bai_lam INTEGER NOT NULL REFERENCES bai_lam,
  ly_do TEXT,
  thoi_diem_gui TIMESTAMP NOT NULL DEFAULT NOW(),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Đã gửi'
);

-- Lượt ôn tập
CREATE TABLE luot_on_tap (
  ma_luot_on_tap SERIAL PRIMARY KEY,
  ma_sinh_vien INTEGER NOT NULL REFERENCES sinh_vien,
  ma_hoc_phan INTEGER NOT NULL REFERENCES hoc_phan,
  so_cau SMALLINT NOT NULL CHECK (so_cau BETWEEN 1 AND 60),
  so_cau_dung INTEGER NOT NULL DEFAULT 0 CHECK (so_cau_dung >= 0),
  thoi_diem_bat_dau TIMESTAMP NOT NULL DEFAULT NOW(),
  thoi_diem_ket_thuc TIMESTAMP
);

-- Chi tiết ôn tập
CREATE TABLE chi_tiet_on_tap (
  ma_chi_tiet SERIAL PRIMARY KEY,
  ma_luot_on_tap INTEGER NOT NULL REFERENCES luot_on_tap,
  ma_cau_hoi INTEGER NOT NULL REFERENCES cau_hoi,
  thu_tu_cau SMALLINT NOT NULL CHECK (thu_tu_cau >= 1),
  dap_an_da_chon VARCHAR(255),
  dung_sai BOOLEAN,
  UNIQUE (ma_luot_on_tap, thu_tu_cau)
);

-- Quản trị viên
CREATE TABLE quan_tri_vien (
  ma_quan_tri_vien SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan UNIQUE,
  ma_so_can_bo VARCHAR(20) NOT NULL UNIQUE,
  ho_va_ten VARCHAR(150) NOT NULL
);

-- Đợt import tài khoản
CREATE TABLE dot_import (
  ma_dot_import SERIAL PRIMARY KEY,
  ma_hoc_ky INTEGER NOT NULL REFERENCES hoc_ky,
  ma_quan_tri_vien INTEGER NOT NULL REFERENCES quan_tri_vien,
  ten_file_excel VARCHAR(255) NOT NULL,
  so_dong INTEGER NOT NULL CHECK (so_dong >= 0),
  so_tao_thanh_cong INTEGER NOT NULL DEFAULT 0 CHECK (so_tao_thanh_cong >= 0),
  so_dong_loi INTEGER NOT NULL DEFAULT 0 CHECK (so_dong_loi >= 0),
  thoi_diem_import TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Phiên đăng nhập
CREATE TABLE phien_dang_nhap (
  ma_phien SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan,
  dia_chi_ip VARCHAR(45),
  thoi_diem_bat_dau TIMESTAMP NOT NULL DEFAULT NOW(),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Hoạt động' CHECK (trang_thai IN ('Hoạt động', 'Bị khóa'))
);

-- Nhật ký hệ thống
CREATE TABLE nhat_ky (
  ma_nhat_ky SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan,
  hanh_dong VARCHAR(100) NOT NULL,
  dia_chi_ip VARCHAR(45),
  chi_tiet TEXT,
  thoi_diem TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Cảnh báo bất thường
CREATE TABLE canh_bao (
  ma_canh_bao SERIAL PRIMARY KEY,
  ma_tai_khoan INTEGER NOT NULL REFERENCES tai_khoan,
  ma_quan_tri_vien INTEGER REFERENCES quan_tri_vien,
  loai VARCHAR(30) NOT NULL CHECK (loai IN ('Sai mật khẩu nhiều lần', 'IP lạ')),
  thoi_diem_phat_hien TIMESTAMP NOT NULL DEFAULT NOW(),
  cach_xu_ly VARCHAR(20) CHECK (cach_xu_ly IN ('Khóa tài khoản', 'Khóa phiên')),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'Mới' CHECK (trang_thai IN ('Mới', 'Đã xử lý'))
);

-- Bản sao lưu
CREATE TABLE ban_sao_luu (
  ma_ban_sao_luu SERIAL PRIMARY KEY,
  ma_quan_tri_vien INTEGER REFERENCES quan_tri_vien,
  ten_file VARCHAR(255) NOT NULL,
  dung_luong BIGINT,
  thoi_diem_sao_luu TIMESTAMP NOT NULL DEFAULT NOW(),
  ket_qua_kiem_tra VARCHAR(20) CHECK (ket_qua_kiem_tra IN ('Hợp lệ', 'Lỗi'))
);

-- Phục hồi dữ liệu
CREATE TABLE phuc_hoi (
  ma_phuc_hoi SERIAL PRIMARY KEY,
  ma_ban_sao_luu INTEGER NOT NULL REFERENCES ban_sao_luu,
  ma_quan_tri_vien INTEGER NOT NULL REFERENCES quan_tri_vien,
  su_co TEXT NOT NULL,
  thoi_diem_phuc_hoi TIMESTAMP NOT NULL DEFAULT NOW(),
  ket_qua VARCHAR(255)
);

-- Quan hệ vòng tai_khoan → dot_import → quan_tri_vien → tai_khoan: thêm khóa ngoại sau cùng
ALTER TABLE tai_khoan ADD FOREIGN KEY (ma_dot_import) REFERENCES dot_import;