package vn.edu.dau.exam.server.mod02_tochuc.dao;

import vn.edu.dau.exam.common.dto.ToChucDto.CaThi;
import vn.edu.dau.exam.common.dto.ToChucDto.DanhSach;
import vn.edu.dau.exam.common.dto.ToChucDto.Phong;
import vn.edu.dau.exam.common.dto.ToChucDto.PhongCa;
import vn.edu.dau.exam.common.dto.ToChucDto.SinhVienDs;
import vn.edu.dau.exam.server.db.Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Truy vấn phong_thi, ca_thi, phong_thi_ca, danh_sach_thi, xet_dieu_kien. */
public class ToChucDao {
    private static String tg(Timestamp t) { return t == null ? null : t.toLocalDateTime().toString(); }

    /** Số sinh viên cần chỗ của đề thi: số Đủ điều kiện nếu đã xét, ngược lại số đăng ký học phần. */
    static final String CAN_CHO = "(SELECT CASE WHEN ds.thoi_diem_xet IS NOT NULL THEN "
            + "(SELECT COUNT(*) FROM xet_dieu_kien x WHERE x.ma_danh_sach = ds.ma_danh_sach AND x.ket_qua = 'Đủ') "
            + "ELSE (SELECT COUNT(*) FROM dang_ky_hoc_phan dk WHERE dk.ma_hoc_phan = d.ma_hoc_phan AND dk.ma_hoc_ky = l.ma_hoc_ky) END "
            + "FROM (SELECT 1) z LEFT JOIN danh_sach_thi ds ON ds.ma_lich_thi = d.ma_lich_thi AND ds.ma_hoc_phan = d.ma_hoc_phan)";

    public List<Phong> dsPhong(Connection c) throws SQLException {
        List<Phong> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_phong, ten_phong, COALESCE(toa_nha, ''), suc_chua FROM phong_thi ORDER BY ten_phong");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new Phong(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
        }
        return ds;
    }

    public List<CaThi> dsCaThi(Connection c, int lichThi) throws SQLException {
        Map<Integer, List<PhongCa>> phong = new HashMap<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT pc.ma_ca_thi, pc.ma_phong_thi_cua_ca, p.ma_phong, p.ten_phong, p.suc_chua, "
                + "(SELECT COUNT(*) FROM thi_sinh t WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca) "
                + "FROM phong_thi_ca pc JOIN phong_thi p ON p.ma_phong = pc.ma_phong JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi WHERE d.ma_lich_thi = ? ORDER BY p.ten_phong", lichThi);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                phong.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>())
                        .add(new PhongCa(rs.getInt(2), rs.getInt(3), rs.getString(4), rs.getInt(5), rs.getInt(6)));
            }
        }
        List<CaThi> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT ca.ma_ca_thi, d.ma_de_thi, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
                + "ca.ngay_thi, ca.gio_bat_dau, ca.gio_ket_thuc, d.thoi_luong_phut, " + CAN_CHO + " FROM ca_thi ca "
                + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi "
                + "JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan WHERE d.ma_lich_thi = ? "
                + "ORDER BY ca.ngay_thi, ca.gio_bat_dau", lichThi); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt(1);
                ds.add(new CaThi(id, rs.getInt(2), rs.getString(3), rs.getDate(4).toLocalDate(), rs.getTime(5).toLocalTime(),
                        rs.getTime(6).toLocalTime(), rs.getInt(7), rs.getInt(8), phong.getOrDefault(id, List.of())));
            }
        }
        return ds;
    }

    /** {mã lịch thi, thời lượng, cần chỗ, từ ngày, đến ngày (epochDay)} của đề thi; null nếu không có. */
    public long[] thongTinDe(Connection c, int deThi) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT d.ma_lich_thi, d.thoi_luong_phut, " + CAN_CHO + ", l.tu_ngay, l.den_ngay "
                + "FROM de_thi d JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi WHERE d.ma_de_thi = ?", deThi);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            return new long[]{rs.getInt(1), rs.getInt(2), rs.getInt(3),
                    rs.getDate(4).toLocalDate().toEpochDay(), rs.getDate(5).toLocalDate().toEpochDay()};
        }
    }

    /** Tên phòng đã dùng cho ca khác trùng khung giờ cùng ngày (null nếu không trùng). */
    public String phongTrung(Connection c, int phong, java.time.LocalDate ngay, java.time.LocalTime bd,
                             java.time.LocalTime kt, int boQuaCa) throws SQLException {
        return Sql.chuoi(c, "SELECT p.ten_phong || ' (ca ' || to_char(ca.gio_bat_dau, 'HH24:MI') || '-' "
                + "|| to_char(ca.gio_ket_thuc, 'HH24:MI') || ')' FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE pc.ma_phong = ? AND ca.ngay_thi = ? "
                + "AND ca.gio_bat_dau < ? AND ca.gio_ket_thuc > ? AND ca.ma_ca_thi <> ? LIMIT 1",
                phong, java.sql.Date.valueOf(ngay), java.sql.Time.valueOf(kt), java.sql.Time.valueOf(bd), boQuaCa);
    }

    public int sucChua(Connection c, List<Integer> phong) throws SQLException {
        int tong = 0;
        for (int p : phong) {
            Integer s = Sql.so(c, "SELECT suc_chua FROM phong_thi WHERE ma_phong = ?", p);
            if (s != null) tong += s;
        }
        return tong;
    }

    /** Tổng sức chứa các ca khác của cùng đề thi. */
    public int sucChuaCaKhac(Connection c, int deThi, int boQuaCa) throws SQLException {
        return Sql.so(c, "SELECT COALESCE(SUM(p.suc_chua), 0) FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE ca.ma_de_thi = ? AND ca.ma_ca_thi <> ?", deThi, boQuaCa);
    }

    public int soThiSinhCuaCa(Connection c, int ca) throws SQLException {
        return Sql.so(c, "SELECT COUNT(*) FROM thi_sinh t JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca "
                + "WHERE pc.ma_ca_thi = ?", ca);
    }

    // ---------- Danh sách thi ----------
    public List<DanhSach> dsDanhSach(Connection c, Integer lichThi) throws SQLException {
        List<DanhSach> ds = new ArrayList<>();
        String sql = "SELECT ds.ma_danh_sach, l.ma_lich_thi, l.ten_lich_thi, h.ma_hoc_phan, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
                + "(SELECT COUNT(*) FROM dang_ky_hoc_phan dk WHERE dk.ma_hoc_phan = h.ma_hoc_phan AND dk.ma_hoc_ky = l.ma_hoc_ky), "
                + "(SELECT COUNT(*) FROM xet_dieu_kien x WHERE x.ma_danh_sach = ds.ma_danh_sach AND x.ket_qua = 'Đủ'), "
                + "(SELECT COUNT(*) FROM xet_dieu_kien x WHERE x.ma_danh_sach = ds.ma_danh_sach AND x.ket_qua = 'Không đủ'), "
                + "ds.thoi_diem_xet, ds.thoi_diem_xac_nhan, b.ho_va_ten, ds.thoi_diem_gui_kt "
                + "FROM de_thi d JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan "
                + "LEFT JOIN danh_sach_thi ds ON ds.ma_lich_thi = d.ma_lich_thi AND ds.ma_hoc_phan = d.ma_hoc_phan "
                + "LEFT JOIN can_bo_dao_tao b ON b.ma_can_bo_dao_tao = ds.ma_can_bo_dt_xac_nhan ";
        try (PreparedStatement ps = lichThi == null
                ? Sql.ps(c, sql + "WHERE ds.ma_danh_sach IS NOT NULL ORDER BY l.tu_ngay DESC, h.ky_hieu_hoc_phan")
                : Sql.ps(c, sql + "WHERE l.ma_lich_thi = ? ORDER BY h.ky_hieu_hoc_phan", lichThi);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new DanhSach((Integer) rs.getObject(1), rs.getInt(2), rs.getString(3), rs.getInt(4), rs.getString(5),
                        rs.getInt(6), rs.getInt(7), rs.getInt(8), tg(rs.getTimestamp(9)), tg(rs.getTimestamp(10)),
                        rs.getString(11), tg(rs.getTimestamp(12))));
            }
        }
        return ds;
    }

    /** Sinh viên đăng ký học phần trong học kỳ của lịch thi, kèm kết quả xét (nếu có). */
    public List<SinhVienDs> sinhVien(Connection c, int lichThi, int hp) throws SQLException {
        List<SinhVienDs> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT dk.ma_dang_ky, sv.ma_so_sinh_vien, sv.ho_va_ten, sv.lop, dk.da_nop_hoc_phi, "
                + "dk.so_buoi_vang, dk.tong_so_buoi, dk.diem_qua_trinh, x.ma_xet_dieu_kien, x.ket_qua, x.ly_do_khong_du, "
                + "COALESCE(x.dieu_chinh_ngoai_le, FALSE), x.ghi_chu_dieu_chinh FROM lich_thi l "
                + "JOIN dang_ky_hoc_phan dk ON dk.ma_hoc_ky = l.ma_hoc_ky AND dk.ma_hoc_phan = ? "
                + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                + "LEFT JOIN danh_sach_thi ds ON ds.ma_lich_thi = l.ma_lich_thi AND ds.ma_hoc_phan = dk.ma_hoc_phan "
                + "LEFT JOIN xet_dieu_kien x ON x.ma_danh_sach = ds.ma_danh_sach AND x.ma_dang_ky = dk.ma_dang_ky "
                + "WHERE l.ma_lich_thi = ? ORDER BY sv.ma_so_sinh_vien", hp, lichThi); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BigDecimal d = rs.getBigDecimal(8);
                ds.add(new SinhVienDs(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getBoolean(5),
                        rs.getInt(6), rs.getInt(7), d == null ? null : d.doubleValue(), (Integer) rs.getObject(9),
                        rs.getString(10), rs.getString(11), rs.getBoolean(12), rs.getString(13)));
            }
        }
        return ds;
    }
}