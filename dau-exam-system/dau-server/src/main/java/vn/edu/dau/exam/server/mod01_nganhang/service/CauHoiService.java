package vn.edu.dau.exam.server.mod01_nganhang.service;

import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.ChiTieu;
import vn.edu.dau.exam.common.dto.NhDto.ImportDong;
import vn.edu.dau.exam.common.dto.NhDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.NhDto.ImportYeuCau;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.mod01_nganhang.dao.CauHoiDao;
import vn.edu.dau.exam.server.mod01_nganhang.dao.NganHangDao;
import vn.edu.dau.exam.server.mod01_nganhang.dao.NganHangDao.NganHang;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** MOD-01-04 nhập tay, MOD-01-05 import, MOD-01-06 sửa / xóa / ẩn câu hỏi. */
public class CauHoiService {
    private final NganHangService nh;
    private final NganHangDao nhDao = new NganHangDao();
    private final CauHoiDao dao = new CauHoiDao();
    private final CauHoiKiemTra kt = new CauHoiKiemTra();

    public CauHoiService(NganHangService nh) { this.nh = nh; }

    public List<CauHoi> ds(int maTk, int nhId, String trangThai) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            nh.nganHangCuaToi(c, nh.giangVien(c, maTk), nhId);
            return dao.dsCau(c, nhId, trangThai);
        }
    }

    public ChiTieu them(int maTk, CauHoi q) throws SQLException, IOException {
        if (q.nganHangId() == null) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu nganHangId");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            NganHang n = nh.nganHangCuaToi(c, nh.giangVien(c, maTk), q.nganHangId());
            int chuong = kt.kiemTra(c, n.maHocPhan(), q, 0);
            dao.themCau(c, n.id(), chuong, q, kt.luuAnh(q), LocalDate.now().getYear());
            if (!"Đang soạn".equals(n.trangThai())) nhDao.datDangSoan(c, n.id());
            ChiTieu ct = nh.tinhChiTieu(c, n);
            c.commit();
            return ct;
        }
    }

    public ChiTieu sua(int maTk, CauHoi q) throws SQLException, IOException {
        if (q.cauHoiId() == null) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu cauHoiId");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            CauHoiDao.CauInfo cu = nh.cauCuaToi(c, nh.giangVien(c, maTk), q.cauHoiId());
            chiSuaKhiNhap(cu);
            NganHang n = nhDao.timNganHang(c, cu.maNganHang());
            int chuong = kt.kiemTra(c, n.maHocPhan(), q, q.cauHoiId());
            String anh = q.anhBase64() != null ? kt.luuAnh(q) : (q.anhMinhHoa() == null ? null : cu.anh());
            dao.suaCau(c, q.cauHoiId(), chuong, q, anh);
            ChiTieu ct = nh.tinhChiTieu(c, n);
            c.commit();
            return ct;
        }
    }

    public ChiTieu xoa(int maTk, int cauId, boolean chiAn) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            CauHoiDao.CauInfo cu = nh.cauCuaToi(c, nh.giangVien(c, maTk), cauId);
            if (chiAn) {
                if ("Ẩn".equals(cu.trangThai())) throw new AppException(ErrorCode.E_BUSINESS, "Câu hỏi đã ẩn");
                dao.anCau(c, cauId);
            } else {
                chiSuaKhiNhap(cu);
                dao.xoaCau(c, cauId);
            }
            ChiTieu ct = nh.tinhChiTieu(c, nhDao.timNganHang(c, cu.maNganHang()));
            c.commit();
            return ct;
        }
    }

    private static void chiSuaKhiNhap(CauHoiDao.CauInfo cu) {
        if (!"Nháp".equals(cu.trangThai())) {
            throw new AppException(ErrorCode.E_BUSINESS, "Câu hỏi " + cu.trangThai().toLowerCase()
                    + ", chỉ sửa / xóa được câu Nháp (RB-03). Câu lỗi thời thì dùng Ẩn");
        }
    }

    public Map<String, String> layAnh(String ten) throws IOException { return kt.layAnh(ten); }

    /** MOD-01-05: dòng hợp lệ lưu Nháp, dòng lỗi trả về kèm lý do, không lưu. */
    public ImportKetQua importCau(int maTk, ImportYeuCau y) throws SQLException {
        if (y.ds() == null || y.ds().isEmpty()) throw new AppException(ErrorCode.E_VALIDATION, "File không có dòng câu hỏi nào");
        if (y.ds().size() > 1000) throw new AppException(ErrorCode.E_VALIDATION, "Mỗi lần import tối đa 1000 câu");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            NganHang n = nh.nganHangCuaToi(c, nh.giangVien(c, maTk), y.nganHangId());
            int nam = LocalDate.now().getYear();
            int ok = 0;
            List<LoiDong> loi = new ArrayList<>();
            for (ImportDong d : y.ds()) {
                try {
                    int chuong = kt.kiemTra(c, n.maHocPhan(), d.cauHoi(), 0);
                    dao.themCau(c, n.id(), chuong, d.cauHoi(), null, nam);
                    ok++;
                } catch (AppException e) {
                    loi.add(new LoiDong(d.dong(), e.getMessage()));
                }
            }
            if (ok > 0 && !"Đang soạn".equals(n.trangThai())) nhDao.datDangSoan(c, n.id());
            ChiTieu ct = nh.tinhChiTieu(c, n);
            c.commit();
            return new ImportKetQua(ok, loi, ct);
        }
    }
}