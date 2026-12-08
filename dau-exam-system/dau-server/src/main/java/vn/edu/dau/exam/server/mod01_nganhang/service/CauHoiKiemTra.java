package vn.edu.dau.exam.server.mod01_nganhang.service;

import vn.edu.dau.exam.common.dto.NhDto;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.mod01_nganhang.dao.CauHoiDao;
import vn.edu.dau.exam.server.mod01_nganhang.dao.NganHangDao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Kiểm tra câu hỏi hợp lệ (MOD-01-04 bước 1-3) và lưu / đọc ảnh minh họa trong uploads/anh. */
class CauHoiKiemTra {
    static final int ANH_TOI_DA = 512 * 1024;
    private static final Path THU_MUC_ANH = Path.of("uploads", "anh");

    private final NganHangDao nhDao = new NganHangDao();
    private final CauHoiDao dao = new CauHoiDao();

    /** Trả về mã chương hợp lệ, sai thì ném AppException kèm lý do. */
    int kiemTra(Connection c, int hp, CauHoi q, int boQua) throws SQLException {
        if (q == null || q.noiDung() == null || q.noiDung().isBlank()) throw loi("Thiếu nội dung câu hỏi");
        if (q.noiDung().length() > 5000) throw loi("Nội dung câu hỏi tối đa 5000 ký tự");
        if (!NhDto.LOAI.contains(q.loaiCauHoi())) throw loi("Loại câu không hợp lệ: " + q.loaiCauHoi());
        if (!NhDto.MUC_DO.contains(q.mucDo())) throw loi("Mức độ phải là Nhận biết / Thông hiểu / Vận dụng");
        Integer chuong = q.chuongId();
        if (chuong == null && q.soChuong() != null) chuong = nhDao.chuongTheoSo(c, hp, q.soChuong());
        if (chuong == null) throw loi("Chưa chọn chương hoặc chương " + q.soChuong() + " chưa được tạo");
        Integer hpChuong = nhDao.hocPhanCuaChuong(c, chuong);
        if (hpChuong == null || hpChuong != hp) throw loi("Chương không thuộc học phần này");
        kiemTraPhuongAn(q.loaiCauHoi(), q.phuongAn() == null ? List.of() : q.phuongAn());
        Integer trung = dao.cauTrung(c, hp, q.noiDung(), boQua);
        if (trung != null) throw new AppException(ErrorCode.E_BUSINESS, "Trùng nội dung với câu đã có (mã " + trung + ")");
        return chuong;
    }

    private static void kiemTraPhuongAn(String loai, List<PhuongAn> pa) {
        String kyHieu = switch (loai) {
            case "Đúng/Sai" -> "AB";
            case "Điền khuyết" -> "A";
            default -> "ABCD";
        };
        if (pa.size() != kyHieu.length()) throw loi("Câu " + loai + " cần đúng " + kyHieu.length() + " phương án");
        int dung = 0;
        for (int i = 0; i < pa.size(); i++) {
            PhuongAn p = pa.get(i);
            if (!String.valueOf(kyHieu.charAt(i)).equals(p.kyHieu())) throw loi("Phương án phải theo thứ tự " + kyHieu);
            if (p.noiDung() == null || p.noiDung().isBlank()) throw loi("Phương án " + p.kyHieu() + " chưa có nội dung");
            if (p.noiDung().length() > 1000) throw loi("Phương án " + p.kyHieu() + " tối đa 1000 ký tự");
            if (p.laDapAnDung()) dung++;
        }
        if (dung == 0) throw loi("Chưa chọn đáp án đúng");
        if (dung > 1 && !"Nhiều đáp án".equals(loai)) throw loi("Câu " + loai + " chỉ có một đáp án đúng");
    }

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    String luuAnh(CauHoi q) throws IOException {
        if (q.anhBase64() == null) return null;
        String ten = q.anhMinhHoa() == null ? "" : q.anhMinhHoa().toLowerCase();
        String duoi = ten.endsWith(".png") ? ".png" : ten.endsWith(".gif") ? ".gif"
                : ten.endsWith(".jpg") || ten.endsWith(".jpeg") ? ".jpg" : null;
        if (duoi == null) throw loi("Ảnh phải là file .png, .jpg hoặc .gif");
        byte[] b;
        try {
            b = Base64.getDecoder().decode(q.anhBase64());
        } catch (IllegalArgumentException e) {
            throw loi("Dữ liệu ảnh không hợp lệ");
        }
        if (b.length > ANH_TOI_DA) throw loi("Ảnh tối đa 512 KB");
        Files.createDirectories(THU_MUC_ANH);
        String tenMoi = UUID.randomUUID() + duoi;
        Files.write(THU_MUC_ANH.resolve(tenMoi), b);
        return tenMoi;
    }

    Map<String, String> layAnh(String ten) throws IOException {
        if (ten == null || !ten.matches("[0-9a-f-]{36}\\.(png|jpg|gif)")) throw loi("Tên ảnh không hợp lệ");
        Path p = THU_MUC_ANH.resolve(ten);
        if (!Files.exists(p)) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy ảnh " + ten);
        return Map.of("ten", ten, "base64", Base64.getEncoder().encodeToString(Files.readAllBytes(p)));
    }
}