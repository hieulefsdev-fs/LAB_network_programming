package vn.edu.dau.exam.server.mod06_ontap.service;

import vn.edu.dau.exam.common.dto.KetQuaDto.XemBai;
import vn.edu.dau.exam.common.dto.ThiDto.DeOn;
import vn.edu.dau.exam.common.dto.ThiDto.HocPhanOn;
import vn.edu.dau.exam.common.dto.ThiDto.LuotOn;
import vn.edu.dau.exam.common.dto.ThiDto.NopOn;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao.Loai;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** MOD-06 Ôn tập: tạo đề 60 câu (4.4.6), làm và chấm theo cùng quy tắc 4.4.5. Không ghi vào bài làm / kết quả học tập. */
public class OnTapService {
    public static final int SO_CAU_TOI_DA = 60;
    private final DeDao de = new DeDao();

    private int sinhVien(Connection c, int maTk) throws SQLException {
        Integer sv = Sql.so(c, "SELECT ma_sinh_vien FROM sinh_vien WHERE ma_tai_khoan = ?", maTk);
        if (sv == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ sinh viên");
        return sv;
    }

    /** Học phần sinh viên đã đăng ký và số câu hỏi hiện có trong kho. */
    public List<HocPhanOn> hocPhan(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT h.ma_hoc_phan, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, (SELECT COUNT(*) FROM cau_hoi ch "
                    + "JOIN ngan_hang_cau_hoi nh ON nh.ma_ngan_hang = ch.ma_ngan_hang WHERE nh.ma_hoc_phan = h.ma_hoc_phan "
                    + "AND ch.trang_thai = 'Đã gửi') FROM hoc_phan h WHERE h.ma_hoc_phan IN (SELECT dk.ma_hoc_phan "
                    + "FROM dang_ky_hoc_phan dk WHERE dk.ma_sinh_vien = ?) ORDER BY h.ky_hieu_hoc_phan",
                    rs -> new HocPhanOn(rs.getInt(1), rs.getString(2), rs.getInt(3)), sinhVien(c, maTk));
        }
    }

    /** 4.4.6: gộp câu hỏi của mọi ngân hàng thuộc học phần, xáo trộn, lấy tối đa 60 câu (thiếu thì lấy hết). */
    public DeOn tao(int maTk, int hocPhan) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int sv = sinhVien(c, maTk);
            if (Sql.so(c, "SELECT 1 FROM dang_ky_hoc_phan WHERE ma_sinh_vien = ? AND ma_hoc_phan = ? LIMIT 1", sv, hocPhan) == null) {
                throw new AppException(ErrorCode.E_FORBIDDEN, "Bạn chưa đăng ký học phần này");
            }
            List<Integer> kho = Sql.ds(c, "SELECT ch.ma_cau_hoi FROM cau_hoi ch JOIN ngan_hang_cau_hoi nh ON nh.ma_ngan_hang = ch.ma_ngan_hang "
                    + "WHERE nh.ma_hoc_phan = ? AND ch.trang_thai = 'Đã gửi'", rs -> rs.getInt(1), hocPhan);
            if (kho.isEmpty()) throw new AppException(ErrorCode.E_BUSINESS, "Học phần chưa có câu hỏi để ôn tập");
            DeDao.xaoTron(kho);
            List<Integer> chon = kho.subList(0, Math.min(SO_CAU_TOI_DA, kho.size()));
            int luot = Sql.so(c, "INSERT INTO luot_on_tap (ma_sinh_vien, ma_hoc_phan, so_cau) VALUES (?, ?, ?) RETURNING ma_luot_on_tap",
                    sv, hocPhan, chon.size());
            de.luuCau(c, Loai.ON_TAP, luot, chon);
            String ten = Sql.chuoi(c, "SELECT ky_hieu_hoc_phan || ' - ' || ten_hoc_phan FROM hoc_phan WHERE ma_hoc_phan = ?", hocPhan);
            DeOn kq = new DeOn(luot, ten, de.cau(c, Loai.ON_TAP, luot, false));
            c.commit();
            return kq;
        }
    }

    private void luotCuaToi(Connection c, int maTk, int luot) throws SQLException {
        if (Sql.so(c, "SELECT 1 FROM luot_on_tap lo JOIN sinh_vien sv ON sv.ma_sinh_vien = lo.ma_sinh_vien "
                + "WHERE lo.ma_luot_on_tap = ? AND sv.ma_tai_khoan = ?", luot, maTk) == null) {
            throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy lượt ôn tập");
        }
    }

    /** MOD-06-02: lưu đáp án từng câu, chấm, ghi số câu đúng, trả về đáp án đúng. */
    public XemBai nop(int maTk, NopOn n) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            luotCuaToi(c, maTk, n.luotId());
            if (Sql.so(c, "SELECT 1 FROM luot_on_tap WHERE ma_luot_on_tap = ? AND thoi_diem_ket_thuc IS NOT NULL", n.luotId()) != null) {
                throw new AppException(ErrorCode.E_BUSINESS, "Lượt ôn tập đã nộp");
            }
            if (n.dapAn() != null) {
                for (Map.Entry<Integer, String> e : n.dapAn().entrySet()) {
                    String d = de.chuanHoa(c, Loai.ON_TAP, n.luotId(), e.getKey(), e.getValue());
                    Sql.capNhat(c, "UPDATE chi_tiet_on_tap SET dap_an_da_chon = ? WHERE ma_luot_on_tap = ? AND thu_tu_cau = ?",
                            d, n.luotId(), e.getKey());
                }
            }
            int[] kq = de.cham(c, Loai.ON_TAP, n.luotId());
            Sql.capNhat(c, "UPDATE luot_on_tap SET so_cau_dung = ?, thoi_diem_ket_thuc = NOW() WHERE ma_luot_on_tap = ?",
                    kq[0], n.luotId());
            XemBai x = xem(c, n.luotId());
            c.commit();
            return x;
        }
    }

    public List<LuotOn> lichSu(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT lo.ma_luot_on_tap, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, lo.so_cau, lo.so_cau_dung, "
                    + "lo.thoi_diem_bat_dau, lo.thoi_diem_ket_thuc FROM luot_on_tap lo JOIN hoc_phan h ON h.ma_hoc_phan = lo.ma_hoc_phan "
                    + "WHERE lo.ma_sinh_vien = ? ORDER BY lo.ma_luot_on_tap DESC LIMIT 200",
                    rs -> new LuotOn(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4), Sql.tg(rs.getTimestamp(5)),
                            Sql.tg(rs.getTimestamp(6))), sinhVien(c, maTk));
        }
    }

    /** Xem lại lượt ôn: đã nộp thì kèm đáp án đúng; chưa nộp thì trả đề để làm tiếp. */
    public XemBai xem(int maTk, int luot) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            luotCuaToi(c, maTk, luot);
            return xem(c, luot);
        }
    }

    private XemBai xem(Connection c, int luot) throws SQLException {
        boolean daNop = Sql.so(c, "SELECT 1 FROM luot_on_tap WHERE ma_luot_on_tap = ? AND thoi_diem_ket_thuc IS NOT NULL", luot) != null;
        List<Object[]> tt = Sql.ds(c, "SELECT h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, sv.ma_so_sinh_vien, sv.ho_va_ten, "
                + "lo.so_cau_dung, lo.so_cau FROM luot_on_tap lo JOIN hoc_phan h ON h.ma_hoc_phan = lo.ma_hoc_phan "
                + "JOIN sinh_vien sv ON sv.ma_sinh_vien = lo.ma_sinh_vien WHERE lo.ma_luot_on_tap = ?",
                rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5)}, luot);
        Object[] t = tt.get(0);
        int dung = (Integer) t[3], tong = (Integer) t[4];
        return new XemBai(luot, (String) t[0], (String) t[1], (String) t[2], daNop ? DeDao.diem(dung, tong) : null,
                daNop ? dung : 0, de.cau(c, Loai.ON_TAP, luot, daNop));
    }
}