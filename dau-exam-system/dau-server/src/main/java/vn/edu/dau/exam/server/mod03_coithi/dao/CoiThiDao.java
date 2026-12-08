package vn.edu.dau.exam.server.mod03_coithi.dao;

import vn.edu.dau.exam.common.dto.CoiThiDto.CanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.LichCoi;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.YeuCau;
import vn.edu.dau.exam.server.db.Sql;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn yeu_cau_coi_thi, phan_cong_coi_thi, can_bo_coi_thi, lich_day. */
public class CoiThiDao {
    /** Phòng thi của ca thuộc lịch thi và đã có thí sinh: {mã phòng của ca, ngày, giờ bắt đầu, giờ kết thúc}. */
    public record PhongCan(int phongCaId, LocalDate ngay, LocalTime bd, LocalTime kt, String phong, String hocPhan) {}

    public List<PhongCan> phongCanCoiThi(Connection c, int lichThi) throws SQLException {
        return Sql.ds(c, "SELECT pc.ma_phong_thi_cua_ca, ca.ngay_thi, ca.gio_bat_dau, ca.gio_ket_thuc, p.ten_phong, "
                + "h.ky_hieu_hoc_phan FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan "
                + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE d.ma_lich_thi = ? "
                + "AND EXISTS (SELECT 1 FROM thi_sinh t WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca) "
                + "ORDER BY ca.ngay_thi, ca.gio_bat_dau, p.ten_phong",
                rs -> new PhongCan(rs.getInt(1), rs.getDate(2).toLocalDate(), rs.getTime(3).toLocalTime(),
                        rs.getTime(4).toLocalTime(), rs.getString(5), rs.getString(6)), lichThi);
    }

    private static final String YEU_CAU = "SELECT y.ma_yeu_cau, l.ma_lich_thi, l.ten_lich_thi, k.ma_khoa, k.ky_hieu_khoa, "
            + "y.so_can_bo_moi_phong, y.so_can_bo_con_thieu, y.trang_thai, y.phan_hoi_cua_khao_thi, cbk.ho_va_ten, "
            + "y.thoi_diem_kt_xac_nhan, (SELECT COUNT(*) FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
            + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi WHERE d.ma_lich_thi = l.ma_lich_thi "
            + "AND EXISTS (SELECT 1 FROM thi_sinh t WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca)), "
            + "(SELECT COUNT(*) FROM phan_cong_coi_thi x WHERE x.ma_yeu_cau = y.ma_yeu_cau) "
            + "FROM yeu_cau_coi_thi y JOIN lich_thi l ON l.ma_lich_thi = y.ma_lich_thi JOIN khoa k ON k.ma_khoa = y.ma_khoa "
            + "LEFT JOIN can_bo_khoa cbk ON cbk.ma_can_bo_khoa = y.ma_can_bo_khoa ";

    private static YeuCau yeuCau(java.sql.ResultSet rs) throws SQLException {
        return new YeuCau(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getInt(4), rs.getString(5), rs.getInt(6),
                rs.getInt(7), rs.getString(8), rs.getString(9), rs.getString(10), Sql.tg(rs.getTimestamp(11)),
                rs.getInt(12), rs.getInt(13));
    }

    public List<YeuCau> yeuCauTheoLich(Connection c, int lichThi) throws SQLException {
        return Sql.ds(c, YEU_CAU + "WHERE y.ma_lich_thi = ? ORDER BY k.ky_hieu_khoa", CoiThiDao::yeuCau, lichThi);
    }

    public List<YeuCau> yeuCauTheoKhoa(Connection c, int khoa) throws SQLException {
        return Sql.ds(c, YEU_CAU + "WHERE y.ma_khoa = ? ORDER BY l.tu_ngay DESC, y.ma_yeu_cau DESC", CoiThiDao::yeuCau, khoa);
    }

    public YeuCau yeuCau(Connection c, int id) throws SQLException {
        List<YeuCau> ds = Sql.ds(c, YEU_CAU + "WHERE y.ma_yeu_cau = ?", CoiThiDao::yeuCau, id);
        return ds.isEmpty() ? null : ds.get(0);
    }

    /** Các dòng phân công của yêu cầu; phòng thiếu cán bộ có thêm dòng canBoId = null cho mỗi chỗ thiếu. */
    public List<PhanCong> phanCong(Connection c, YeuCau y) throws SQLException {
        List<PhanCong> kq = new ArrayList<>();
        for (PhongCan p : phongCanCoiThi(c, y.lichThiId())) {
            List<PhanCong> ds = Sql.ds(c, "SELECT x.ma_phan_cong, cb.ma_can_bo_coi_thi, cb.ma_so_can_bo || ' - ' || cb.ho_va_ten, "
                    + "x.cach_phan_cong, x.ly_do_doi_can_bo FROM phan_cong_coi_thi x "
                    + "JOIN can_bo_coi_thi cb ON cb.ma_can_bo_coi_thi = x.ma_can_bo_coi_thi "
                    + "WHERE x.ma_yeu_cau = ? AND x.ma_phong_thi_cua_ca = ? ORDER BY x.ma_phan_cong",
                    rs -> new PhanCong(rs.getInt(1), y.yeuCauId(), p.phongCaId(), p.ngay(), p.bd(), p.kt(), p.phong(),
                            p.hocPhan(), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5)),
                    y.yeuCauId(), p.phongCaId());
            kq.addAll(ds);
            for (int i = ds.size(); i < y.soCanBoMoiPhong(); i++) {
                kq.add(new PhanCong(null, y.yeuCauId(), p.phongCaId(), p.ngay(), p.bd(), p.kt(), p.phong(), p.hocPhan(),
                        null, "(còn thiếu)", null, null));
            }
        }
        return kq;
    }

    public List<CanBo> canBo(Connection c, int khoa) throws SQLException {
        return Sql.ds(c, "SELECT cb.ma_can_bo_coi_thi, cb.ma_so_can_bo, cb.ho_va_ten, "
                + "(SELECT COUNT(*) FROM phan_cong_coi_thi x WHERE x.ma_can_bo_coi_thi = cb.ma_can_bo_coi_thi), "
                + "COALESCE((SELECT string_agg(to_char(ld.ngay, 'DD/MM') || ' ' || to_char(ld.gio_bat_dau, 'HH24:MI') || '-' "
                + "|| to_char(ld.gio_ket_thuc, 'HH24:MI') || ' ' || ld.noi_dung, '; ' ORDER BY ld.ngay, ld.gio_bat_dau) "
                + "FROM lich_day ld WHERE ld.ma_can_bo_coi_thi = cb.ma_can_bo_coi_thi AND ld.ngay >= CURRENT_DATE), '') "
                + "FROM can_bo_coi_thi cb WHERE cb.ma_khoa = ? ORDER BY cb.ma_so_can_bo",
                rs -> new CanBo(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5)), khoa);
    }

    /** Lý do cán bộ bận trong khung giờ (lịch dạy hoặc đã coi thi phòng khác); null nếu rảnh. */
    public String trungLich(Connection c, int canBo, LocalDate ngay, LocalTime bd, LocalTime kt, int boQuaPhanCong)
            throws SQLException {
        String day = Sql.chuoi(c, "SELECT 'có lịch dạy ' || to_char(gio_bat_dau, 'HH24:MI') || '-' || to_char(gio_ket_thuc, "
                + "'HH24:MI') || ' (' || noi_dung || ')' FROM lich_day WHERE ma_can_bo_coi_thi = ? AND ngay = ? "
                + "AND gio_bat_dau < ? AND gio_ket_thuc > ? LIMIT 1", canBo, Date.valueOf(ngay), Time.valueOf(kt), Time.valueOf(bd));
        if (day != null) return day;
        return Sql.chuoi(c, "SELECT 'đã coi thi phòng ' || p.ten_phong || ' ca ' || to_char(ca.gio_bat_dau, 'HH24:MI') || '-' "
                + "|| to_char(ca.gio_ket_thuc, 'HH24:MI') FROM phan_cong_coi_thi x "
                + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = x.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE x.ma_can_bo_coi_thi = ? AND ca.ngay_thi = ? "
                + "AND ca.gio_bat_dau < ? AND ca.gio_ket_thuc > ? AND x.ma_phan_cong <> ? LIMIT 1",
                canBo, Date.valueOf(ngay), Time.valueOf(kt), Time.valueOf(bd), boQuaPhanCong);
    }

    public List<LichCoi> lichCoi(Connection c, int maTk) throws SQLException {
        return Sql.ds(c, "SELECT pc.ma_phong_thi_cua_ca, l.ten_lich_thi, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, ca.ngay_thi, "
                + "ca.gio_bat_dau, ca.gio_ket_thuc, p.ten_phong, COALESCE(p.toa_nha, ''), "
                + "COALESCE((SELECT string_agg(cb2.ho_va_ten, ', ') FROM phan_cong_coi_thi x2 JOIN can_bo_coi_thi cb2 "
                + "ON cb2.ma_can_bo_coi_thi = x2.ma_can_bo_coi_thi WHERE x2.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca "
                + "AND x2.ma_can_bo_coi_thi <> cb.ma_can_bo_coi_thi), ''), "
                + "CASE WHEN pc.thoi_diem_phat_ma IS NOT NULL THEN 'Đã phát mã' WHEN ca.ngay_thi < CURRENT_DATE THEN 'Đã qua' "
                + "ELSE 'Sắp thi' END FROM can_bo_coi_thi cb JOIN phan_cong_coi_thi x ON x.ma_can_bo_coi_thi = cb.ma_can_bo_coi_thi "
                + "JOIN yeu_cau_coi_thi y ON y.ma_yeu_cau = x.ma_yeu_cau AND y.trang_thai = 'Đã xác nhận' "
                + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = x.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi "
                + "JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan JOIN phong_thi p ON p.ma_phong = pc.ma_phong "
                + "WHERE cb.ma_tai_khoan = ? ORDER BY ca.ngay_thi DESC, ca.gio_bat_dau",
                rs -> new LichCoi(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(),
                        rs.getTime(5).toLocalTime(), rs.getTime(6).toLocalTime(), rs.getString(7), rs.getString(8),
                        rs.getString(9), rs.getString(10)), maTk);
    }
}