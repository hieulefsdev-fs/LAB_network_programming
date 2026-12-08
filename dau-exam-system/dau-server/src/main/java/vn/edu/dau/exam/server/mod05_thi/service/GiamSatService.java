package vn.edu.dau.exam.server.mod05_thi.service;

import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.DungBai;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhongGs;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThiSinhGs;
import vn.edu.dau.exam.common.dto.ThiDto.KetThuc;
import vn.edu.dau.exam.common.dto.ThiDto.PhongMo;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.core.ClientSession;
import vn.edu.dau.exam.server.core.SuKien;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** MOD-05-02 phát mã vào thi, MOD-05-06 giám sát thi và cưỡng chế dừng bài (cán bộ coi thi, Phòng Khảo thí). */
public class GiamSatService {
    private static final String KY_TU_MA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private final DeDao de = new DeDao();

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    private static final String PHONG = "SELECT pc.ma_phong_thi_cua_ca, ca.ma_ca_thi, l.ten_lich_thi, "
            + "h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, ca.ngay_thi, ca.gio_bat_dau, ca.gio_ket_thuc, p.ten_phong, pc.ma_code, "
            + "pc.thoi_diem_phat_ma, (SELECT COUNT(*) FROM thi_sinh t WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca), "
            + "(SELECT COUNT(*) FROM thi_sinh t JOIN bai_lam b ON b.ma_thi_sinh = t.ma_thi_sinh "
            + "WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca AND b.thoi_diem_ket_thuc IS NULL), "
            + "(SELECT COUNT(*) FROM thi_sinh t JOIN bai_lam b ON b.ma_thi_sinh = t.ma_thi_sinh "
            + "WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca AND b.thoi_diem_ket_thuc IS NOT NULL), "
            + "COALESCE((SELECT string_agg(cb.ho_va_ten, ', ' ORDER BY cb.ho_va_ten) FROM phan_cong_coi_thi x "
            + "JOIN yeu_cau_coi_thi y ON y.ma_yeu_cau = x.ma_yeu_cau AND y.trang_thai = 'Đã xác nhận' "
            + "JOIN can_bo_coi_thi cb ON cb.ma_can_bo_coi_thi = x.ma_can_bo_coi_thi "
            + "WHERE x.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca), ''), l.thoi_diem_cong_bo IS NOT NULL "
            + "FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi "
            + "JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan "
            + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong ";

    private static PhongGs phong(java.sql.ResultSet rs) throws SQLException {
        return new PhongGs(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getDate(5).toLocalDate(),
                rs.getTime(6).toLocalTime(), rs.getTime(7).toLocalTime(), rs.getString(8), rs.getString(9),
                Sql.tg(rs.getTimestamp(10)), rs.getInt(11), rs.getInt(12), rs.getInt(13), rs.getString(14), rs.getBoolean(15));
    }

    /** Cán bộ coi thi: các phòng được phân công đã xác nhận. Khảo thí: mọi phòng có thí sinh của lịch thi đã công bố. */
    public List<PhongGs> dsPhong(ClientSession s) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            if ("COI_THI".equals(s.getVaiTro())) {
                return Sql.ds(c, PHONG + "WHERE EXISTS (SELECT 1 FROM phan_cong_coi_thi x JOIN yeu_cau_coi_thi y ON y.ma_yeu_cau = x.ma_yeu_cau "
                        + "JOIN can_bo_coi_thi cb ON cb.ma_can_bo_coi_thi = x.ma_can_bo_coi_thi WHERE x.ma_phong_thi_cua_ca = "
                        + "pc.ma_phong_thi_cua_ca AND y.trang_thai = 'Đã xác nhận' AND cb.ma_tai_khoan = ?) "
                        + "ORDER BY ca.ngay_thi DESC, ca.gio_bat_dau, p.ten_phong", GiamSatService::phong, s.getMaTaiKhoan());
            }
            return Sql.ds(c, PHONG + "WHERE l.thoi_diem_cong_bo IS NOT NULL AND EXISTS (SELECT 1 FROM thi_sinh t "
                    + "WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca) ORDER BY ca.ngay_thi DESC, ca.gio_bat_dau, p.ten_phong",
                    GiamSatService::phong);
        }
    }

    /** Kiểm tra quyền với phòng; trả về thông tin phòng. */
    private PhongGs quyen(Connection c, ClientSession s, int phongCa) throws SQLException {
        List<PhongGs> ds = Sql.ds(c, PHONG + "WHERE pc.ma_phong_thi_cua_ca = ?", GiamSatService::phong, phongCa);
        if (ds.isEmpty()) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy phòng thi");
        if ("COI_THI".equals(s.getVaiTro()) && maCanBo(c, s, phongCa) == null) {
            throw new AppException(ErrorCode.E_FORBIDDEN, "Bạn không được phân công coi thi phòng này");
        }
        return ds.get(0);
    }

    private Integer maCanBo(Connection c, ClientSession s, int phongCa) throws SQLException {
        return Sql.so(c, "SELECT cb.ma_can_bo_coi_thi FROM phan_cong_coi_thi x JOIN yeu_cau_coi_thi y ON y.ma_yeu_cau = x.ma_yeu_cau "
                + "JOIN can_bo_coi_thi cb ON cb.ma_can_bo_coi_thi = x.ma_can_bo_coi_thi WHERE x.ma_phong_thi_cua_ca = ? "
                + "AND y.trang_thai = 'Đã xác nhận' AND cb.ma_tai_khoan = ?", phongCa, s.getMaTaiKhoan());
    }

    /** MOD-05-02: chỉ phát mã khi tới giờ bắt đầu ca; sinh mã ngẫu nhiên, đẩy sự kiện phòng đã mở tới máy sinh viên (DF-09). */
    public Map<String, Object> phatMa(ClientSession s, int phongCa) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            PhongGs p = quyen(c, s, phongCa);
            if (!p.daCongBo()) throw nghiepVu("Lịch thi chưa công bố");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime bd = p.ngay().atTime(p.gioBatDau()), kt = p.ngay().atTime(p.gioKetThuc());
            if (now.isBefore(bd)) throw nghiepVu("Chưa tới giờ bắt đầu ca (" + bd.format(GIO) + ")");
            if (!now.isBefore(kt)) throw nghiepVu("Ca thi đã kết thúc lúc " + kt.format(GIO));
            String ma = p.maCode();
            if (ma == null) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 6; i++) sb.append(KY_TU_MA.charAt(RANDOM.nextInt(KY_TU_MA.length())));
                ma = sb.toString();
                Sql.capNhat(c, "UPDATE phong_thi_ca SET ma_code = ?, thoi_diem_phat_ma = ? WHERE ma_phong_thi_cua_ca = ?",
                        ma, Timestamp.valueOf(now.withNano(0)), phongCa);
            }
            List<Integer> sv = Sql.ds(c, "SELECT sv.ma_tai_khoan FROM thi_sinh t JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien "
                    + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                    + "WHERE t.ma_phong_thi_cua_ca = ?", rs -> rs.getInt(1), phongCa);
            c.commit();
            int online = SuKien.toiTaiKhoan(sv, ThiActions.EVENT_PHONG_MO, new PhongMo(phongCa, p.phong(), p.hocPhan()));
            ThiService.baoGiamSat(phongCa);
            return Map.of("maCode", ma, "soMayNhan", online);
        }
    }

    /** MOD-05-06 bước 1: trạng thái từng thí sinh (đã vào, đang làm, đã nộp, bị dừng). */
    public List<ThiSinhGs> thiSinh(ClientSession s, int phongCa) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            quyen(c, s, phongCa);
            return Sql.ds(c, "SELECT t.ma_thi_sinh, t.so_bao_danh, sv.ma_so_sinh_vien, sv.ho_va_ten, sv.ma_tai_khoan, b.ma_bai_lam, "
                    + "CASE WHEN b.ma_bai_lam IS NULL THEN 'Chưa vào thi' WHEN b.thoi_diem_ket_thuc IS NULL THEN 'Đang làm' "
                    + "ELSE b.cach_ket_thuc END, "
                    + "(SELECT COUNT(*) FROM chi_tiet_bai_lam ct WHERE ct.ma_bai_lam = b.ma_bai_lam AND ct.dap_an_da_chon IS NOT NULL), "
                    + "(SELECT COUNT(*) FROM chi_tiet_bai_lam ct WHERE ct.ma_bai_lam = b.ma_bai_lam), "
                    + "to_char(b.thoi_diem_bat_dau, 'HH24:MI:SS'), to_char(b.thoi_diem_ket_thuc, 'HH24:MI:SS'), "
                    + "bb.ma_bien_ban, bb.noi_dung_vi_pham, to_char(bb.thoi_diem_sinh_vien_ky, 'HH24:MI DD/MM') "
                    + "FROM thi_sinh t JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien "
                    + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                    + "LEFT JOIN bai_lam b ON b.ma_thi_sinh = t.ma_thi_sinh LEFT JOIN bien_ban_vi_pham bb ON bb.ma_bai_lam = b.ma_bai_lam "
                    + "WHERE t.ma_phong_thi_cua_ca = ? ORDER BY t.so_bao_danh",
                    rs -> new ThiSinhGs(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            SuKien.dangOnline(rs.getInt(5)), Sql.soHoacNull(rs, 6), rs.getString(7), rs.getInt(8), rs.getInt(9),
                            rs.getString(10), rs.getString(11), Sql.soHoacNull(rs, 12), rs.getString(13), rs.getString(14)), phongCa);
        }
    }

    /** MOD-05-06 bước 2, 3: dừng bài (Bị dừng, khóa bài, lưu nguyên trạng), lập biên bản, báo máy sinh viên (DF-12). */
    public void dungBai(ClientSession s, DungBai d) throws SQLException {
        if (d.noiDung() == null || d.noiDung().isBlank() || d.noiDung().length() > 1000) {
            throw new AppException(ErrorCode.E_VALIDATION, "Ghi nội dung vi phạm (tối đa 1000 ký tự)");
        }
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer phongCa = Sql.so(c, "SELECT t.ma_phong_thi_cua_ca FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
                    + "WHERE b.ma_bai_lam = ?", d.baiLamId());
            if (phongCa == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy bài làm");
            quyen(c, s, phongCa);
            Integer canBo = maCanBo(c, s, phongCa);
            if (canBo == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Chỉ cán bộ coi thi của phòng được lập biên bản");
            if (!ThiService.ketThuc(c, de, d.baiLamId(), "Bị dừng", false)) {
                throw nghiepVu("Bài làm đã kết thúc, không dừng được");
            }
            Sql.capNhat(c, "INSERT INTO bien_ban_vi_pham (ma_bai_lam, ma_can_bo_coi_thi, noi_dung_vi_pham) VALUES (?, ?, ?)",
                    d.baiLamId(), canBo, d.noiDung().trim());
            int tk = Sql.so(c, "SELECT sv.ma_tai_khoan FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien WHERE b.ma_bai_lam = ?", d.baiLamId());
            c.commit();
            SuKien.toiTaiKhoan(List.of(tk), ThiActions.EVENT_KET_THUC, new KetThuc(d.baiLamId(), "Bị dừng",
                    "Bài thi bị cưỡng chế dừng do vi phạm quy chế: " + d.noiDung().trim() + ". Mời bạn ký biên bản với cán bộ coi thi."));
            ThiService.baoGiamSat(phongCa);
        }
    }

    /** Ghi thời điểm sinh viên ký biên bản. */
    public void kyBienBan(ClientSession s, int bienBan) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Integer phongCa = Sql.so(c, "SELECT t.ma_phong_thi_cua_ca FROM bien_ban_vi_pham bb JOIN bai_lam b ON b.ma_bai_lam = bb.ma_bai_lam "
                    + "JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh WHERE bb.ma_bien_ban = ?", bienBan);
            if (phongCa == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy biên bản");
            quyen(c, s, phongCa);
            if (Sql.capNhat(c, "UPDATE bien_ban_vi_pham SET thoi_diem_sinh_vien_ky = NOW() WHERE ma_bien_ban = ? "
                    + "AND thoi_diem_sinh_vien_ky IS NULL", bienBan) == 0) {
                throw nghiepVu("Biên bản đã được ký");
            }
            ThiService.baoGiamSat(phongCa);
        }
    }
}