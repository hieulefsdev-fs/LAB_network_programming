package vn.edu.dau.exam.server.mod02_tochuc.service;

import vn.edu.dau.exam.common.dto.ToChucDto.CaThi;
import vn.edu.dau.exam.common.dto.ToChucDto.CaThiLuu;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod02_tochuc.dao.ToChucDao;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** MOD-02-04 ca thi và phòng thi, MOD-02-05 gửi danh sách thi sang Phòng Đào tạo. */
public class ToChucService {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ToChucDao dao = new ToChucDao();

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    // ---------- MOD-02-04 ----------
    public List<CaThi> luuCaThi(CaThiLuu ca) throws SQLException {
        if (ca.ngayThi() == null || ca.gioBatDau() == null || ca.gioKetThuc() == null) throw loi("Nhập ngày thi và giờ thi");
        if (!ca.gioKetThuc().isAfter(ca.gioBatDau())) throw loi("Giờ kết thúc phải sau giờ bắt đầu");
        List<Integer> phong = ca.phongIds() == null ? List.of() : List.copyOf(new LinkedHashSet<>(ca.phongIds()));
        if (phong.isEmpty()) throw loi("Chọn ít nhất một phòng thi");
        int boQua = ca.caThiId() == null ? 0 : ca.caThiId();
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            long[] de = dao.thongTinDe(c, ca.deThiId());
            if (de == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy đề thi");
            LocalDate tu = LocalDate.ofEpochDay(de[3]), den = LocalDate.ofEpochDay(de[4]);
            if (ca.ngayThi().isBefore(tu) || ca.ngayThi().isAfter(den)) {
                throw loi("Ngày thi phải nằm trong lịch thi (" + tu.format(NGAY) + " - " + den.format(NGAY) + ")");
            }
            long phut = Duration.between(ca.gioBatDau(), ca.gioKetThuc()).toMinutes();
            if (phut < de[1]) throw loi("Khung giờ " + phut + " phút ngắn hơn thời lượng đề thi " + de[1] + " phút");
            if (boQua > 0 && dao.soThiSinhCuaCa(c, boQua) > 0) throw nghiepVu("Ca thi đã xếp thí sinh, không sửa được");
            // Bước 2: phòng trùng khung giờ với ca khác
            for (int p : phong) {
                String trung = dao.phongTrung(c, p, ca.ngayThi(), ca.gioBatDau(), ca.gioKetThuc(), boQua);
                if (trung != null) throw nghiepVu("Phòng " + trung + " đã dùng trùng khung giờ, chọn phòng hoặc giờ khác");
            }
            // Bước 3: tổng sức chứa (ca này + các ca khác của cùng đề) phải đủ chỗ
            int sucChua = dao.sucChua(c, phong) + dao.sucChuaCaKhac(c, ca.deThiId(), boQua);
            if (sucChua < de[2]) {
                throw nghiepVu("Thiếu chỗ: học phần cần " + de[2] + " chỗ, các phòng đã chọn chỉ có " + sucChua + " chỗ");
            }
            int id;
            if (ca.caThiId() == null) {
                id = Sql.so(c, "INSERT INTO ca_thi (ma_de_thi, ngay_thi, gio_bat_dau, gio_ket_thuc) VALUES (?, ?, ?, ?) "
                        + "RETURNING ma_ca_thi", ca.deThiId(), Date.valueOf(ca.ngayThi()), Time.valueOf(ca.gioBatDau()),
                        Time.valueOf(ca.gioKetThuc()));
            } else {
                id = ca.caThiId();
                Sql.capNhat(c, "UPDATE ca_thi SET ma_de_thi = ?, ngay_thi = ?, gio_bat_dau = ?, gio_ket_thuc = ? WHERE ma_ca_thi = ?",
                        ca.deThiId(), Date.valueOf(ca.ngayThi()), Time.valueOf(ca.gioBatDau()), Time.valueOf(ca.gioKetThuc()), id);
                Sql.capNhat(c, "DELETE FROM phong_thi_ca WHERE ma_ca_thi = ?", id);
            }
            for (int p : phong) Sql.capNhat(c, "INSERT INTO phong_thi_ca (ma_ca_thi, ma_phong) VALUES (?, ?)", id, p);
            c.commit();
            return dao.dsCaThi(c, (int) de[0]);
        }
    }

    public List<CaThi> xoaCaThi(int caThiId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Integer lich = Sql.so(c, "SELECT d.ma_lich_thi FROM ca_thi ca JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi "
                    + "WHERE ca.ma_ca_thi = ?", caThiId);
            if (lich == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy ca thi");
            if (dao.soThiSinhCuaCa(c, caThiId) > 0) throw nghiepVu("Ca thi đã xếp thí sinh, không xóa được");
            c.setAutoCommit(false);
            Sql.capNhat(c, "DELETE FROM phong_thi_ca WHERE ma_ca_thi = ?", caThiId);
            Sql.capNhat(c, "DELETE FROM ca_thi WHERE ma_ca_thi = ?", caThiId);
            c.commit();
            return dao.dsCaThi(c, lich);
        }
    }

    // ---------- MOD-02-05 ----------
    /** Tạo danh sách thi (lịch thi, học phần) gồm các sinh viên đăng ký học phần, gửi Phòng Đào tạo (DF-03). */
    public Map<String, Object> guiDanhSach(int lichThi, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            if (Sql.so(c, "SELECT 1 FROM de_thi WHERE ma_lich_thi = ? AND ma_hoc_phan = ?", lichThi, hp) == null) {
                throw nghiepVu("Lịch thi chưa có đề thi cho học phần này");
            }
            if (Sql.so(c, "SELECT 1 FROM danh_sach_thi WHERE ma_lich_thi = ? AND ma_hoc_phan = ?", lichThi, hp) != null) {
                throw nghiepVu("Danh sách thi của học phần này đã gửi Phòng Đào tạo");
            }
            int soSv = dao.sinhVien(c, lichThi, hp).size();
            if (soSv == 0) throw nghiepVu("Học phần không có sinh viên đăng ký trong học kỳ này");
            c.setAutoCommit(false);
            Sql.capNhat(c, "INSERT INTO danh_sach_thi (ma_lich_thi, ma_hoc_phan) VALUES (?, ?)", lichThi, hp);
            String ten = Sql.chuoi(c, "SELECT h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan || ' (' || l.ten_lich_thi || ')' "
                    + "FROM hoc_phan h, lich_thi l WHERE h.ma_hoc_phan = ? AND l.ma_lich_thi = ?", hp, lichThi);
            ThongBao.guiVaiTro(c, "DAO_TAO", "Danh sách thi chờ xét điều kiện",
                    "Phòng Khảo thí gửi danh sách " + soSv + " sinh viên học phần " + ten + ", chờ xét điều kiện dự thi");
            c.commit();
            return Map.of("soSinhVien", soSv);
        }
    }
}