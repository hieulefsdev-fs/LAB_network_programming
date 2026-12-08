package vn.edu.dau.exam.server.mod04_daotao.service;

import vn.edu.dau.exam.common.dto.KetQuaDto;
import vn.edu.dau.exam.common.dto.KetQuaDto.BienBan;
import vn.edu.dau.exam.common.dto.KetQuaDto.KetQuaDt;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyViPham;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** MOD-04-04 Xử lý vi phạm, MOD-04-05 Cập nhật kết quả học tập. */
public class KetQuaService {
    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    /** Thí sinh -> xét điều kiện -> đăng ký học phần; điểm thi theo hình thức xử lý vi phạm (nếu có). */
    private static final String NGUON = "SELECT b.ma_bai_lam, dk.ma_dang_ky, sv.ma_tai_khoan, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
            + "CASE WHEN xl.hinh_thuc = 'Hủy kết quả' THEN NULL WHEN xl.hinh_thuc = 'Điểm 0' THEN 0 ELSE b.diem END "
            + "FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
            + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
            + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan "
            + "LEFT JOIN bien_ban_vi_pham bb ON bb.ma_bai_lam = b.ma_bai_lam LEFT JOIN xu_ly_vi_pham xl ON xl.ma_bien_ban = bb.ma_bien_ban "
            + "WHERE b.thoi_diem_gui_diem IS NOT NULL AND (bb.ma_bien_ban IS NULL OR xl.ma_xu_ly IS NOT NULL) ";

    private record Nguon(int baiLam, int dangKy, int maTk, String hocPhan, Double diem) {}

    /** Ghi điểm thi + thời điểm cập nhật vào Kết quả học tập; trả về true nếu là dòng mới (lần đầu công bố). */
    private boolean ghi(Connection c, Nguon n) throws SQLException {
        return Boolean.TRUE.equals(Sql.ds(c, "INSERT INTO ket_qua_hoc_tap (ma_dang_ky, ma_bai_lam, diem_thi, thoi_diem_cap_nhat) "
                + "VALUES (?, ?, ?, NOW()) ON CONFLICT (ma_dang_ky) DO UPDATE SET ma_bai_lam = EXCLUDED.ma_bai_lam, "
                + "diem_thi = EXCLUDED.diem_thi, thoi_diem_cap_nhat = NOW() RETURNING (xmax = 0)",
                rs -> rs.getBoolean(1), n.dangKy(), n.baiLam(), n.diem()).get(0));
    }

    private List<Nguon> nguon(Connection c, String them, Object... p) throws SQLException {
        return Sql.ds(c, NGUON + them, rs -> new Nguon(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4),
                Sql.so(rs.getBigDecimal(5))), p);
    }

    private static String hienDiem(Double d) { return d == null ? "hủy kết quả" : String.valueOf(d); }

    // ---------- MOD-04-04 ----------
    public List<BienBan> dsBienBan() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT bb.ma_bien_ban, b.ma_bai_lam, sv.ma_so_sinh_vien, sv.ho_va_ten, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
                    + "p.ten_phong || ' ' || to_char(ca.ngay_thi, 'DD/MM/YYYY'), cb.ho_va_ten, bb.noi_dung_vi_pham, bb.thoi_diem_lap, "
                    + "bb.thoi_diem_sinh_vien_ky, bb.thoi_diem_gui_dt, b.diem, xl.hinh_thuc, xl.thoi_diem_xu_ly FROM bien_ban_vi_pham bb "
                    + "JOIN bai_lam b ON b.ma_bai_lam = bb.ma_bai_lam JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
                    + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                    + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien "
                    + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan JOIN can_bo_coi_thi cb ON cb.ma_can_bo_coi_thi = bb.ma_can_bo_coi_thi "
                    + "LEFT JOIN xu_ly_vi_pham xl ON xl.ma_bien_ban = bb.ma_bien_ban WHERE bb.thoi_diem_gui_dt IS NOT NULL "
                    + "ORDER BY xl.ma_xu_ly NULLS FIRST, bb.ma_bien_ban DESC",
                    rs -> new BienBan(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6),
                            rs.getString(7), rs.getString(8), Sql.tg(rs.getTimestamp(9)), Sql.tg(rs.getTimestamp(10)),
                            Sql.tg(rs.getTimestamp(11)), Sql.so(rs.getBigDecimal(12)), rs.getString(13), Sql.tg(rs.getTimestamp(14))));
        }
    }

    /** Mỗi biên bản xử lý một lần. Hủy kết quả / Điểm 0 thì kết quả học tập được cập nhật tương ứng. */
    public String xuLy(int maTk, XuLyViPham x) throws SQLException {
        if (!KetQuaDto.HINH_THUC.contains(x.hinhThuc())) throw new AppException(ErrorCode.E_VALIDATION, "Hình thức xử lý không hợp lệ");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer cb = Sql.so(c, "SELECT ma_can_bo_dao_tao FROM can_bo_dao_tao WHERE ma_tai_khoan = ?", maTk);
            if (cb == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ cán bộ đào tạo");
            Integer baiLam = Sql.so(c, "SELECT ma_bai_lam FROM bien_ban_vi_pham WHERE ma_bien_ban = ? AND thoi_diem_gui_dt IS NOT NULL",
                    x.bienBanId());
            if (baiLam == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy biên bản đã gửi");
            if (Sql.so(c, "SELECT 1 FROM xu_ly_vi_pham WHERE ma_bien_ban = ?", x.bienBanId()) != null) {
                throw nghiepVu("Biên bản đã được xử lý");
            }
            Sql.capNhat(c, "INSERT INTO xu_ly_vi_pham (ma_bien_ban, ma_can_bo_dt_xu_ly, hinh_thuc) VALUES (?, ?, ?)",
                    x.bienBanId(), cb, x.hinhThuc());
            String kq = "Đã lưu xử lý vi phạm: " + x.hinhThuc();
            for (Nguon n : nguon(c, "AND b.ma_bai_lam = ?", baiLam)) {
                ghi(c, n);
                ThongBao.gui(c, n.maTk(), "Xử lý vi phạm quy chế thi", n.hocPhan() + ": hình thức " + x.hinhThuc()
                        + ", điểm thi " + hienDiem(n.diem()));
                kq += ", kết quả học tập: " + hienDiem(n.diem());
            }
            c.commit();
            return kq;
        }
    }

    // ---------- MOD-04-05 ----------
    public List<KetQuaDt> dsKetQua() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT b.ma_bai_lam, sv.ma_so_sinh_vien, sv.ho_va_ten, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, b.diem, "
                    + "b.cach_ket_thuc, CASE WHEN bb.ma_bien_ban IS NULL THEN '' WHEN xl.ma_xu_ly IS NULL THEN 'Có biên bản, chờ xử lý' "
                    + "ELSE 'Đã xử lý: ' || xl.hinh_thuc END, kq.diem_thi, kq.thoi_diem_cap_nhat, "
                    + "CASE WHEN kq.ma_ket_qua IS NOT NULL THEN 'Đã cập nhật' WHEN bb.ma_bien_ban IS NOT NULL AND xl.ma_xu_ly IS NULL "
                    + "THEN 'Chờ xử lý vi phạm' ELSE 'Chưa cập nhật' END FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan "
                    + "LEFT JOIN bien_ban_vi_pham bb ON bb.ma_bai_lam = b.ma_bai_lam LEFT JOIN xu_ly_vi_pham xl ON xl.ma_bien_ban = bb.ma_bien_ban "
                    + "LEFT JOIN ket_qua_hoc_tap kq ON kq.ma_bai_lam = b.ma_bai_lam WHERE b.thoi_diem_gui_diem IS NOT NULL "
                    + "ORDER BY h.ky_hieu_hoc_phan, sv.ma_so_sinh_vien",
                    rs -> new KetQuaDt(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), Sql.so(rs.getBigDecimal(5)),
                            rs.getString(6), rs.getString(7), Sql.so(rs.getBigDecimal(8)), Sql.tg(rs.getTimestamp(9)), rs.getString(10)));
        }
    }

    /**
     * Cập nhật hàng loạt điểm đã gửi Phòng Đào tạo vào kết quả học tập. Bài có biên bản chưa xử lý được bỏ qua.
     * Sinh viên được thông báo khi điểm lần đầu được công bố.
     */
    public Map<String, Object> capNhat() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int moi = 0, cu = 0;
            for (Nguon n : nguon(c, "ORDER BY b.ma_bai_lam")) {
                if (ghi(c, n)) {
                    moi++;
                    ThongBao.gui(c, n.maTk(), "Đã có điểm thi", n.hocPhan() + ": điểm thi " + hienDiem(n.diem())
                            + ". Xem ở mục Kết quả và phúc khảo.");
                } else {
                    cu++;
                }
            }
            int cho = Sql.so(c, "SELECT COUNT(*) FROM bien_ban_vi_pham bb JOIN bai_lam b ON b.ma_bai_lam = bb.ma_bai_lam "
                    + "WHERE b.thoi_diem_gui_diem IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xu_ly_vi_pham xl WHERE xl.ma_bien_ban = bb.ma_bien_ban)");
            c.commit();
            return Map.of("soMoi", moi, "soCapNhatLai", cu, "soChoXuLy", cho);
        }
    }
}