package vn.edu.dau.exam.common.dto;

import java.time.LocalDate;
import java.util.List;

/** Dữ liệu trao đổi của MOD-02 (Phòng Khảo thí). */
public final class KtDto {
    private KtDto() {}

    public static final List<String> LOAI_LICH = List.of("Giữa kỳ", "Cuối kỳ", "Thi lại");
    public static final List<String> CACH_TAO_DE = List.of("Random", "GV duyệt");

    /** Thống kê câu đã gửi của một học phần (MOD-02-01). */
    public record NganHangTk(int hocPhanId, String kyHieu, String ten, int soGiangVien, int soCauDaGui,
                             int nhanBiet, int thongHieu, int vanDung, int soCauNhap, String lanGuiCuoi) {}

    /** Ngân hàng của từng giảng viên trong học phần. */
    public record NganHangGv(int nganHangId, String giangVien, String trangThai, int soCauDaGui, int soCauNhap,
                             int chiTieu, String thoiDiemGui) {}

    public record YeuCauBoSung(int nganHangId, int soCau, String ghiChu) {}

    public record HocKy(int hocKyId, String ten, LocalDate batDau, LocalDate ketThuc) {
        @Override public String toString() { return ten; }
    }

    public record LichThi(Integer lichThiId, int hocKyId, String hocKy, String tenLichThi, String loai,
                          LocalDate tuNgay, LocalDate denNgay, String nguoiTao, int soDeThi) {
        @Override public String toString() { return tenLichThi; }
    }

    public record KhoCau(int nhanBiet, int thongHieu, int vanDung) {}

    public record DeThi(Integer deThiId, int lichThiId, int hocPhanId, String hocPhan, String cachTaoDe, int soCau,
                        int thoiLuongPhut, int tiLeNhanBiet, int tiLeThongHieu, int tiLeVanDung, int soCaThi) {}

    /** Số câu mỗi mức độ theo tỉ lệ (làm tròn, phần dư dồn vào Vận dụng). */
    public static int[] phanBo(int soCau, int nb, int th, int vd) {
        int a = (int) Math.round(soCau * nb / 100.0);
        int b = (int) Math.round(soCau * th / 100.0);
        if (vd == 0) b = soCau - a;
        int c = soCau - a - b;
        if (c < 0) { b += c; c = 0; }
        return new int[]{a, b, c};
    }
}