package vn.edu.dau.exam.server.mod02_tochuc.service;

import vn.edu.dau.exam.common.dto.KetQuaDto.BaiLamKq;
import vn.edu.dau.exam.common.dto.KetQuaDto.CaKetQua;
import vn.edu.dau.exam.common.dto.KetQuaDto.DonPhucKhao;
import vn.edu.dau.exam.common.dto.KetQuaDto.XemBai;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyPhucKhao;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao.Loai;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** MOD-02-07 công bố lịch thi, MOD-02-08 gửi điểm và biên bản về Phòng Đào tạo, xử lý đơn phúc khảo. */
public class CongBoService {
    private final DeDao de = new DeDao();

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    /** Kiểm tra mỗi phòng thi đã xếp thí sinh có cán bộ coi thi (phân công đã xác nhận), rồi công bố (DF-08). */
    public Map<String, Object> congBo(int lichThi) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            String ten = Sql.chuoi(c, "SELECT ten_lich_thi FROM lich_thi WHERE ma_lich_thi = ?", lichThi);
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy lịch thi");
            if (Sql.so(c, "SELECT 1 FROM lich_thi WHERE ma_lich_thi = ? AND thoi_diem_cong_bo IS NOT NULL", lichThi) != null) {
                throw nghiepVu("Lịch thi đã công bố");
            }
            List<String[]> phong = Sql.ds(c, "SELECT p.ten_phong || ' ' || to_char(ca.ngay_thi, 'DD/MM') || ' ' || "
                    + "to_char(ca.gio_bat_dau, 'HH24:MI'), (SELECT COUNT(*) FROM thi_sinh t WHERE t.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca), "
                    + "(SELECT COUNT(*) FROM phan_cong_coi_thi x JOIN yeu_cau_coi_thi y ON y.ma_yeu_cau = x.ma_yeu_cau "
                    + "WHERE x.ma_phong_thi_cua_ca = pc.ma_phong_thi_cua_ca AND y.trang_thai = 'Đã xác nhận') "
                    + "FROM phong_thi_ca pc JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi "
                    + "JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE d.ma_lich_thi = ? ORDER BY ca.ngay_thi, ca.gio_bat_dau, p.ten_phong",
                    rs -> new String[]{rs.getString(1), rs.getString(2), rs.getString(3)}, lichThi);
            int coThiSinh = 0;
            for (String[] p : phong) {
                if (Integer.parseInt(p[1]) == 0) continue;
                coThiSinh++;
                if (Integer.parseInt(p[2]) == 0) throw nghiepVu("Phòng " + p[0] + " chưa có cán bộ coi thi được xác nhận (MOD-03)");
            }
            if (coThiSinh == 0) throw nghiepVu("Chưa có phòng thi nào được xếp thí sinh (MOD-02-06)");
            String chuaXep = Sql.chuoi(c, "SELECT string_agg(h.ky_hieu_hoc_phan, ', ') FROM de_thi d JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan "
                    + "WHERE d.ma_lich_thi = ? AND NOT EXISTS (SELECT 1 FROM thi_sinh t JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = "
                    + "t.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi WHERE ca.ma_de_thi = d.ma_de_thi)", lichThi);
            if (chuaXep != null) throw nghiepVu("Học phần " + chuaXep + " chưa xếp thí sinh vào phòng");
            Sql.capNhat(c, "UPDATE lich_thi SET thoi_diem_cong_bo = NOW() WHERE ma_lich_thi = ?", lichThi);
            // Thông báo tới sinh viên trong các danh sách thi: đủ điều kiện kèm phòng, không đủ kèm lý do
            List<Object[]> sv = Sql.ds(c, "SELECT sv.ma_tai_khoan, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, x.ket_qua, "
                    + "x.ly_do_khong_du, to_char(ca.ngay_thi, 'DD/MM/YYYY') || ' ' || to_char(ca.gio_bat_dau, 'HH24:MI') || '-' "
                    + "|| to_char(ca.gio_ket_thuc, 'HH24:MI') || ', phòng ' || p.ten_phong || ', SBD ' || t.so_bao_danh "
                    + "FROM danh_sach_thi ds JOIN xet_dieu_kien x ON x.ma_danh_sach = ds.ma_danh_sach "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = ds.ma_hoc_phan JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien LEFT JOIN thi_sinh t ON t.ma_xet_dieu_kien = x.ma_xet_dieu_kien "
                    + "LEFT JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca LEFT JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                    + "LEFT JOIN phong_thi p ON p.ma_phong = pc.ma_phong WHERE ds.ma_lich_thi = ?",
                    rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)}, lichThi);
            for (Object[] s : sv) {
                if ("Đủ".equals(s[2]) && s[4] != null) {
                    ThongBao.gui(c, (Integer) s[0], "Lịch thi đã công bố", ten + " - " + s[1] + ": " + s[4]);
                } else {
                    ThongBao.gui(c, (Integer) s[0], "Không đủ điều kiện dự thi", s[1] + ": " + (s[3] == null ? "không đủ điều kiện" : s[3])
                            + ". Liên hệ Phòng Đào tạo nếu có thắc mắc.");
                }
            }
            c.commit();
            return Map.of("soPhong", coThiSinh, "soSinhVien", sv.size());
        }
    }

    public List<CaKetQua> dsCa(int lichThi) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT ca.ma_ca_thi, l.ten_lich_thi, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, ca.ngay_thi, "
                    + "ca.gio_bat_dau, ca.gio_ket_thuc, "
                    + "(SELECT COUNT(*) FROM thi_sinh t JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca WHERE pc.ma_ca_thi = ca.ma_ca_thi), "
                    + "(SELECT COUNT(*) FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN phong_thi_ca pc "
                    + "ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca WHERE pc.ma_ca_thi = ca.ma_ca_thi AND b.thoi_diem_ket_thuc IS NOT NULL), "
                    + "(SELECT COUNT(*) FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN phong_thi_ca pc "
                    + "ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca WHERE pc.ma_ca_thi = ca.ma_ca_thi AND b.thoi_diem_ket_thuc IS NULL), "
                    + "(SELECT COUNT(*) FROM bien_ban_vi_pham bb JOIN bai_lam b ON b.ma_bai_lam = bb.ma_bai_lam JOIN thi_sinh t "
                    + "ON t.ma_thi_sinh = b.ma_thi_sinh JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca "
                    + "WHERE pc.ma_ca_thi = ca.ma_ca_thi), "
                    + "(SELECT MAX(b.thoi_diem_gui_diem) FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN phong_thi_ca pc "
                    + "ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca WHERE pc.ma_ca_thi = ca.ma_ca_thi), l.thoi_diem_cong_bo IS NOT NULL "
                    + "FROM ca_thi ca JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan WHERE l.ma_lich_thi = ? ORDER BY ca.ngay_thi, ca.gio_bat_dau",
                    rs -> new CaKetQua(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(),
                            rs.getTime(5).toLocalTime(), rs.getTime(6).toLocalTime(), rs.getInt(7), rs.getInt(8), rs.getInt(9),
                            rs.getInt(10), Sql.tg(rs.getTimestamp(11)), rs.getBoolean(12)), lichThi);
        }
    }

    public List<BaiLamKq> dsBaiLam(int caThi) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT COALESCE(b.ma_bai_lam, 0), t.so_bao_danh, sv.ma_so_sinh_vien, sv.ho_va_ten, p.ten_phong, "
                    + "CASE WHEN b.ma_bai_lam IS NULL THEN 'Vắng thi' WHEN b.thoi_diem_ket_thuc IS NULL THEN 'Đang làm' "
                    + "ELSE b.cach_ket_thuc END, b.diem, bb.noi_dung_vi_pham, b.thoi_diem_gui_diem FROM thi_sinh t "
                    + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca JOIN phong_thi p ON p.ma_phong = pc.ma_phong "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien LEFT JOIN bai_lam b ON b.ma_thi_sinh = t.ma_thi_sinh "
                    + "LEFT JOIN bien_ban_vi_pham bb ON bb.ma_bai_lam = b.ma_bai_lam WHERE pc.ma_ca_thi = ? ORDER BY p.ten_phong, t.so_bao_danh",
                    rs -> new BaiLamKq(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), Sql.so(rs.getBigDecimal(7)), rs.getString(8), Sql.tg(rs.getTimestamp(9))), caThi);
        }
    }

    /** MOD-02-08: mọi bài làm của ca đã kết thúc thì ghi thời điểm gửi điểm và thời điểm gửi biên bản (DF-13). */
    public Map<String, Object> guiDiem(int caThi) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            String ca = Sql.chuoi(c, "SELECT h.ky_hieu_hoc_phan || ' ca ' || to_char(ca.ngay_thi, 'DD/MM/YYYY') || ' ' "
                    + "|| to_char(ca.gio_bat_dau, 'HH24:MI') FROM ca_thi ca JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan WHERE ca.ma_ca_thi = ?", caThi);
            if (ca == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy ca thi");
            String tu = "FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN phong_thi_ca pc "
                    + "ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca WHERE pc.ma_ca_thi = ? ";
            int dangLam = Sql.so(c, "SELECT COUNT(*) " + tu + "AND b.thoi_diem_ket_thuc IS NULL", caThi);
            if (dangLam > 0) throw nghiepVu("Còn " + dangLam + " bài làm chưa kết thúc");
            int baiLam = Sql.so(c, "SELECT COUNT(*) " + tu, caThi);
            if (baiLam == 0) throw nghiepVu("Ca thi chưa có bài làm nào");
            int vang = Sql.so(c, "SELECT COUNT(*) FROM thi_sinh t JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca "
                    + "WHERE pc.ma_ca_thi = ? AND NOT EXISTS (SELECT 1 FROM bai_lam b WHERE b.ma_thi_sinh = t.ma_thi_sinh)", caThi);
            if (vang > 0 && Sql.so(c, "SELECT 1 FROM ca_thi WHERE ma_ca_thi = ? AND ngay_thi + gio_ket_thuc <= LOCALTIMESTAMP", caThi) == null) {
                throw nghiepVu("Ca thi chưa kết thúc, còn " + vang + " thí sinh chưa vào thi");
            }
            int diem = Sql.capNhat(c, "UPDATE bai_lam SET thoi_diem_gui_diem = NOW() WHERE thoi_diem_gui_diem IS NULL AND ma_bai_lam IN "
                    + "(SELECT b.ma_bai_lam " + tu + ")", caThi);
            int bienBan = Sql.capNhat(c, "UPDATE bien_ban_vi_pham SET thoi_diem_gui_dt = NOW() WHERE thoi_diem_gui_dt IS NULL "
                    + "AND ma_bai_lam IN (SELECT b.ma_bai_lam " + tu + ")", caThi);
            if (diem == 0 && bienBan == 0) throw nghiepVu("Điểm và biên bản của ca này đã gửi trước đó");
            ThongBao.guiVaiTro(c, "DAO_TAO", "Điểm và biên bản ca thi", "Phòng Khảo thí gửi " + diem + " bài làm đã chấm"
                    + (bienBan > 0 ? " và " + bienBan + " biên bản vi phạm" : "") + " của " + ca + (vang > 0 ? " (" + vang + " thí sinh vắng)" : ""));
            c.commit();
            return Map.of("soBaiLam", diem, "soBienBan", bienBan, "soVang", vang);
        }
    }

    // ---------- Phúc khảo ----------
    public List<DonPhucKhao> dsPhucKhao() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT d.ma_don, d.ma_bai_lam, sv.ma_so_sinh_vien, sv.ho_va_ten, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
                    + "b.diem, d.ly_do, d.thoi_diem_gui, d.trang_thai, d.phan_hoi FROM don_phuc_khao d "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = d.ma_sinh_vien JOIN bai_lam b ON b.ma_bai_lam = d.ma_bai_lam "
                    + "JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien "
                    + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan "
                    + "ORDER BY d.trang_thai, d.ma_don DESC",
                    rs -> new DonPhucKhao(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            Sql.so(rs.getBigDecimal(6)), rs.getString(7), Sql.tg(rs.getTimestamp(8)), rs.getString(9), rs.getString(10)));
        }
    }

    /** Xem lại bài làm kèm đáp án đúng (chỉ Phòng Khảo thí, khi xử lý phúc khảo). */
    public XemBai xemBai(int baiLam) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return xemBai(c, baiLam);
        }
    }

    private XemBai xemBai(Connection c, int baiLam) throws SQLException {
        List<Object[]> tt = Sql.ds(c, "SELECT h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, sv.ma_so_sinh_vien, sv.ho_va_ten, b.diem, "
                + "(SELECT COUNT(*) FROM chi_tiet_bai_lam ct WHERE ct.ma_bai_lam = b.ma_bai_lam AND ct.dung_sai) FROM bai_lam b "
                + "JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien "
                + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                + "JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan WHERE b.ma_bai_lam = ?",
                rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), Sql.so(rs.getBigDecimal(4)), rs.getInt(5)}, baiLam);
        if (tt.isEmpty()) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy bài làm");
        Object[] t = tt.get(0);
        return new XemBai(baiLam, (String) t[0], (String) t[1], (String) t[2], (Double) t[3], (Integer) t[4],
                de.cau(c, Loai.BAI_LAM, baiLam, true));
    }

    /** Trả lời đơn phúc khảo; chấm lại thì cập nhật điểm bài làm và kết quả học tập (nếu không bị xử lý vi phạm). */
    public String xuLyPhucKhao(XuLyPhucKhao x) throws SQLException {
        if (x.phanHoi() == null || x.phanHoi().isBlank()) throw new AppException(ErrorCode.E_VALIDATION, "Ghi nội dung trả lời đơn");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            List<int[]> d = Sql.ds(c, "SELECT d.ma_bai_lam, sv.ma_tai_khoan FROM don_phuc_khao d JOIN sinh_vien sv "
                    + "ON sv.ma_sinh_vien = d.ma_sinh_vien WHERE d.ma_don = ? AND d.trang_thai = 'Đã gửi'",
                    rs -> new int[]{rs.getInt(1), rs.getInt(2)}, x.donId());
            if (d.isEmpty()) throw nghiepVu("Đơn không tồn tại hoặc đã xử lý");
            int baiLam = d.get(0)[0];
            String phanHoi = x.phanHoi().trim();
            if (x.chamLai()) {
                Double cu = xemBai(c, baiLam).diem();
                int[] kq = de.cham(c, Loai.BAI_LAM, baiLam);
                double moi = DeDao.diem(kq[0], kq[1]);
                Sql.capNhat(c, "UPDATE bai_lam SET diem = ? WHERE ma_bai_lam = ?", moi, baiLam);
                Sql.capNhat(c, "UPDATE ket_qua_hoc_tap SET diem_thi = ?, thoi_diem_cap_nhat = NOW() WHERE ma_bai_lam = ? "
                        + "AND NOT EXISTS (SELECT 1 FROM bien_ban_vi_pham bb JOIN xu_ly_vi_pham xl ON xl.ma_bien_ban = bb.ma_bien_ban "
                        + "WHERE bb.ma_bai_lam = ? AND xl.hinh_thuc IN ('Hủy kết quả', 'Điểm 0'))", moi, baiLam, baiLam);
                phanHoi += " (Chấm lại: " + kq[0] + "/" + kq[1] + " câu đúng, điểm " + cu + " -> " + moi + ")";
            }
            Sql.capNhat(c, "UPDATE don_phuc_khao SET trang_thai = 'Đã xử lý', phan_hoi = ?, thoi_diem_xu_ly = NOW() WHERE ma_don = ?",
                    phanHoi, x.donId());
            ThongBao.gui(c, d.get(0)[1], "Kết quả phúc khảo", phanHoi);
            c.commit();
            return phanHoi;
        }
    }
}