package vn.edu.dau.exam.server.mod07_quantri.model;

import java.time.LocalDateTime;

/** Một dòng bảng tai_khoan. */
public record TaiKhoan(int maTaiKhoan, String tenDangNhap, String matKhauBam, String vaiTro,
                       String trangThai, int soLanSai, LocalDateTime khoaTamDen) {}