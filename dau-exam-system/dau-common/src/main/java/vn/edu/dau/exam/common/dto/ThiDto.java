package vn.edu.dau.exam.common.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** Dữ liệu MOD-05 (thi) và MOD-06 (ôn tập) phía sinh viên. Đề gửi cho máy thi không kèm đáp án đúng. */
public final class ThiDto {
    private ThiDto() {}

    /** MOD-05-01: một dòng lịch thi của sinh viên; duDieuKien = false thì có lyDo, không có phòng. */
    public record LichThiSv(Integer thiSinhId, Integer phongCaId, String hocPhan, String lichThi, LocalDate ngayThi,
                            LocalTime gioBatDau, LocalTime gioKetThuc, int thoiLuongPhut, String phong, String soBaoDanh,
                            boolean duDieuKien, String lyDo, boolean daPhatMa, String trangThaiBai) {}

    public record PhuongAnThi(String kyHieu, String noiDung) {}

    /** Một câu trong đề. dapAnDung, dung chỉ có khi xem lại (ôn tập đã chấm, phúc khảo). */
    public record CauThi(int thuTu, String noiDung, String loai, String anh, List<PhuongAnThi> phuongAn, String daChon,
                         String dapAnDung, Boolean dung) {}

    public record BaiThi(int baiLamId, String hocPhan, String soBaoDanh, String hoTen, LocalDateTime batDau,
                         LocalDateTime hanNop, LocalDateTime gioServer, List<CauThi> cau) {}

    public record VaoThi(int thiSinhId, String maCode) {}

    public record LuuDapAn(int baiLamId, int thuTu, String dapAn) {}

    /** EVENT BAI_LAM_KET_THUC gửi tới máy sinh viên. */
    public record KetThuc(int baiLamId, String cachKetThuc, String thongBao) {}

    /** EVENT PHONG_MO: cán bộ coi thi đã phát mã cho phòng. */
    public record PhongMo(int phongCaId, String phong, String hocPhan) {}

    /** MOD-05-07: điểm đã công bố của sinh viên. */
    public record KetQuaSv(int baiLamId, String hocPhan, String lichThi, Double diemThi, String ghiChu, String capNhat,
                           String phucKhao, String phanHoi) {}

    public record GuiPhucKhao(int baiLamId, String lyDo) {}

    // ---------- MOD-06 Ôn tập ----------
    public record HocPhanOn(int hocPhanId, String hocPhan, int soCau) {
        @Override public String toString() { return hocPhan + " (" + soCau + " câu)"; }
    }

    public record LuotOn(int luotId, String hocPhan, int soCau, int soCauDung, String batDau, String ketThuc) {}

    public record DeOn(int luotId, String hocPhan, List<CauThi> cau) {}

    public record NopOn(int luotId, Map<Integer, String> dapAn) {}
}