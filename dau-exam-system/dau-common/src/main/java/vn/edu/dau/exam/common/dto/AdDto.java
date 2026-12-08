package vn.edu.dau.exam.common.dto;

import java.util.List;

/** Dữ liệu MOD-07 Quản trị hệ thống. */
public final class AdDto {
    private AdDto() {}

    public static final List<String> VAI_TRO = List.of("ADMIN", "GIANG_VIEN", "KHAO_THI", "KHOA", "COI_THI", "DAO_TAO",
            "SINH_VIEN");

    public record TaiKhoan(int maTaiKhoan, String tenDangNhap, String vaiTro, String hoTen, String maSo, String email,
                           String trangThai, String khoaTamDen, boolean bat2Lop, int soLanSai, boolean online) {}

    public record DatLaiMatKhau(int maTaiKhoan, String matKhauMoi) {}

    /** Một dòng file Excel import. lopKhoa: lớp (sinh viên) hoặc ký hiệu khoa (Khoa, cán bộ coi thi). */
    public record ImportTk(int dong, String tenDangNhap, String matKhau, String email, String vaiTro, String maSo,
                           String hoTen, String lopKhoa, String chucVu) {}

    public record ImportYeuCau(int hocKyId, String tenFile, List<ImportTk> ds) {}

    public record MatKhauCap(String tenDangNhap, String matKhau) {}

    public record ImportKetQua(int dotImportId, int soDong, int soThanhCong, List<NhDto.LoiDong> loi,
                               List<MatKhauCap> matKhau) {}

    public record DotImport(int dotImportId, String hocKy, String tenFile, int soDong, int soThanhCong, int soDongLoi,
                            String nguoi, String thoiDiem) {}

    public record NhatKy(int id, String taiKhoan, String hanhDong, String ip, String chiTiet, String thoiDiem) {}

    public record CanhBao(int id, int maTaiKhoan, String taiKhoan, String loai, String thoiDiem, String trangThai,
                          String cachXuLy, String nguoiXuLy) {}

    public record XuLyCanhBao(int canhBaoId, String cachXuLy) {}

    public record Phien(int phienId, int maTaiKhoan, String taiKhoan, String vaiTro, String ip, String batDau,
                        String trangThai, boolean online) {}

    public record SaoLuu(int id, String tenFile, long dungLuong, String thoiDiem, String nguoi, String ketQua) {}

    public record PhucHoi(int id, int banSaoLuuId, String tenFile, String suCo, String thoiDiem, String nguoi,
                          String ketQua) {}

    public record YeuCauPhucHoi(int banSaoLuuId, String suCo) {}

    /** Khóa bí mật TOTP và URI để thêm vào ứng dụng Google Authenticator / Microsoft Authenticator. */
    public record HaiLop(String khoaBiMat, String uri) {}
}