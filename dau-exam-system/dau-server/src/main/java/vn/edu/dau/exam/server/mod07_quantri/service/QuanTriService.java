package vn.edu.dau.exam.server.mod07_quantri.service;

import org.mindrot.jbcrypt.BCrypt;
import vn.edu.dau.exam.common.dto.AdDto;
import vn.edu.dau.exam.common.dto.AdDto.CanhBao;
import vn.edu.dau.exam.common.dto.AdDto.DotImport;
import vn.edu.dau.exam.common.dto.AdDto.HaiLop;
import vn.edu.dau.exam.common.dto.AdDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.AdDto.ImportTk;
import vn.edu.dau.exam.common.dto.AdDto.ImportYeuCau;
import vn.edu.dau.exam.common.dto.AdDto.MatKhauCap;
import vn.edu.dau.exam.common.dto.AdDto.NhatKy;
import vn.edu.dau.exam.common.dto.AdDto.Phien;
import vn.edu.dau.exam.common.dto.AdDto.TaiKhoan;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.core.ConnectionManager;
import vn.edu.dau.exam.server.core.SuKien;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod07_quantri.dao.TaiKhoanDao;
import vn.edu.dau.exam.server.mod07_quantri.util.Totp;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** MOD-07-02 import tài khoản, 07-03 khóa / mở khóa / đặt lại mật khẩu, 07-04 nhật ký và cảnh báo, xác thực 2 lớp. */
public class QuanTriService {
    private static final String KY_TU_MK = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final TaiKhoanDao dao = new TaiKhoanDao();

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    public static int quanTriVien(Connection c, int maTk) throws SQLException {
        Integer q = Sql.so(c, "SELECT ma_quan_tri_vien FROM quan_tri_vien WHERE ma_tai_khoan = ?", maTk);
        if (q == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ quản trị viên");
        return q;
    }

    /** Ghi nhật ký thao tác của Admin (MOD-07-03 bước 3). Nhật ký chỉ ghi thêm. */
    public static void nhatKy(Connection c, int maTk, String hanhDong, String ip, String chiTiet) throws SQLException {
        new TaiKhoanDao().ghiNhatKy(c, maTk, hanhDong, ip, chiTiet);
    }

    private static String taoMatKhau() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) sb.append(KY_TU_MK.charAt(RANDOM.nextInt(KY_TU_MK.length())));
        return sb.toString();
    }

    // ---------- Tài khoản ----------
    public List<TaiKhoan> dsTaiKhoan(String tuKhoa, String vaiTro) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT t.ma_tai_khoan, t.ten_dang_nhap, t.vai_tro, COALESCE(gv.ho_va_ten, kt.ho_va_ten, kh.ho_va_ten, "
                    + "ct.ho_va_ten, dt.ho_va_ten, sv.ho_va_ten, qt.ho_va_ten), COALESCE(gv.ma_so_giang_vien, kt.ma_so_can_bo, "
                    + "kh.ma_so_can_bo, ct.ma_so_can_bo, dt.ma_so_can_bo, sv.ma_so_sinh_vien, qt.ma_so_can_bo), t.email, t.trang_thai, "
                    + "t.khoa_tam_den, t.bat_xac_thuc_2_lop, t.so_lan_sai FROM tai_khoan t "
                    + "LEFT JOIN giang_vien gv ON gv.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN can_bo_khao_thi kt ON kt.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN can_bo_khoa kh ON kh.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN can_bo_coi_thi ct ON ct.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN can_bo_dao_tao dt ON dt.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN sinh_vien sv ON sv.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN quan_tri_vien qt ON qt.ma_tai_khoan = t.ma_tai_khoan "
                    + "WHERE (? = '' OR t.vai_tro = ?) AND (? = '' OR lower(t.ten_dang_nhap) LIKE ? OR lower(COALESCE(gv.ho_va_ten, "
                    + "kt.ho_va_ten, kh.ho_va_ten, ct.ho_va_ten, dt.ho_va_ten, sv.ho_va_ten, qt.ho_va_ten, '')) LIKE ? "
                    + "OR lower(COALESCE(sv.ma_so_sinh_vien, '')) LIKE ?) ORDER BY t.vai_tro, t.ten_dang_nhap LIMIT 1000",
                    rs -> new TaiKhoan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getString(7), Sql.tg(rs.getTimestamp(8)), rs.getBoolean(9), rs.getInt(10),
                            SuKien.dangOnline(rs.getInt(1))),
                    vaiTro == null ? "" : vaiTro, vaiTro == null ? "" : vaiTro, k, "%" + k + "%", "%" + k + "%", "%" + k + "%");
        }
    }

    /**
     * Admin thêm một tài khoản lẻ (ngoài đợt import), cùng quy tắc kiểm tra với import.
     * Trả về mật khẩu sinh tự động nếu để trống, ngược lại null.
     */
    public String themTaiKhoan(int maAdmin, String ip, ImportTk r) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            quanTriVien(c, maAdmin);
            String mk = taoTaiKhoan(c, null, r);
            nhatKy(c, maAdmin, "Thêm tài khoản", ip, r.tenDangNhap().trim() + " (" + r.vaiTro() + ")");
            c.commit();
            return mk;
        }
    }

    /** Đổi trạng thái Hoạt động / Khóa (không xóa tài khoản). Khóa thì đóng các phiên đang mở. */
    public String khoa(int maAdmin, String ip, int maTk, boolean khoa) throws SQLException {
        if (maTk == maAdmin && khoa) throw nghiepVu("Không tự khóa tài khoản đang dùng");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            if (khoa) {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Khóa' WHERE ma_tai_khoan = ?", maTk);
                Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() "
                        + "WHERE ma_tai_khoan = ? AND trang_thai = 'Hoạt động'", maTk);
            } else {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Hoạt động', so_lan_sai = 0, khoa_tam_den = NULL WHERE ma_tai_khoan = ?", maTk);
            }
            nhatKy(c, maAdmin, khoa ? "Khóa tài khoản" : "Mở khóa tài khoản", ip, ten);
            c.commit();
            if (khoa) ConnectionManager.get().buocDangXuat(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk,
                    "Tài khoản đã bị Admin khóa");
            return (khoa ? "Đã khóa " : "Đã mở khóa ") + ten;
        }
    }

    /** Lưu giá trị băm mới; để trống thì sinh mật khẩu ngẫu nhiên và trả về cho Admin. */
    public String datLaiMatKhau(int maAdmin, String ip, AdDto.DatLaiMatKhau d) throws SQLException {
        String mk = d.matKhauMoi() == null || d.matKhauMoi().isBlank() ? taoMatKhau() : d.matKhauMoi();
        if (mk.length() < 6 || mk.length() > 72) throw loi("Mật khẩu từ 6 đến 72 ký tự");
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", d.maTaiKhoan());
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            Sql.capNhat(c, "UPDATE tai_khoan SET mat_khau_bam = ?, so_lan_sai = 0, khoa_tam_den = NULL WHERE ma_tai_khoan = ?",
                    BCrypt.hashpw(mk, BCrypt.gensalt(10)), d.maTaiKhoan());
            nhatKy(c, maAdmin, "Đặt lại mật khẩu", ip, ten);
            return mk;
        }
    }

    // ---------- MOD-07-02 Import ----------
    public List<HocKy> dsHocKy() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT ma_hoc_ky, ten_hoc_ky || ' ' || nam_hoc, ngay_bat_dau, ngay_ket_thuc FROM hoc_ky ORDER BY ngay_bat_dau DESC",
                    rs -> new HocKy(rs.getInt(1), rs.getString(2), rs.getDate(3).toLocalDate(), rs.getDate(4).toLocalDate()));
        }
    }

    public List<DotImport> dsDotImport() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT d.ma_dot_import, h.ten_hoc_ky || ' ' || h.nam_hoc, d.ten_file_excel, d.so_dong, d.so_tao_thanh_cong, "
                    + "d.so_dong_loi, q.ho_va_ten, d.thoi_diem_import FROM dot_import d JOIN hoc_ky h ON h.ma_hoc_ky = d.ma_hoc_ky "
                    + "JOIN quan_tri_vien q ON q.ma_quan_tri_vien = d.ma_quan_tri_vien ORDER BY d.ma_dot_import DESC",
                    rs -> new DotImport(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5), rs.getInt(6),
                            rs.getString(7), Sql.tg(rs.getTimestamp(8))));
        }
    }

    /**
     * Tạo đợt import, đọc từng dòng: kiểm tra trùng tên đăng nhập, mã số; tạo tài khoản và hồ sơ theo vai trò.
     * Mỗi dòng một savepoint nên dòng lỗi không ảnh hưởng dòng khác. Ghi số dòng, số tạo thành công, số lỗi.
     */
    public ImportKetQua importTaiKhoan(int maAdmin, String ip, ImportYeuCau y) throws SQLException {
        if (y.ds() == null || y.ds().isEmpty()) throw loi("File không có dòng dữ liệu");
        if (y.ds().size() > 5000) throw loi("Tối đa 5000 dòng mỗi lần import");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int qtv = quanTriVien(c, maAdmin);
            if (Sql.so(c, "SELECT 1 FROM hoc_ky WHERE ma_hoc_ky = ?", y.hocKyId()) == null) throw loi("Chưa chọn học kỳ");
            int dot = Sql.so(c, "INSERT INTO dot_import (ma_hoc_ky, ma_quan_tri_vien, ten_file_excel, so_dong) VALUES (?, ?, ?, ?) "
                    + "RETURNING ma_dot_import", y.hocKyId(), qtv, y.tenFile() == null ? "import.xlsx" : y.tenFile(), y.ds().size());
            List<LoiDong> loi = new ArrayList<>();
            List<MatKhauCap> mk = new ArrayList<>();
            int ok = 0;
            for (ImportTk r : y.ds()) {
                Savepoint sp = c.setSavepoint();
                try {
                    String matKhau = taoTaiKhoan(c, dot, r);
                    c.releaseSavepoint(sp);
                    ok++;
                    if (matKhau != null) mk.add(new MatKhauCap(r.tenDangNhap().trim(), matKhau));
                } catch (AppException e) {
                    c.rollback(sp);
                    loi.add(new LoiDong(r.dong(), e.getMessage()));
                } catch (SQLException e) {
                    c.rollback(sp);
                    loi.add(new LoiDong(r.dong(), "Lỗi lưu dữ liệu: " + e.getMessage()));
                }
            }
            Sql.capNhat(c, "UPDATE dot_import SET so_tao_thanh_cong = ?, so_dong_loi = ? WHERE ma_dot_import = ?", ok, loi.size(), dot);
            nhatKy(c, maAdmin, "Import tài khoản", ip, "Đợt " + dot + ": " + ok + "/" + y.ds().size() + " dòng thành công");
            c.commit();
            return new ImportKetQua(dot, y.ds().size(), ok, loi, mk);
        }
    }

    private static String bat(String s, String ten) {
        if (s == null || s.isBlank()) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu " + ten);
        return s.trim();
    }

    /** Trả về mật khẩu sinh tự động (nếu cột mật khẩu để trống), ngược lại null. */
    private String taoTaiKhoan(Connection c, Integer dot, ImportTk r) throws SQLException {
        String ten = bat(r.tenDangNhap(), "tên đăng nhập");
        if (!ten.matches("[A-Za-z0-9._-]{3,50}")) throw loi("Tên đăng nhập 3-50 ký tự, chỉ gồm chữ không dấu, số, . _ -");
        String vaiTro = bat(r.vaiTro(), "vai trò").toUpperCase();
        if (!AdDto.VAI_TRO.contains(vaiTro)) throw loi("Vai trò không hợp lệ: " + r.vaiTro());
        String maSo = bat(r.maSo(), "mã số");
        String hoTen = bat(r.hoTen(), "họ và tên");
        String email = r.email() == null || r.email().isBlank() ? null : r.email().trim();
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw loi("Email không hợp lệ: " + email);
        if (Sql.so(c, "SELECT 1 FROM tai_khoan WHERE lower(ten_dang_nhap) = lower(?)", ten) != null) {
            throw nghiepVu("Trùng tên đăng nhập " + ten);
        }
        if (email != null && Sql.so(c, "SELECT 1 FROM tai_khoan WHERE lower(email) = lower(?)", email) != null) {
            throw nghiepVu("Trùng email " + email);
        }
        String matKhau = r.matKhau() == null || r.matKhau().isBlank() ? null : r.matKhau();
        String sinh = matKhau == null ? taoMatKhau() : null;
        if (matKhau != null && matKhau.length() < 6) throw loi("Mật khẩu tối thiểu 6 ký tự");
        int tk = Sql.so(c, "INSERT INTO tai_khoan (ma_dot_import, ten_dang_nhap, mat_khau_bam, email, vai_tro) VALUES (?, ?, ?, ?, ?) "
                + "RETURNING ma_tai_khoan", dot, ten, BCrypt.hashpw(matKhau == null ? sinh : matKhau, BCrypt.gensalt(10)), email, vaiTro);
        String phu = r.lopKhoa() == null || r.lopKhoa().isBlank() ? null : r.lopKhoa().trim();
        String chucVu = r.chucVu() == null || r.chucVu().isBlank() ? null : r.chucVu().trim();
        switch (vaiTro) {
            case "SINH_VIEN" -> {
                trungMaSo(c, "sinh_vien", "ma_so_sinh_vien", maSo);
                Sql.capNhat(c, "INSERT INTO sinh_vien (ma_tai_khoan, ma_so_sinh_vien, ho_va_ten, lop) VALUES (?, ?, ?, ?)", tk, maSo, hoTen, phu);
            }
            case "GIANG_VIEN" -> {
                trungMaSo(c, "giang_vien", "ma_so_giang_vien", maSo);
                Sql.capNhat(c, "INSERT INTO giang_vien (ma_tai_khoan, ma_so_giang_vien, ho_va_ten, hoc_ham_hoc_vi) VALUES (?, ?, ?, ?)",
                        tk, maSo, hoTen, chucVu);
            }
            case "KHOA", "COI_THI" -> {
                if (phu == null) throw loi("Cột Lớp / Khoa phải ghi ký hiệu khoa (ví dụ CNTT)");
                Integer khoa = Sql.so(c, "SELECT ma_khoa FROM khoa WHERE upper(ky_hieu_khoa) = upper(?)", phu);
                if (khoa == null) throw loi("Không có khoa ký hiệu " + phu);
                if ("KHOA".equals(vaiTro)) {
                    trungMaSo(c, "can_bo_khoa", "ma_so_can_bo", maSo);
                    Sql.capNhat(c, "INSERT INTO can_bo_khoa (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten, chuc_vu) VALUES (?, ?, ?, ?, ?)",
                            tk, khoa, maSo, hoTen, chucVu);
                } else {
                    trungMaSo(c, "can_bo_coi_thi", "ma_so_can_bo", maSo);
                    Sql.capNhat(c, "INSERT INTO can_bo_coi_thi (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?, ?)",
                            tk, khoa, maSo, hoTen);
                }
            }
            case "KHAO_THI" -> {
                trungMaSo(c, "can_bo_khao_thi", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO can_bo_khao_thi (ma_tai_khoan, ma_so_can_bo, ho_va_ten, chuc_vu) VALUES (?, ?, ?, ?)",
                        tk, maSo, hoTen, chucVu);
            }
            case "DAO_TAO" -> {
                trungMaSo(c, "can_bo_dao_tao", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO can_bo_dao_tao (ma_tai_khoan, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?)", tk, maSo, hoTen);
            }
            default -> {
                trungMaSo(c, "quan_tri_vien", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO quan_tri_vien (ma_tai_khoan, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?)", tk, maSo, hoTen);
            }
        }
        return sinh;
    }

    /** Bảng và cột cố định trong mã nguồn, không lấy từ người dùng. */
    private static void trungMaSo(Connection c, String bang, String cot, String maSo) throws SQLException {
        if (Sql.so(c, "SELECT 1 FROM " + bang + " WHERE upper(" + cot + ") = upper(?)", maSo) != null) {
            throw nghiepVu("Trùng mã số " + maSo);
        }
    }

    // ---------- MOD-07-04 ----------
    public List<NhatKy> dsNhatKy(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT n.ma_nhat_ky, t.ten_dang_nhap, n.hanh_dong, COALESCE(n.dia_chi_ip, ''), COALESCE(n.chi_tiet, ''), "
                    + "n.thoi_diem FROM nhat_ky n JOIN tai_khoan t ON t.ma_tai_khoan = n.ma_tai_khoan WHERE ? = '' "
                    + "OR lower(t.ten_dang_nhap) LIKE ? OR lower(n.hanh_dong) LIKE ? OR lower(COALESCE(n.chi_tiet, '')) LIKE ? "
                    + "OR COALESCE(n.dia_chi_ip, '') LIKE ? ORDER BY n.ma_nhat_ky DESC LIMIT 1000",
                    rs -> new NhatKy(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            Sql.tg(rs.getTimestamp(6))), k, "%" + k + "%", "%" + k + "%", "%" + k + "%", "%" + k + "%");
        }
    }

    public List<CanhBao> dsCanhBao() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT cb.ma_canh_bao, t.ma_tai_khoan, t.ten_dang_nhap, cb.loai, cb.thoi_diem_phat_hien, cb.trang_thai, "
                    + "cb.cach_xu_ly, q.ho_va_ten FROM canh_bao cb JOIN tai_khoan t ON t.ma_tai_khoan = cb.ma_tai_khoan "
                    + "LEFT JOIN quan_tri_vien q ON q.ma_quan_tri_vien = cb.ma_quan_tri_vien "
                    + "ORDER BY cb.trang_thai DESC, cb.ma_canh_bao DESC LIMIT 500",
                    rs -> new CanhBao(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), Sql.tg(rs.getTimestamp(5)),
                            rs.getString(6), rs.getString(7), rs.getString(8)));
        }
    }

    /** Admin chọn khóa tài khoản hoặc khóa phiên; cảnh báo chuyển Đã xử lý. */
    public String xuLyCanhBao(int maAdmin, String ip, AdDto.XuLyCanhBao x) throws SQLException {
        if (!Set.of("Khóa tài khoản", "Khóa phiên").contains(x.cachXuLy())) throw loi("Cách xử lý không hợp lệ");
        int maTk;
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int qtv = quanTriVien(c, maAdmin);
            Integer tk = Sql.so(c, "SELECT ma_tai_khoan FROM canh_bao WHERE ma_canh_bao = ? AND trang_thai = 'Mới'", x.canhBaoId());
            if (tk == null) throw nghiepVu("Cảnh báo không tồn tại hoặc đã xử lý");
            maTk = tk;
            if (maTk == maAdmin) throw nghiepVu("Không tự khóa tài khoản / phiên đang dùng");
            Sql.capNhat(c, "UPDATE canh_bao SET trang_thai = 'Đã xử lý', cach_xu_ly = ?, ma_quan_tri_vien = ? WHERE ma_canh_bao = ?",
                    x.cachXuLy(), qtv, x.canhBaoId());
            if ("Khóa tài khoản".equals(x.cachXuLy())) {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Khóa' WHERE ma_tai_khoan = ?", maTk);
            }
            Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() "
                    + "WHERE ma_tai_khoan = ? AND trang_thai = 'Hoạt động'", maTk);
            nhatKy(c, maAdmin, "Xử lý cảnh báo", ip, "Cảnh báo " + x.canhBaoId() + ": " + x.cachXuLy());
            c.commit();
        }
        int n = ConnectionManager.get().buocDangXuat(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk,
                "Khóa tài khoản".equals(x.cachXuLy()) ? "Tài khoản đã bị Admin khóa" : "Phiên đăng nhập bị Admin khóa");
        return "Đã xử lý cảnh báo (" + x.cachXuLy() + "), đóng " + n + " kết nối";
    }

    public List<Phien> dsPhien() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            List<Integer> online = ConnectionManager.get().all().stream().map(s -> s.getMaPhien())
                    .filter(java.util.Objects::nonNull).toList();
            return Sql.ds(c, "SELECT p.ma_phien, t.ma_tai_khoan, t.ten_dang_nhap, t.vai_tro, COALESCE(p.dia_chi_ip, ''), p.thoi_diem_bat_dau, "
                    + "p.trang_thai FROM phien_dang_nhap p JOIN tai_khoan t ON t.ma_tai_khoan = p.ma_tai_khoan "
                    + "ORDER BY (p.trang_thai = 'Hoạt động') DESC, p.ma_phien DESC LIMIT 300",
                    rs -> new Phien(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            Sql.tg(rs.getTimestamp(6)), rs.getString(7), online.contains(rs.getInt(1))));
        }
    }

    /** Khóa một phiên nghi vấn: đóng kết nối của phiên đó, tài khoản vẫn đăng nhập lại được. */
    public String khoaPhien(int maAdmin, String ip, int phien) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Integer tk = Sql.so(c, "SELECT ma_tai_khoan FROM phien_dang_nhap WHERE ma_phien = ?", phien);
            if (tk == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy phiên");
            if (tk == maAdmin && ConnectionManager.get().all().stream().anyMatch(s -> Integer.valueOf(phien).equals(s.getMaPhien()))) {
                throw nghiepVu("Không khóa phiên đang dùng");
            }
            Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() WHERE ma_phien = ?", phien);
            nhatKy(c, maAdmin, "Khóa phiên", ip, "Phiên " + phien);
        }
        int n = ConnectionManager.get().buocDangXuat(s -> Integer.valueOf(phien).equals(s.getMaPhien()), "Phiên đăng nhập bị Admin khóa");
        return "Đã khóa phiên " + phien + (n > 0 ? ", đã ngắt kết nối" : "");
    }

    // ---------- Xác thực 2 lớp ----------
    public HaiLop bat2Lop(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            String khoa = Totp.taoKhoa();
            Sql.capNhat(c, "UPDATE tai_khoan SET ma_bi_mat_2_lop = ? WHERE ma_tai_khoan = ? AND NOT bat_xac_thuc_2_lop", khoa, maTk);
            if (Sql.so(c, "SELECT 1 FROM tai_khoan WHERE ma_tai_khoan = ? AND bat_xac_thuc_2_lop", maTk) != null) {
                throw nghiepVu("Tài khoản đã bật xác thực 2 lớp");
            }
            return new HaiLop(khoa, Totp.uri(ten, khoa));
        }
    }

    public void xacNhan2Lop(int maTk, String ip, String ma) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String khoa = Sql.chuoi(c, "SELECT ma_bi_mat_2_lop FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (khoa == null) throw nghiepVu("Bấm Bật xác thực 2 lớp trước");
            if (!Totp.dung(khoa, ma)) throw loi("Mã không đúng, kiểm tra giờ điện thoại và nhập mã mới");
            Sql.capNhat(c, "UPDATE tai_khoan SET bat_xac_thuc_2_lop = TRUE WHERE ma_tai_khoan = ?", maTk);
            nhatKy(c, maTk, "Bật xác thực 2 lớp", ip, null);
        }
    }

    public void tat2Lop(int maAdmin, String ip, int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            Sql.capNhat(c, "UPDATE tai_khoan SET bat_xac_thuc_2_lop = FALSE, ma_bi_mat_2_lop = NULL WHERE ma_tai_khoan = ?", maTk);
            nhatKy(c, maAdmin, "Tắt xác thực 2 lớp", ip, ten);
        }
    }
}