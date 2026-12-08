package vn.edu.dau.exam.client.ui.gv;

import vn.edu.dau.exam.common.dto.NhDto;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.ImportDong;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** MOD-01-05: chuyển các dòng của file Excel mẫu thành câu hỏi để gửi server. */
final class ImportCauHoi {
    static final List<String> TIEU_DE = List.of("Chương (số)", "Loại câu", "Mức độ", "Nội dung câu hỏi",
            "A", "B", "C", "D", "Đáp án đúng");

    record KetQua(List<ImportDong> ds, List<LoiDong> loi) {}

    private ImportCauHoi() {}

    static List<List<String>> fileMau() {
        return List.of(TIEU_DE,
                List.of("1", "Một đáp án", "Nhận biết", "Giao thức nào hoạt động ở tầng giao vận?", "HTTP", "TCP", "IP", "ARP", "B"),
                List.of("1", "Nhiều đáp án", "Thông hiểu", "Những giao thức nào dùng TCP?", "HTTP", "DNS qua UDP", "FTP", "SMTP", "A,C,D"),
                List.of("2", "Đúng/Sai", "Nhận biết", "UDP đảm bảo gói tin đến đúng thứ tự.", "", "", "", "", "Sai"),
                List.of("2", "Điền khuyết", "Vận dụng", "Cổng mặc định của HTTPS là ....", "", "", "", "", "443"));
    }

    /** Dòng 1 là tiêu đề, bỏ qua dòng trống. Dòng sai được đưa vào danh sách lỗi kèm số dòng Excel. */
    static KetQua doc(List<List<String>> rows) {
        List<ImportDong> ds = new ArrayList<>();
        List<LoiDong> loi = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> r = rows.get(i);
            if (r.stream().allMatch(String::isBlank)) continue;
            try {
                ds.add(new ImportDong(i + 1, dong(r)));
            } catch (IllegalArgumentException e) {
                loi.add(new LoiDong(i + 1, e.getMessage()));
            }
        }
        return new KetQua(ds, loi);
    }

    private static CauHoi dong(List<String> r) {
        int so;
        try {
            so = Integer.parseInt(o(r, 0));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cột Chương phải là số chương");
        }
        String loai = o(r, 1).isEmpty() ? "Một đáp án" : tim(NhDto.LOAI, o(r, 1), "Loại câu không hợp lệ: " + o(r, 1));
        String muc = tim(NhDto.MUC_DO, o(r, 2), "Mức độ phải là Nhận biết / Thông hiểu / Vận dụng");
        String dapAn = o(r, 8).toUpperCase(Locale.ROOT);
        List<PhuongAn> pa = new ArrayList<>();
        switch (loai) {
            case "Đúng/Sai" -> {
                boolean dung = List.of("A", "ĐÚNG", "DUNG", "Đ", "TRUE").contains(dapAn);
                if (!dung && !List.of("B", "SAI", "S", "FALSE").contains(dapAn)) {
                    throw new IllegalArgumentException("Đáp án câu Đúng/Sai phải là Đúng hoặc Sai");
                }
                pa.add(new PhuongAn("A", "Đúng", dung));
                pa.add(new PhuongAn("B", "Sai", !dung));
            }
            case "Điền khuyết" -> {
                String d = !o(r, 8).isEmpty() ? o(r, 8) : o(r, 4);
                if (d.isEmpty()) throw new IllegalArgumentException("Thiếu đáp án cho câu điền khuyết");
                pa.add(new PhuongAn("A", d, true));
            }
            default -> {
                if (dapAn.isEmpty()) throw new IllegalArgumentException("Thiếu cột Đáp án đúng (A, B, C hoặc D)");
                for (int i = 0; i < 4; i++) {
                    String k = String.valueOf("ABCD".charAt(i));
                    pa.add(new PhuongAn(k, o(r, 4 + i), List.of(dapAn.split("[,; ]+")).contains(k)));
                }
            }
        }
        return new CauHoi(null, null, null, so, o(r, 3), loai, muc, null, null, null, null, pa);
    }

    private static String o(List<String> r, int i) { return i < r.size() && r.get(i) != null ? r.get(i).trim() : ""; }

    private static String tim(List<String> ds, String s, String loi) {
        for (String x : ds) if (x.equalsIgnoreCase(s.trim())) return x;
        throw new IllegalArgumentException(loi);
    }
}