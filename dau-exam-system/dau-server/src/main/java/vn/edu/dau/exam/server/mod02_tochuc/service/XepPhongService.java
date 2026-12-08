package vn.edu.dau.exam.server.mod02_tochuc.service;

import vn.edu.dau.exam.common.dto.CoiThiDto.ThiSinh;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** MOD-02-06 Xếp thí sinh vào phòng thi. */
public class XepPhongService {
    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    /** Mã đề thi của (lịch thi, học phần); kiểm tra danh sách chính thức và lịch thi chưa công bố. */
    private int kiemTra(Connection c, int lichThi, int hp) throws SQLException {
        Integer de = Sql.so(c, "SELECT ma_de_thi FROM de_thi WHERE ma_lich_thi = ? AND ma_hoc_phan = ?", lichThi, hp);
        if (de == null) throw nghiepVu("Lịch thi chưa có đề thi cho học phần này");
        if (Sql.so(c, "SELECT 1 FROM danh_sach_thi WHERE ma_lich_thi = ? AND ma_hoc_phan = ? AND thoi_diem_gui_kt IS NOT NULL",
                lichThi, hp) == null) {
            throw nghiepVu("Phòng Đào tạo chưa gửi danh sách thi chính thức của học phần này");
        }
        if (Sql.so(c, "SELECT 1 FROM lich_thi WHERE ma_lich_thi = ? AND thoi_diem_cong_bo IS NOT NULL", lichThi) != null) {
            throw nghiepVu("Lịch thi đã công bố, không xếp lại phòng được");
        }
        if (Sql.so(c, "SELECT 1 FROM bai_lam b JOIN thi_sinh t ON t.ma_thi_sinh = b.ma_thi_sinh "
                + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "WHERE ca.ma_de_thi = ? LIMIT 1", de) != null) {
            throw nghiepVu("Đã có thí sinh làm bài, không xếp lại được");
        }
        return de;
    }

    private static void xoaThiSinh(Connection c, int de) throws SQLException {
        Sql.capNhat(c, "DELETE FROM thi_sinh WHERE ma_phong_thi_cua_ca IN (SELECT pc.ma_phong_thi_cua_ca FROM phong_thi_ca pc "
                + "JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi WHERE ca.ma_de_thi = ?)", de);
    }

    /**
     * Chỉ lấy dòng xét điều kiện có kết quả Đủ, chia lần lượt vào các phòng (theo ngày, giờ ca, tên phòng)
     * đến hết sức chứa, đánh số báo danh tăng dần nên không trùng trong phòng. Xếp lại thì xóa kết quả cũ.
     */
    public Map<String, Object> xep(int lichThi, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int de = kiemTra(c, lichThi, hp);
            List<int[]> phong = Sql.ds(c, "SELECT pc.ma_phong_thi_cua_ca, p.suc_chua FROM phong_thi_ca pc "
                    + "JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi JOIN phong_thi p ON p.ma_phong = pc.ma_phong "
                    + "WHERE ca.ma_de_thi = ? ORDER BY ca.ngay_thi, ca.gio_bat_dau, p.ten_phong",
                    rs -> new int[]{rs.getInt(1), rs.getInt(2)}, de);
            if (phong.isEmpty()) throw nghiepVu("Học phần chưa có ca thi và phòng thi");
            List<Integer> du = Sql.ds(c, "SELECT x.ma_xet_dieu_kien FROM xet_dieu_kien x JOIN danh_sach_thi ds "
                    + "ON ds.ma_danh_sach = x.ma_danh_sach JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien WHERE ds.ma_lich_thi = ? AND ds.ma_hoc_phan = ? "
                    + "AND x.ket_qua = 'Đủ' ORDER BY sv.ma_so_sinh_vien", rs -> rs.getInt(1), lichThi, hp);
            if (du.isEmpty()) throw nghiepVu("Không có sinh viên đủ điều kiện dự thi");
            int sucChua = phong.stream().mapToInt(p -> p[1]).sum();
            if (sucChua < du.size()) {
                throw nghiepVu("Thiếu chỗ: " + du.size() + " thí sinh nhưng các phòng chỉ có " + sucChua + " chỗ");
            }
            xoaThiSinh(c, de);
            int i = 0, soPhong = 0;
            for (int[] p : phong) {
                if (i >= du.size()) break;
                soPhong++;
                for (int k = 0; k < p[1] && i < du.size(); k++, i++) {
                    Sql.capNhat(c, "INSERT INTO thi_sinh (ma_phong_thi_cua_ca, ma_xet_dieu_kien, so_bao_danh) VALUES (?, ?, ?)",
                            p[0], du.get(i), String.format("%04d", i + 1));
                }
            }
            c.commit();
            return Map.of("soThiSinh", du.size(), "soPhong", soPhong, "soPhongTrong", phong.size() - soPhong);
        }
    }

    public void huy(int lichThi, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            xoaThiSinh(c, kiemTra(c, lichThi, hp));
            c.commit();
        }
    }

    public List<ThiSinh> ds(int lichThi, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT t.ma_thi_sinh, t.so_bao_danh, sv.ma_so_sinh_vien, sv.ho_va_ten, COALESCE(sv.lop, ''), "
                    + "p.ten_phong, to_char(ca.ngay_thi, 'DD/MM/YYYY') || ' ' || to_char(ca.gio_bat_dau, 'HH24:MI') || '-' "
                    + "|| to_char(ca.gio_ket_thuc, 'HH24:MI') FROM thi_sinh t "
                    + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = t.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                    + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN phong_thi p ON p.ma_phong = pc.ma_phong "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = t.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien WHERE d.ma_lich_thi = ? AND d.ma_hoc_phan = ? "
                    + "ORDER BY ca.ngay_thi, ca.gio_bat_dau, p.ten_phong, t.so_bao_danh",
                    rs -> new ThiSinh(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getString(7)), lichThi, hp);
        }
    }
}