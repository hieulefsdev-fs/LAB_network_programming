package vn.edu.dau.exam.common.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Dữ liệu ca thi, phòng thi (MOD-02-04) và danh sách thi (MOD-02-05, MOD-04). */
public final class ToChucDto {
    private ToChucDto() {}

    public record Phong(int phongId, String tenPhong, String toaNha, int sucChua) {
        @Override public String toString() { return tenPhong + " - " + toaNha + " (" + sucChua + " chỗ)"; }
    }

    public record PhongCa(int phongCaId, int phongId, String tenPhong, int sucChua, int soThiSinh) {}

    /** canCho: số sinh viên cần chỗ của học phần (số đăng ký, hoặc số Đủ điều kiện nếu đã xét). */
    public record CaThi(Integer caThiId, int deThiId, String hocPhan, LocalDate ngayThi, LocalTime gioBatDau,
                        LocalTime gioKetThuc, int thoiLuongPhut, int canCho, List<PhongCa> phong) {}

    public record CaThiLuu(Integer caThiId, int deThiId, LocalDate ngayThi, LocalTime gioBatDau, LocalTime gioKetThuc,
                           List<Integer> phongIds) {}

    /** Một dòng danh sách thi theo (lịch thi, học phần). danhSachId null = Khảo thí chưa gửi Đào tạo. */
    public record DanhSach(Integer danhSachId, int lichThiId, String lichThi, int hocPhanId, String hocPhan, int soDangKy,
                           int soDu, int soKhongDu, String thoiDiemXet, String thoiDiemXacNhan, String nguoiXacNhan,
                           String thoiDiemGuiKt) {
        public String trangThai() {
            if (danhSachId == null) return "Chưa gửi Đào tạo";
            if (thoiDiemGuiKt != null) return "Đào tạo đã gửi lại (chính thức)";
            if (thoiDiemXacNhan != null) return "Đã xác nhận";
            if (thoiDiemXet != null) return "Đã xét điều kiện";
            return "Đã gửi, chờ Đào tạo xét";
        }
    }

    /** Sinh viên trong danh sách thi, kèm kết quả xét điều kiện nếu đã xét. */
    public record SinhVienDs(int dangKyId, String mssv, String hoTen, String lop, boolean daNopHocPhi, int soBuoiVang,
                             int tongSoBuoi, Double diemQuaTrinh, Integer xetId, String ketQua, String lyDo,
                             boolean ngoaiLe, String ghiChu) {}
}