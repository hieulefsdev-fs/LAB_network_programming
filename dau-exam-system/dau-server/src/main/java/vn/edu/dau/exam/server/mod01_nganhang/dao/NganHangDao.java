package vn.edu.dau.exam.server.mod01_nganhang.dao;

import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;

import vn.edu.dau.exam.server.db.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn học kỳ, phân công, ngan_hang_cau_hoi, chuong. */
public class NganHangDao {
    public record NganHang(int id, int maGiangVien, int maHocPhan, String trangThai, Timestamp thoiDiemGui) {}

    public Integer hocKyHienTai(Connection c) throws SQLException {
        Integer hk = Sql.so(c, "SELECT ma_hoc_ky FROM hoc_ky WHERE CURRENT_DATE BETWEEN ngay_bat_dau AND ngay_ket_thuc "
                + "ORDER BY ngay_bat_dau DESC LIMIT 1");
        return hk != null ? hk : Sql.so(c, "SELECT ma_hoc_ky FROM hoc_ky ORDER BY ngay_bat_dau DESC LIMIT 1");
    }

    public Integer maGiangVien(Connection c, int maTk) throws SQLException {
        return Sql.so(c, "SELECT ma_giang_vien FROM giang_vien WHERE ma_tai_khoan = ?", maTk);
    }

    public List<HocPhan> hocPhanPhanCong(Connection c, int gv, int hk) throws SQLException {
        List<HocPhan> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT h.ma_hoc_phan, h.ky_hieu_hoc_phan, h.ten_hoc_phan, h.so_tin_chi, "
                + "k.ten_hoc_ky || ' ' || k.nam_hoc FROM phan_cong_giang_day p JOIN hoc_phan h USING (ma_hoc_phan) "
                + "JOIN hoc_ky k USING (ma_hoc_ky) WHERE p.ma_giang_vien = ? AND p.ma_hoc_ky = ? ORDER BY h.ky_hieu_hoc_phan", gv, hk);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new HocPhan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5)));
        }
        return ds;
    }

    public boolean duocPhanCong(Connection c, int gv, int hp, int hk) throws SQLException {
        return Sql.so(c, "SELECT 1 FROM phan_cong_giang_day WHERE ma_giang_vien = ? AND ma_hoc_phan = ? AND ma_hoc_ky = ?",
                gv, hp, hk) != null;
    }

    public String tenHocPhan(Connection c, int hp) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT ky_hieu_hoc_phan || ' - ' || ten_hoc_phan FROM hoc_phan WHERE ma_hoc_phan = ?", hp);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "";
        }
    }

    public int layHoacTaoNganHang(Connection c, int gv, int hp) throws SQLException {
        Sql.capNhat(c, "INSERT INTO ngan_hang_cau_hoi (ma_giang_vien, ma_hoc_phan) VALUES (?, ?) ON CONFLICT DO NOTHING", gv, hp);
        return Sql.so(c, "SELECT ma_ngan_hang FROM ngan_hang_cau_hoi WHERE ma_giang_vien = ? AND ma_hoc_phan = ?", gv, hp);
    }

    public NganHang timNganHang(Connection c, int nh) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_ngan_hang, ma_giang_vien, ma_hoc_phan, trang_thai, thoi_diem_gui_kt "
                + "FROM ngan_hang_cau_hoi WHERE ma_ngan_hang = ?", nh); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new NganHang(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4), rs.getTimestamp(5)) : null;
        }
    }

    /** {số câu cũ, số câu mới năm nay, số câu nháp}, không tính câu đã ẩn. */
    public int[] demCau(Connection c, int nh, int nam) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT COUNT(*) FILTER (WHERE nam_bo_sung < ?), COUNT(*) FILTER (WHERE nam_bo_sung = ?), "
                + "COUNT(*) FILTER (WHERE trang_thai = 'Nháp') FROM cau_hoi WHERE ma_ngan_hang = ? AND trang_thai <> 'Ẩn'",
                nam, nam, nh); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)};
        }
    }

    public void capNhatChiTieu(Connection c, int nh, int chiTieu) throws SQLException {
        Sql.capNhat(c, "UPDATE ngan_hang_cau_hoi SET chi_tieu_so_cau = ? WHERE ma_ngan_hang = ?", chiTieu, nh);
    }

    public void datDangSoan(Connection c, int nh) throws SQLException {
        Sql.capNhat(c, "UPDATE ngan_hang_cau_hoi SET trang_thai = 'Đang soạn' WHERE ma_ngan_hang = ?", nh);
    }

    public int guiCauNhap(Connection c, int nh) throws SQLException {
        int n = Sql.capNhat(c, "UPDATE cau_hoi SET trang_thai = 'Đã gửi' WHERE ma_ngan_hang = ? AND trang_thai = 'Nháp'", nh);
        Sql.capNhat(c, "UPDATE ngan_hang_cau_hoi SET trang_thai = 'Đã gửi', thoi_diem_gui_kt = NOW() WHERE ma_ngan_hang = ?", nh);
        return n;
    }

    public List<Chuong> dsChuong(Connection c, int hp) throws SQLException {
        List<Chuong> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT ch.ma_chuong, ch.so_chuong, ch.ten_chuong, COUNT(q.ma_cau_hoi) FROM chuong ch "
                + "LEFT JOIN cau_hoi q ON q.ma_chuong = ch.ma_chuong WHERE ch.ma_hoc_phan = ? "
                + "GROUP BY ch.ma_chuong ORDER BY ch.so_chuong", hp); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new Chuong(rs.getInt(1), hp, rs.getInt(2), rs.getString(3), rs.getInt(4)));
        }
        return ds;
    }

    public Integer chuongTheoSo(Connection c, int hp, int so) throws SQLException {
        return Sql.so(c, "SELECT ma_chuong FROM chuong WHERE ma_hoc_phan = ? AND so_chuong = ?", hp, so);
    }

    public Integer hocPhanCuaChuong(Connection c, int chuong) throws SQLException {
        return Sql.so(c, "SELECT ma_hoc_phan FROM chuong WHERE ma_chuong = ?", chuong);
    }

    public int demCauCuaChuong(Connection c, int chuong) throws SQLException {
        return Sql.so(c, "SELECT COUNT(*) FROM cau_hoi WHERE ma_chuong = ?", chuong);
    }

    public void themChuong(Connection c, int hp, int so, String ten) throws SQLException {
        Sql.capNhat(c, "INSERT INTO chuong (ma_hoc_phan, so_chuong, ten_chuong) VALUES (?, ?, ?)", hp, so, ten);
    }

    public void suaChuong(Connection c, int id, int so, String ten) throws SQLException {
        Sql.capNhat(c, "UPDATE chuong SET so_chuong = ?, ten_chuong = ? WHERE ma_chuong = ?", so, ten, id);
    }

    public void xoaChuong(Connection c, int id) throws SQLException {
        Sql.capNhat(c, "DELETE FROM chuong WHERE ma_chuong = ?", id);
    }
}