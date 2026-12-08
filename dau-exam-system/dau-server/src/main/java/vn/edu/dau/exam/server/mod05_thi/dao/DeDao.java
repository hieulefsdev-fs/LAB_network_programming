package vn.edu.dau.exam.server.mod05_thi.dao;

import vn.edu.dau.exam.common.dto.ThiDto.CauThi;
import vn.edu.dau.exam.common.dto.ThiDto.PhuongAnThi;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Sql;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Câu hỏi của một bài làm (chi_tiet_bai_lam) hoặc một lượt ôn tập (chi_tiet_on_tap):
 * đọc đề, chuẩn hóa đáp án, chấm điểm (thuật toán 4.4.5) và xáo trộn Fisher-Yates (4.4.3).
 */
public class DeDao {
    public enum Loai {
        BAI_LAM("chi_tiet_bai_lam", "ma_bai_lam"),
        ON_TAP("chi_tiet_on_tap", "ma_luot_on_tap");

        final String bang;
        final String cot;

        Loai(String bang, String cot) {
            this.bang = bang;
            this.cot = cot;
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Fisher-Yates: mọi hoán vị có xác suất như nhau, O(n). */
    public static <T> void xaoTron(List<T> ds) {
        for (int i = ds.size() - 1; i >= 1; i--) {
            int j = RANDOM.nextInt(i + 1);
            T t = ds.get(i);
            ds.set(i, ds.get(j));
            ds.set(j, t);
        }
    }

    public void luuCau(Connection c, Loai l, int id, List<Integer> cauHoi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO " + l.bang + " (" + l.cot + ", ma_cau_hoi, thu_tu_cau) "
                + "VALUES (?, ?, ?)")) {
            for (int i = 0; i < cauHoi.size(); i++) {
                ps.setInt(1, id);
                ps.setInt(2, cauHoi.get(i));
                ps.setInt(3, i + 1);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private record Goc(int maCau, String loai, String noiDung, String anh, String daChon, Boolean dung) {}

    /** Đề theo thứ tự câu. kemDapAn = false: không gửi đáp án đúng, câu điền khuyết không gửi phương án. */
    public List<CauThi> cau(Connection c, Loai l, int id, boolean kemDapAn) throws SQLException {
        List<Goc> goc = Sql.ds(c, "SELECT ch.ma_cau_hoi, ch.loai_cau_hoi, ch.noi_dung, ch.anh_minh_hoa, ct.dap_an_da_chon, "
                + "ct.dung_sai FROM " + l.bang + " ct JOIN cau_hoi ch ON ch.ma_cau_hoi = ct.ma_cau_hoi WHERE ct." + l.cot
                + " = ? ORDER BY ct.thu_tu_cau", rs -> new Goc(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), (Boolean) rs.getObject(6)), id);
        Map<Integer, List<String[]>> pa = new HashMap<>();
        Sql.ds(c, "SELECT pa.ma_cau_hoi, pa.ky_hieu, pa.noi_dung, pa.la_dap_an_dung FROM phuong_an pa WHERE pa.ma_cau_hoi IN "
                + "(SELECT ma_cau_hoi FROM " + l.bang + " WHERE " + l.cot + " = ?) ORDER BY pa.ma_cau_hoi, pa.ky_hieu", rs -> {
            pa.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>())
                    .add(new String[]{rs.getString(2), rs.getString(3), String.valueOf(rs.getBoolean(4))});
            return null;
        }, id);
        List<CauThi> kq = new ArrayList<>();
        for (int i = 0; i < goc.size(); i++) {
            Goc g = goc.get(i);
            List<String[]> p = pa.getOrDefault(g.maCau(), List.of());
            boolean dienKhuyet = "Điền khuyết".equals(g.loai());
            List<PhuongAnThi> hien = new ArrayList<>();
            if (!dienKhuyet) for (String[] x : p) hien.add(new PhuongAnThi(x[0], x[1]));
            String dapAn = null;
            if (kemDapAn) {
                dapAn = dienKhuyet ? (p.isEmpty() ? "" : p.get(0)[1])
                        : String.join(",", p.stream().filter(x -> Boolean.parseBoolean(x[2])).map(x -> x[0]).toList());
            }
            kq.add(new CauThi(i + 1, g.noiDung(), g.loai(), g.anh(), hien, g.daChon(), dapAn, kemDapAn ? g.dung() : null));
        }
        return kq;
    }

    /** Chuẩn hóa đáp án sinh viên gửi lên. Trả về null nếu bỏ chọn. */
    public String chuanHoa(Connection c, Loai l, int id, int thuTu, String dapAn) throws SQLException {
        String loai = Sql.chuoi(c, "SELECT ch.loai_cau_hoi FROM " + l.bang + " ct JOIN cau_hoi ch ON ch.ma_cau_hoi = ct.ma_cau_hoi "
                + "WHERE ct." + l.cot + " = ? AND ct.thu_tu_cau = ?", id, thuTu);
        if (loai == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không có câu số " + thuTu);
        if (dapAn == null || dapAn.isBlank()) return null;
        if ("Điền khuyết".equals(loai)) {
            String s = dapAn.trim();
            if (s.length() > 255) throw new AppException(ErrorCode.E_VALIDATION, "Câu trả lời tối đa 255 ký tự");
            return s;
        }
        String coTheChon = "Đúng/Sai".equals(loai) ? "AB" : "ABCD";
        TreeSet<String> chon = new TreeSet<>();
        for (String x : dapAn.toUpperCase(Locale.ROOT).split(",")) {
            String k = x.trim();
            if (k.isEmpty()) continue;
            if (k.length() != 1 || coTheChon.indexOf(k.charAt(0)) < 0) {
                throw new AppException(ErrorCode.E_VALIDATION, "Đáp án không hợp lệ: " + x);
            }
            chon.add(k);
        }
        if (chon.size() > 1 && !"Nhiều đáp án".equals(loai)) {
            throw new AppException(ErrorCode.E_VALIDATION, "Câu " + loai + " chỉ chọn một phương án");
        }
        return chon.isEmpty() ? null : String.join(",", chon);
    }

    /** So khớp câu điền khuyết: bỏ khoảng trắng thừa, không phân biệt hoa thường. */
    public static String chuanHoaChu(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFC).trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /**
     * Thuật toán 4.4.5: câu đúng khi tập phương án chọn trùng tập phương án đúng; điền khuyết so khớp nội dung
     * đã chuẩn hóa. Ghi dung_sai từng câu, trả về {số câu đúng, tổng số câu}.
     */
    public int[] cham(Connection c, Loai l, int id) throws SQLException {
        record Dong(int thuTu, String loai, String daChon, String dung, String noiDungA) {}
        List<Dong> ds = Sql.ds(c, "SELECT ct.thu_tu_cau, ch.loai_cau_hoi, ct.dap_an_da_chon, "
                + "string_agg(CASE WHEN pa.la_dap_an_dung THEN pa.ky_hieu END, ',' ORDER BY pa.ky_hieu), "
                + "MAX(CASE WHEN pa.ky_hieu = 'A' THEN pa.noi_dung END) FROM " + l.bang + " ct "
                + "JOIN cau_hoi ch ON ch.ma_cau_hoi = ct.ma_cau_hoi LEFT JOIN phuong_an pa ON pa.ma_cau_hoi = ch.ma_cau_hoi "
                + "WHERE ct." + l.cot + " = ? GROUP BY ct.thu_tu_cau, ch.loai_cau_hoi, ct.dap_an_da_chon ORDER BY ct.thu_tu_cau",
                rs -> new Dong(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)), id);
        int dung = 0;
        try (PreparedStatement ps = c.prepareStatement("UPDATE " + l.bang + " SET dung_sai = ? WHERE " + l.cot
                + " = ? AND thu_tu_cau = ?")) {
            for (Dong d : ds) {
                boolean ok;
                if ("Điền khuyết".equals(d.loai())) {
                    ok = d.daChon() != null && chuanHoaChu(d.daChon()).equals(chuanHoaChu(d.noiDungA()));
                } else {
                    ok = d.daChon() != null && d.daChon().equals(d.dung());
                }
                if (ok) dung++;
                ps.setBoolean(1, ok);
                ps.setInt(2, id);
                ps.setInt(3, d.thuTu());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return new int[]{dung, ds.size()};
    }

    /** Điểm thang 10, làm tròn 2 chữ số. */
    public static double diem(int dung, int tong) {
        return tong == 0 ? 0 : Math.round(dung * 1000.0 / tong) / 100.0;
    }
}