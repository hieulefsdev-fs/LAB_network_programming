package vn.edu.dau.exam.server.mod04_daotao.service;

import vn.edu.dau.exam.common.dto.ToChucDto.DanhSach;
import vn.edu.dau.exam.common.dto.ToChucDto.SinhVienDs;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod02_tochuc.dao.ToChucDao;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** MOD-04-01 xét điều kiện hàng loạt (thuật toán 4.4.2), MOD-04-02 ngoại lệ, MOD-04-03 xác nhận và gửi. */
public class XetDieuKienService {
    /** Ngưỡng điểm quá trình theo quy định của trường (thang 10). */
    public static final BigDecimal NGUONG_DIEM_QUA_TRINH = new BigDecimal("4.0");

    private final ToChucDao dao = new ToChucDao();

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    /** {mã lịch thi, mã học phần, đã xác nhận (0/1)} của danh sách. */
    private int[] danhSach(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_lich_thi, ma_hoc_phan, thoi_diem_xac_nhan IS NOT NULL "
                + "FROM danh_sach_thi WHERE ma_danh_sach = ?", id); ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy danh sách thi " + id);
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getBoolean(3) ? 1 : 0};
        }
    }

    public List<SinhVienDs> sinhVien(int danhSachId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            int[] ds = danhSach(c, danhSachId);
            return dao.sinhVien(c, ds[0], ds[1]);
        }
    }

    public List<DanhSach> dsDanhSach() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.dsDanhSach(c, null);
        }
    }

    /**
     * Thuật toán 4.4.2: một câu INSERT ... SELECT duyệt toàn bộ đăng ký học phần của danh sách.
     * Xét lại được trước khi xác nhận; dòng đã điều chỉnh ngoại lệ được giữ nguyên.
     */
    public Map<String, Object> xet(int danhSachId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int[] ds = danhSach(c, danhSachId);
            if (ds[2] == 1) throw nghiepVu("Danh sách đã xác nhận, không xét lại được");
            int n = Sql.capNhat(c, "INSERT INTO xet_dieu_kien (ma_danh_sach, ma_dang_ky, ket_qua, ly_do_khong_du) "
                    + "SELECT ?, t.ma_dang_ky, CASE WHEN t.ly_do = '' THEN 'Đủ' ELSE 'Không đủ' END, NULLIF(t.ly_do, '') FROM ("
                    + "  SELECT dk.ma_dang_ky, concat_ws('; ', "
                    + "    CASE WHEN NOT dk.da_nop_hoc_phi THEN 'Chưa nộp học phí' END, "
                    + "    CASE WHEN dk.so_buoi_vang > 0.2 * dk.tong_so_buoi THEN 'Vắng quá 20% số buổi (' "
                    + "         || dk.so_buoi_vang || '/' || dk.tong_so_buoi || ')' END, "
                    + "    CASE WHEN dk.diem_qua_trinh IS NULL OR dk.diem_qua_trinh < ? THEN 'Điểm quá trình chưa đạt' END) AS ly_do "
                    + "  FROM danh_sach_thi ds JOIN lich_thi l ON l.ma_lich_thi = ds.ma_lich_thi "
                    + "  JOIN dang_ky_hoc_phan dk ON dk.ma_hoc_phan = ds.ma_hoc_phan AND dk.ma_hoc_ky = l.ma_hoc_ky "
                    + "  WHERE ds.ma_danh_sach = ?) t "
                    + "ON CONFLICT (ma_danh_sach, ma_dang_ky) DO UPDATE SET ket_qua = EXCLUDED.ket_qua, "
                    + "ly_do_khong_du = EXCLUDED.ly_do_khong_du WHERE NOT xet_dieu_kien.dieu_chinh_ngoai_le",
                    danhSachId, NGUONG_DIEM_QUA_TRINH, danhSachId);
            Sql.capNhat(c, "UPDATE danh_sach_thi SET thoi_diem_xet = NOW() WHERE ma_danh_sach = ?", danhSachId);
            int du = Sql.so(c, "SELECT COUNT(*) FROM xet_dieu_kien WHERE ma_danh_sach = ? AND ket_qua = 'Đủ'", danhSachId);
            int tong = Sql.so(c, "SELECT COUNT(*) FROM xet_dieu_kien WHERE ma_danh_sach = ?", danhSachId);
            c.commit();
            return Map.of("soXet", n, "soDu", du, "soKhongDu", tong - du);
        }
    }

    /** MOD-04-02: đổi kết quả một dòng, đánh dấu điều chỉnh ngoại lệ, bắt buộc ghi lý do. */
    public void ngoaiLe(int xetId, String ketQua, String ghiChu) throws SQLException {
        if (!"Đủ".equals(ketQua) && !"Không đủ".equals(ketQua)) {
            throw new AppException(ErrorCode.E_VALIDATION, "Kết quả phải là Đủ hoặc Không đủ");
        }
        if (ghiChu == null || ghiChu.isBlank() || ghiChu.length() > 500) {
            throw new AppException(ErrorCode.E_VALIDATION, "Ghi rõ lý do điều chỉnh (tối đa 500 ký tự)");
        }
        try (Connection c = Database.ketNoi()) {
            Integer ds = Sql.so(c, "SELECT ma_danh_sach FROM xet_dieu_kien WHERE ma_xet_dieu_kien = ?", xetId);
            if (ds == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy dòng xét điều kiện");
            if (danhSach(c, ds)[2] == 1) throw nghiepVu("Danh sách đã xác nhận, không điều chỉnh được");
            Sql.capNhat(c, "UPDATE xet_dieu_kien SET ket_qua = ?, dieu_chinh_ngoai_le = TRUE, ghi_chu_dieu_chinh = ? "
                    + "WHERE ma_xet_dieu_kien = ?", ketQua, ghiChu.trim(), xetId);
        }
    }

    /** MOD-04-03: ghi cán bộ xác nhận, thời điểm xác nhận và gửi Phòng Khảo thí (DF-04). */
    public void xacNhan(int maTk, int danhSachId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer cb = Sql.so(c, "SELECT ma_can_bo_dao_tao FROM can_bo_dao_tao WHERE ma_tai_khoan = ?", maTk);
            if (cb == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ cán bộ đào tạo");
            int[] ds = danhSach(c, danhSachId);
            if (ds[2] == 1) throw nghiepVu("Danh sách đã xác nhận và gửi trước đó");
            if (Sql.so(c, "SELECT 1 FROM danh_sach_thi WHERE ma_danh_sach = ? AND thoi_diem_xet IS NOT NULL", danhSachId) == null) {
                throw nghiepVu("Chưa xét điều kiện, bấm Xét điều kiện hàng loạt trước");
            }
            Sql.capNhat(c, "UPDATE danh_sach_thi SET ma_can_bo_dt_xac_nhan = ?, thoi_diem_xac_nhan = NOW(), "
                    + "thoi_diem_gui_kt = NOW() WHERE ma_danh_sach = ?", cb, danhSachId);
            int du = Sql.so(c, "SELECT COUNT(*) FROM xet_dieu_kien WHERE ma_danh_sach = ? AND ket_qua = 'Đủ'", danhSachId);
            String ten = Sql.chuoi(c, "SELECT h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan FROM hoc_phan h WHERE h.ma_hoc_phan = ?", ds[1]);
            ThongBao.guiVaiTro(c, "KHAO_THI", "Danh sách thi chính thức",
                    "Phòng Đào tạo đã xác nhận danh sách học phần " + ten + ": " + du + " sinh viên đủ điều kiện dự thi");
            c.commit();
        }
    }
}