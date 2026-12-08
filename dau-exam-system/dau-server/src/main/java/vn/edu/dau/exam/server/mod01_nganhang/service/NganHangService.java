package vn.edu.dau.exam.server.mod01_nganhang.service;

import vn.edu.dau.exam.common.dto.NhDto.ChiTieu;
import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod01_nganhang.dao.CauHoiDao;
import vn.edu.dau.exam.server.mod01_nganhang.dao.NganHangDao;
import vn.edu.dau.exam.server.mod01_nganhang.dao.NganHangDao.NganHang;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** MOD-01-01, 02, 03, 07: học phần, chỉ tiêu (RB-02), chương, gửi Phòng Khảo thí. Kiểm tra quyền RB-01. */
public class NganHangService {
    public static final int CHI_TIEU_HOC_PHAN_MOI = 60;

    private final NganHangDao nhDao = new NganHangDao();
    private final CauHoiDao cauDao = new CauHoiDao();

    // ---------- Kiểm tra quyền ----------
    int giangVien(Connection c, int maTk) throws SQLException {
        Integer gv = nhDao.maGiangVien(c, maTk);
        if (gv == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ giảng viên");
        return gv;
    }

    int hocKy(Connection c) throws SQLException {
        Integer hk = nhDao.hocKyHienTai(c);
        if (hk == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Chưa có học kỳ nào");
        return hk;
    }

    void kiemTraPhanCong(Connection c, int gv, int hp) throws SQLException {
        if (!nhDao.duocPhanCong(c, gv, hp, hocKy(c))) {
            throw new AppException(ErrorCode.E_FORBIDDEN, "Bạn không được phân công dạy học phần này (RB-01)");
        }
    }

    NganHang nganHangCuaToi(Connection c, int gv, int nhId) throws SQLException {
        NganHang n = nhDao.timNganHang(c, nhId);
        if (n == null || n.maGiangVien() != gv) throw new AppException(ErrorCode.E_FORBIDDEN, "Ngân hàng câu hỏi không phải của bạn");
        return n;
    }

    CauHoiDao.CauInfo cauCuaToi(Connection c, int gv, int cauId) throws SQLException {
        CauHoiDao.CauInfo q = cauDao.timCau(c, cauId);
        if (q == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy câu hỏi " + cauId);
        nganHangCuaToi(c, gv, q.maNganHang());
        return q;
    }

    // ---------- MOD-01-01, MOD-01-02 ----------
    public List<HocPhan> dsHocPhan(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            List<HocPhan> ds = nhDao.hocPhanPhanCong(c, giangVien(c, maTk), hocKy(c));
            if (ds.isEmpty()) {
                throw new AppException(ErrorCode.E_NOT_FOUND,
                        "Bạn chưa được phân công học phần nào trong học kỳ này, liên hệ Khoa / Trưởng bộ môn");
            }
            return ds;
        }
    }

    public ChiTieu chiTieu(int maTk, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            int gv = giangVien(c, maTk);
            kiemTraPhanCong(c, gv, hp);
            return tinhChiTieu(c, nhDao.timNganHang(c, nhDao.layHoacTaoNganHang(c, gv, hp)));
        }
    }

    /** Thuật toán 4.4.1: không có câu cũ -> 60 câu; có câu cũ -> làm tròn lên 10% số câu cũ. */
    ChiTieu tinhChiTieu(Connection c, NganHang n) throws SQLException {
        n = nhDao.timNganHang(c, n.id());
        int[] dem = nhDao.demCau(c, n.id(), LocalDate.now().getYear());
        int cu = dem[0], moi = dem[1], nhap = dem[2];
        boolean laMoi = cu == 0;
        int chiTieu = laMoi ? CHI_TIEU_HOC_PHAN_MOI : (cu + 9) / 10;
        nhDao.capNhatChiTieu(c, n.id(), chiTieu);
        return new ChiTieu(n.id(), n.maHocPhan(), laMoi, chiTieu, cu, moi, nhap, Math.max(0, chiTieu - moi),
                n.trangThai(), n.thoiDiemGui() == null ? null : n.thoiDiemGui().toLocalDateTime().toString());
    }

    // ---------- MOD-01-03 Chương ----------
    public List<Chuong> dsChuong(int maTk, int hp) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            kiemTraPhanCong(c, giangVien(c, maTk), hp);
            return nhDao.dsChuong(c, hp);
        }
    }

    public List<Chuong> luuChuong(int maTk, Chuong ch) throws SQLException {
        if (ch.soChuong() < 1 || ch.soChuong() > 50) throw new AppException(ErrorCode.E_VALIDATION, "Số chương từ 1 đến 50");
        if (ch.tenChuong() == null || ch.tenChuong().isBlank() || ch.tenChuong().length() > 150) {
            throw new AppException(ErrorCode.E_VALIDATION, "Tên chương bắt buộc, tối đa 150 ký tự");
        }
        try (Connection c = Database.ketNoi()) {
            int hp = ch.chuongId() == null ? ch.hocPhanId() : hocPhanCuaChuong(c, ch.chuongId());
            kiemTraPhanCong(c, giangVien(c, maTk), hp);
            Integer trung = nhDao.chuongTheoSo(c, hp, ch.soChuong());
            if (trung != null && !trung.equals(ch.chuongId())) {
                throw new AppException(ErrorCode.E_BUSINESS, "Học phần đã có chương " + ch.soChuong());
            }
            if (ch.chuongId() == null) nhDao.themChuong(c, hp, ch.soChuong(), ch.tenChuong().trim());
            else nhDao.suaChuong(c, ch.chuongId(), ch.soChuong(), ch.tenChuong().trim());
            return nhDao.dsChuong(c, hp);
        }
    }

    public List<Chuong> xoaChuong(int maTk, int chuongId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            int hp = hocPhanCuaChuong(c, chuongId);
            kiemTraPhanCong(c, giangVien(c, maTk), hp);
            if (nhDao.demCauCuaChuong(c, chuongId) > 0) {
                throw new AppException(ErrorCode.E_BUSINESS, "Chương đã có câu hỏi, không xóa được");
            }
            nhDao.xoaChuong(c, chuongId);
            return nhDao.dsChuong(c, hp);
        }
    }

    private int hocPhanCuaChuong(Connection c, int chuongId) throws SQLException {
        Integer hp = nhDao.hocPhanCuaChuong(c, chuongId);
        if (hp == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy chương " + chuongId);
        return hp;
    }

    // ---------- MOD-01-07 Gửi Phòng Khảo thí ----------
    public Map<String, Object> gui(int maTk, int nhId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int gv = giangVien(c, maTk);
            NganHang n = nganHangCuaToi(c, gv, nhId);
            ChiTieu ct = tinhChiTieu(c, n);
            if (ct.soCauConThieu() > 0) {
                throw new AppException(ErrorCode.E_BUSINESS, "Còn thiếu " + ct.soCauConThieu() + " câu so với chỉ tiêu "
                        + ct.chiTieu() + " câu, chưa gửi được");
            }
            if (ct.soCauNhap() == 0) throw new AppException(ErrorCode.E_BUSINESS, "Không có câu hỏi nháp nào để gửi");
            int soCau = nhDao.guiCauNhap(c, nhId);
            String gvTen = Sql.chuoi(c, "SELECT ho_va_ten FROM giang_vien WHERE ma_giang_vien = ?", gv);
            ThongBao.guiVaiTro(c, "KHAO_THI", "Ngân hàng câu hỏi mới", "Giảng viên " + gvTen + " đã gửi " + soCau
                    + " câu hỏi học phần " + nhDao.tenHocPhan(c, n.maHocPhan()));
            ChiTieu sau = tinhChiTieu(c, n);
            c.commit();
            return Map.of("soCauDaGui", soCau, "chiTieu", sau);
        }
    }
}