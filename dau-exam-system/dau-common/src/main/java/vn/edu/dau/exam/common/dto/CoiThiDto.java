package vn.edu.dau.exam.common.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Dữ liệu MOD-02-06 (xếp phòng), MOD-03 (phân công coi thi) và MOD-05-02, 05-06 (phát mã, giám sát). */
public final class CoiThiDto {
    private CoiThiDto() {}

    public record ThiSinh(int thiSinhId, String soBaoDanh, String mssv, String hoTen, String lop, String phong,
                          String ca) {}

    public record Khoa(int khoaId, String kyHieu, String ten) {
        @Override public String toString() { return kyHieu + " - " + ten; }
    }

    public record YeuCau(int yeuCauId, int lichThiId, String lichThi, int khoaId, String khoa, int soCanBoMoiPhong,
                         int soCanBoConThieu, String trangThai, String phanHoi, String nguoiPhanCong,
                         String thoiDiemXacNhan, int soPhong, int soPhanCong) {}

    public record GuiYeuCau(int lichThiId, int khoaId, int soCanBoMoiPhong) {}

    /** Một dòng phân công. canBoId null = chỗ còn thiếu cán bộ. */
    public record PhanCong(Integer phanCongId, int yeuCauId, int phongCaId, LocalDate ngay, LocalTime gioBatDau,
                           LocalTime gioKetThuc, String phong, String hocPhan, Integer canBoId, String canBo,
                           String cach, String lyDo) {}

    public record CanBo(int canBoId, String maSo, String hoTen, int soBuoiCoi, String lichDay) {
        @Override public String toString() { return maSo + " - " + hoTen + " (" + soBuoiCoi + " buổi coi)"; }
    }

    public record DoiCanBo(int phanCongId, int canBoMoiId, String lyDo) {}

    public record ThemCanBo(int yeuCauId, int phongCaId, int canBoId, String lyDo) {}

    public record DuyetPhanCong(int yeuCauId, boolean dongY, String phanHoi) {}

    /** Phòng thi của ca dùng cho phát mã và giám sát. */
    public record PhongGs(int phongCaId, int caThiId, String lichThi, String hocPhan, LocalDate ngay, LocalTime gioBatDau,
                          LocalTime gioKetThuc, String phong, String maCode, String thoiDiemPhatMa, int soThiSinh,
                          int dangLam, int daKetThuc, String canBo, boolean daCongBo) {}

    public record ThiSinhGs(int thiSinhId, String soBaoDanh, String mssv, String hoTen, boolean online, Integer baiLamId,
                            String trangThai, int soDaLam, int soCau, String batDau, String ketThuc, Integer bienBanId,
                            String viPham, String daKy) {}

    public record DungBai(int baiLamId, String noiDung) {}

    /** Lịch coi thi của một cán bộ (sau khi Phòng Khảo thí xác nhận). */
    public record LichCoi(int phongCaId, String lichThi, String hocPhan, LocalDate ngay, LocalTime gioBatDau,
                          LocalTime gioKetThuc, String phong, String toaNha, String canBoCung, String trangThai) {}
}