package vn.edu.dau.exam.server.mod01_nganhang.dao;

import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;
import vn.edu.dau.exam.server.db.Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Truy vấn bảng cau_hoi, phuong_an. */
public class CauHoiDao {
    public record CauInfo(int maNganHang, String trangThai, String anh) {}

    /** Mã câu đang dùng (chưa ẩn) của học phần có cùng nội dung (bỏ khác biệt hoa thường, khoảng trắng). */
    public Integer cauTrung(Connection c, int hp, String noiDung, int boQua) throws SQLException {
        return Sql.so(c, "SELECT q.ma_cau_hoi FROM cau_hoi q JOIN ngan_hang_cau_hoi n USING (ma_ngan_hang) "
                + "WHERE n.ma_hoc_phan = ? AND q.trang_thai <> 'Ẩn' AND q.ma_cau_hoi <> ? "
                + "AND lower(regexp_replace(trim(q.noi_dung), '\\s+', ' ', 'g')) = lower(regexp_replace(trim(?), '\\s+', ' ', 'g')) "
                + "LIMIT 1", hp, boQua, noiDung);
    }

    public CauInfo timCau(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_ngan_hang, trang_thai, anh_minh_hoa FROM cau_hoi WHERE ma_cau_hoi = ?", id);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new CauInfo(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
        }
    }

    public int themCau(Connection c, int nh, int chuong, CauHoi q, String anh, int nam) throws SQLException {
        int id = Sql.so(c, "INSERT INTO cau_hoi (ma_ngan_hang, ma_chuong, noi_dung, loai_cau_hoi, anh_minh_hoa, muc_do, nam_bo_sung) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING ma_cau_hoi", nh, chuong, q.noiDung().trim(), q.loaiCauHoi(), anh, q.mucDo(), nam);
        ghiPhuongAn(c, id, q.phuongAn());
        return id;
    }

    public void suaCau(Connection c, int id, int chuong, CauHoi q, String anh) throws SQLException {
        Sql.capNhat(c, "UPDATE cau_hoi SET ma_chuong = ?, noi_dung = ?, loai_cau_hoi = ?, anh_minh_hoa = ?, muc_do = ? "
                + "WHERE ma_cau_hoi = ?", chuong, q.noiDung().trim(), q.loaiCauHoi(), anh, q.mucDo(), id);
        Sql.capNhat(c, "DELETE FROM phuong_an WHERE ma_cau_hoi = ?", id);
        ghiPhuongAn(c, id, q.phuongAn());
    }

    private void ghiPhuongAn(Connection c, int id, List<PhuongAn> ds) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO phuong_an (ma_cau_hoi, ky_hieu, noi_dung, la_dap_an_dung) VALUES (?, ?, ?, ?)")) {
            for (PhuongAn p : ds) {
                ps.setInt(1, id);
                ps.setString(2, p.kyHieu());
                ps.setString(3, p.noiDung().trim());
                ps.setBoolean(4, p.laDapAnDung());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void xoaCau(Connection c, int id) throws SQLException {
        Sql.capNhat(c, "DELETE FROM phuong_an WHERE ma_cau_hoi = ?", id);
        Sql.capNhat(c, "DELETE FROM cau_hoi WHERE ma_cau_hoi = ?", id);
    }

    public void anCau(Connection c, int id) throws SQLException {
        Sql.capNhat(c, "UPDATE cau_hoi SET trang_thai = 'Ẩn' WHERE ma_cau_hoi = ?", id);
    }

    public List<CauHoi> dsCau(Connection c, int nh, String trangThai) throws SQLException {
        Map<Integer, List<PhuongAn>> pa = new LinkedHashMap<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT p.ma_cau_hoi, p.ky_hieu, p.noi_dung, p.la_dap_an_dung FROM phuong_an p "
                + "JOIN cau_hoi q USING (ma_cau_hoi) WHERE q.ma_ngan_hang = ? ORDER BY p.ma_cau_hoi, p.ky_hieu", nh);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pa.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>())
                        .add(new PhuongAn(rs.getString(2), rs.getString(3), rs.getBoolean(4)));
            }
        }
        List<CauHoi> ds = new ArrayList<>();
        String loc = trangThai == null || trangThai.isBlank() ? "" : " AND q.trang_thai = ?";
        try (PreparedStatement ps = loc.isEmpty()
                ? Sql.ps(c, SQL_DS_CAU + " ORDER BY ch.so_chuong, q.ma_cau_hoi", nh)
                : Sql.ps(c, SQL_DS_CAU + loc + " ORDER BY ch.so_chuong, q.ma_cau_hoi", nh, trangThai);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt(1);
                ds.add(new CauHoi(id, nh, rs.getInt(2), rs.getInt(3), rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), null, rs.getInt(8), rs.getString(9), pa.getOrDefault(id, List.of())));
            }
        }
        return ds;
    }

    private static final String SQL_DS_CAU = "SELECT q.ma_cau_hoi, q.ma_chuong, ch.so_chuong, q.noi_dung, q.loai_cau_hoi, "
            + "q.muc_do, q.anh_minh_hoa, q.nam_bo_sung, q.trang_thai FROM cau_hoi q JOIN chuong ch USING (ma_chuong) "
            + "WHERE q.ma_ngan_hang = ?";
}