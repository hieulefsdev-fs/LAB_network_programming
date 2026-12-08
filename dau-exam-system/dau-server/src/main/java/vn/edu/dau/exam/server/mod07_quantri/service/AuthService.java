package vn.edu.dau.exam.server.mod07_quantri.service;

import org.mindrot.jbcrypt.BCrypt;
import vn.edu.dau.exam.common.dto.auth.DangNhapResponse;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod07_quantri.dao.TaiKhoanDao;
import vn.edu.dau.exam.server.mod07_quantri.model.TaiKhoan;
import vn.edu.dau.exam.server.mod07_quantri.util.Totp;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** MOD-07-01 Đăng nhập và xác thực (mật khẩu bcrypt, khóa tạm sau 5 lần sai, xác thực 2 lớp TOTP, cảnh báo IP lạ). */
public class AuthService {
    public static final int SO_LAN_SAI_TOI_DA = 5;
    public static final int PHUT_KHOA_TAM = 15;

    /** Kết quả đăng nhập: dữ liệu trả client và mã phiên đăng nhập vừa tạo. */
    public record KetQua(DangNhapResponse phanHoi, int maPhien) {}

    private final TaiKhoanDao dao = new TaiKhoanDao();

    public KetQua dangNhap(String ten, String matKhau, String ma2Lop, String ip) throws SQLException {
        if (ten == null || ten.isBlank() || matKhau == null || matKhau.isEmpty()) {
            throw new AppException(ErrorCode.E_VALIDATION, "Nhập tên đăng nhập và mật khẩu");
        }
        try (Connection c = Database.ketNoi()) {
            TaiKhoan tk = dao.timTheoTen(c, ten.trim());
            if (tk == null) throw new AppException(ErrorCode.E_AUTH, "Sai tên đăng nhập hoặc mật khẩu");

            // 1. Tài khoản bị khóa hoặc đang khóa tạm
            if ("Khóa".equals(tk.trangThai())) {
                throw new AppException(ErrorCode.E_AUTH, "Tài khoản đã bị khóa, liên hệ Admin");
            }
            LocalDateTime now = LocalDateTime.now();
            if (tk.khoaTamDen() != null && tk.khoaTamDen().isAfter(now)) {
                throw new AppException(ErrorCode.E_AUTH, "Tài khoản bị khóa tạm đến "
                        + tk.khoaTamDen().format(DateTimeFormatter.ofPattern("HH:mm dd/MM")));
            }

            // 2. Sai mật khẩu: tăng số lần sai, đủ 5 lần thì khóa tạm và tạo cảnh báo
            if (!BCrypt.checkpw(matKhau, tk.matKhauBam())) {
                sai(c, tk, ip, "Sai tên đăng nhập hoặc mật khẩu");
            }

            // 3. Tài khoản bật xác thực 2 lớp thì kiểm tra mã TOTP
            String khoa2Lop = Sql.chuoi(c, "SELECT ma_bi_mat_2_lop FROM tai_khoan WHERE ma_tai_khoan = ? AND bat_xac_thuc_2_lop",
                    tk.maTaiKhoan());
            if (khoa2Lop != null) {
                if (ma2Lop == null || ma2Lop.isBlank()) {
                    throw new AppException(ErrorCode.E_2FA, "Nhập mã xác thực 2 lớp (6 số trên ứng dụng Authenticator)");
                }
                if (!Totp.dung(khoa2Lop, ma2Lop)) sai(c, tk, ip, "Sai mã xác thực 2 lớp");
            }

            // 4. Đúng: đặt lại số lần sai, phát hiện IP lạ, tạo phiên, ghi nhật ký
            dao.capNhatSai(c, tk.maTaiKhoan(), 0, null);
            boolean ipLa = Sql.so(c, "SELECT 1 FROM phien_dang_nhap WHERE ma_tai_khoan = ? LIMIT 1", tk.maTaiKhoan()) != null
                    && Sql.so(c, "SELECT 1 FROM phien_dang_nhap WHERE ma_tai_khoan = ? AND dia_chi_ip = ? LIMIT 1",
                    tk.maTaiKhoan(), ip) == null;
            if (ipLa) {
                dao.taoCanhBao(c, tk.maTaiKhoan(), "IP lạ");
                dao.ghiNhatKy(c, tk.maTaiKhoan(), "Cảnh báo IP lạ", ip, "Đăng nhập từ IP chưa từng dùng");
            }
            int phien = dao.ghiPhien(c, tk.maTaiKhoan(), ip);
            dao.ghiNhatKy(c, tk.maTaiKhoan(), "Đăng nhập", ip, "Phiên " + phien);
            String hoTen = dao.layHoTen(c, tk.maTaiKhoan(), tk.vaiTro());
            return new KetQua(new DangNhapResponse(tk.maTaiKhoan(), tk.tenDangNhap(), tk.vaiTro(), hoTen, now.toString()), phien);
        }
    }

    private void sai(Connection c, TaiKhoan tk, String ip, String thongBao) throws SQLException {
        int sai = tk.soLanSai() + 1;
        LocalDateTime now = LocalDateTime.now();
        dao.ghiNhatKy(c, tk.maTaiKhoan(), "Đăng nhập sai", ip, thongBao + " - lần sai thứ " + sai);
        if (sai >= SO_LAN_SAI_TOI_DA) {
            dao.capNhatSai(c, tk.maTaiKhoan(), 0, now.plusMinutes(PHUT_KHOA_TAM));
            dao.taoCanhBao(c, tk.maTaiKhoan(), "Sai mật khẩu nhiều lần");
            throw new AppException(ErrorCode.E_AUTH, "Sai " + SO_LAN_SAI_TOI_DA + " lần, tài khoản bị khóa tạm "
                    + PHUT_KHOA_TAM + " phút");
        }
        dao.capNhatSai(c, tk.maTaiKhoan(), sai, null);
        throw new AppException(ErrorCode.E_AUTH, thongBao + " (còn " + (SO_LAN_SAI_TOI_DA - sai) + " lần thử)");
    }

    public void dangXuat(int maTk, Integer maPhien, String ip) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            dao.ghiNhatKy(c, maTk, "Đăng xuất", ip, maPhien == null ? null : "Phiên " + maPhien);
            ketThucPhien(c, maPhien);
        }
    }

    public static void ketThucPhien(Connection c, Integer maPhien) throws SQLException {
        if (maPhien == null) return;
        Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Đã kết thúc', thoi_diem_ket_thuc = NOW() "
                + "WHERE ma_phien = ? AND trang_thai = 'Hoạt động'", maPhien);
    }

    /** Phiên bị ngắt (đóng kết nối không đăng xuất). */
    public static void ketThucPhien(Integer maPhien) {
        if (maPhien == null) return;
        try (Connection c = Database.ketNoi()) {
            ketThucPhien(c, maPhien);
        } catch (Exception ignored) {
            // không chặn việc đóng kết nối
        }
    }

    /** Server vừa khởi động: không còn kết nối nào nên mọi phiên Hoạt động cũ coi như đã kết thúc. */
    public static int donPhienCu() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Đã kết thúc', thoi_diem_ket_thuc = NOW() "
                    + "WHERE trang_thai = 'Hoạt động'");
        }
    }
}