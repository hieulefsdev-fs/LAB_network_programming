package vn.edu.dau.exam.common.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Dữ liệu sau thi: MOD-02-08, MOD-04-04, MOD-04-05, phúc khảo. */
public final class KetQuaDto {
    private KetQuaDto() {}

    public static final List<String> HINH_THUC = List.of("Hủy kết quả", "Điểm 0", "Kỷ luật");

    public record CaKetQua(int caThiId, String lichThi, String hocPhan, LocalDate ngay, LocalTime gioBatDau,
                           LocalTime gioKetThuc, int soThiSinh, int soDaKetThuc, int soDangLam, int soBienBan,
                           String thoiDiemGuiDiem, boolean daCongBo) {}

    public record BaiLamKq(int baiLamId, String soBaoDanh, String mssv, String hoTen, String phong, String cachKetThuc,
                           Double diem, String viPham, String guiDiem) {}

    public record DonPhucKhao(int donId, int baiLamId, String mssv, String hoTen, String hocPhan, Double diem,
                              String lyDo, String thoiDiemGui, String trangThai, String phanHoi) {}

    public record XemBai(int baiLamId, String hocPhan, String mssv, String hoTen, Double diem, int soCauDung,
                         List<ThiDto.CauThi> cau) {}

    public record XuLyPhucKhao(int donId, String phanHoi, boolean chamLai) {}

    public record BienBan(int bienBanId, int baiLamId, String mssv, String hoTen, String hocPhan, String phong,
                          String canBo, String noiDung, String thoiDiemLap, String thoiDiemKy, String thoiDiemGui,
                          Double diem, String hinhThuc, String thoiDiemXuLy) {}

    public record XuLyViPham(int bienBanId, String hinhThuc) {}

    /** Điểm đã nhận từ Phòng Khảo thí và trạng thái cập nhật kết quả học tập. */
    public record KetQuaDt(int baiLamId, String mssv, String hoTen, String hocPhan, Double diemBai, String cachKetThuc,
                           String viPham, Double diemThi, String capNhat, String trangThai) {}
}