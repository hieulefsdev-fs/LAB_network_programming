package vn.edu.dau.exam.server.mod07_quantri.dao;

import vn.edu.dau.exam.server.mod07_quantri.model.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

/** Truy vấn bảng tai_khoan và các bảng nhật ký liên quan đến đăng nhập. */
public class TaiKhoanDao {
    /** Bảng hồ sơ của từng vai trò (tên bảng cố định, không lấy từ người dùng). */
    private static final Map<String, String> BANG_HO_SO = Map.of(
            "ADMIN", "quan_tri_vien",
            "GIANG_VIEN", "giang_vien",
            "KHAO_THI", "can_bo_khao_thi",
            "KHOA", "can_bo_khoa",
            "COI_THI", "can_bo_coi_thi",
            "DAO_TAO", "can_bo_dao_tao",
            "SINH_VIEN", "sinh_vien");

    public TaiKhoan timTheoTen(Connection c, String ten) throws SQLException {
        String sql = "SELECT ma_tai_khoan, ten_dang_nhap, mat_khau_bam, vai_tro, trang_thai, so_lan_sai, khoa_tam_den "
                + "FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Timestamp k = rs.getTimestamp(7);
                return new TaiKhoan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getInt(6), k == null ? null : k.toLocalDateTime());
            }
        }
    }

    public void capNhatSai(Connection c, int maTk, int soLanSai, LocalDateTime khoaTamDen) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE tai_khoan SET so_lan_sai = ?, khoa_tam_den = ? WHERE ma_tai_khoan = ?")) {
            ps.setInt(1, soLanSai);
            ps.setTimestamp(2, khoaTamDen == null ? null : Timestamp.valueOf(khoaTamDen));
            ps.setInt(3, maTk);
            ps.executeUpdate();
        }
    }

    public String layHoTen(Connection c, int maTk, String vaiTro) throws SQLException {
        String bang = BANG_HO_SO.get(vaiTro);
        if (bang == null) return null;
        try (PreparedStatement ps = c.prepareStatement("SELECT ho_va_ten FROM " + bang + " WHERE ma_tai_khoan = ?")) {
            ps.setInt(1, maTk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** Tạo phiên đăng nhập, trả về mã phiên. */
    public int ghiPhien(Connection c, int maTk, String ip) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO phien_dang_nhap (ma_tai_khoan, dia_chi_ip) VALUES (?, ?) RETURNING ma_phien")) {
            ps.setInt(1, maTk);
            ps.setString(2, ip);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void ghiNhatKy(Connection c, int maTk, String hanhDong, String ip, String chiTiet) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO nhat_ky (ma_tai_khoan, hanh_dong, dia_chi_ip, chi_tiet) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, maTk);
            ps.setString(2, hanhDong);
            ps.setString(3, ip);
            ps.setString(4, chiTiet);
            ps.executeUpdate();
        }
    }

    public void taoCanhBao(Connection c, int maTk, String loai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO canh_bao (ma_tai_khoan, loai) VALUES (?, ?)")) {
            ps.setInt(1, maTk);
            ps.setString(2, loai);
            ps.executeUpdate();
        }
    }
}