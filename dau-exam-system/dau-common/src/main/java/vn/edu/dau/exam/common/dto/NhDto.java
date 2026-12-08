package vn.edu.dau.exam.common.dto;

import java.util.List;

/** Dữ liệu trao đổi của MOD-01 Ngân hàng câu hỏi. */
public final class NhDto {
    private NhDto() {}

    public static final List<String> LOAI = List.of("Một đáp án", "Nhiều đáp án", "Đúng/Sai", "Điền khuyết");
    public static final List<String> MUC_DO = List.of("Nhận biết", "Thông hiểu", "Vận dụng");

    public record HocPhan(int hocPhanId, String kyHieu, String ten, int soTinChi, String hocKy) {
        @Override public String toString() { return kyHieu + " - " + ten; }
    }

    public record ChiTieu(int nganHangId, int hocPhanId, boolean laHocPhanMoi, int chiTieu, int soCauCu,
                          int soCauMoi, int soCauNhap, int soCauConThieu, String trangThai, String thoiDiemGui) {}

    public record Chuong(Integer chuongId, int hocPhanId, int soChuong, String tenChuong, int soCauHoi) {
        @Override public String toString() { return "Chương " + soChuong + ". " + tenChuong; }
    }

    public record PhuongAn(String kyHieu, String noiDung, boolean laDapAnDung) {}

    /** anhBase64 chỉ có khi client gửi ảnh mới lên. */
    public record CauHoi(Integer cauHoiId, Integer nganHangId, Integer chuongId, Integer soChuong, String noiDung,
                         String loaiCauHoi, String mucDo, String anhMinhHoa, String anhBase64, Integer namBoSung,
                         String trangThai, List<PhuongAn> phuongAn) {}

    public record ImportDong(int dong, CauHoi cauHoi) {}

    public record ImportYeuCau(int nganHangId, List<ImportDong> ds) {}

    public record LoiDong(int dong, String lyDo) {}

    public record ImportKetQua(int soThanhCong, List<LoiDong> loi, ChiTieu chiTieu) {}
}