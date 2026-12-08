package vn.edu.dau.exam.server.mod02_tochuc.dao;

import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.KtDto.KhoCau;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.KtDto.NganHangGv;
import vn.edu.dau.exam.common.dto.KtDto.NganHangTk;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;
import vn.edu.dau.exam.server.db.Sql;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Truy vấn cho Phòng Khảo thí: thống kê ngân hàng, học kỳ, lich_thi, de_thi. */
public class KhaoThiDao {
    private static String tg(Timestamp t) { return t == null ? null : t.toLocalDateTime().toString(); }

    public Integer maCanBo(Connection c, int maTk) throws SQLException {
        return Sql.so(c, "SELECT ma_can_bo_khao_thi FROM can_bo_khao_thi WHERE ma_tai_khoan = ?", maTk);
    }

    public List<NganHangTk> thongKe(Connection c) throws SQLException {
        List<NganHangTk> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT h.ma_hoc_phan, h.ky_hieu_hoc_phan, h.ten_hoc_phan, "
                + "COUNT(DISTINCT n.ma_giang_vien), COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Đã gửi'), "
                + "COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Đã gửi' AND q.muc_do = 'Nhận biết'), "
                + "COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Đã gửi' AND q.muc_do = 'Thông hiểu'), "
                + "COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Đã gửi' AND q.muc_do = 'Vận dụng'), "
                + "COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Nháp'), MAX(n.thoi_diem_gui_kt) "
                + "FROM hoc_phan h JOIN ngan_hang_cau_hoi n ON n.ma_hoc_phan = h.ma_hoc_phan "
                + "LEFT JOIN cau_hoi q ON q.ma_ngan_hang = n.ma_ngan_hang "
                + "GROUP BY h.ma_hoc_phan ORDER BY h.ky_hieu_hoc_phan"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new NganHangTk(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5),
                        rs.getInt(6), rs.getInt(7), rs.getInt(8), rs.getInt(9), tg(rs.getTimestamp(10))));
            }
        }
        return ds;
    }

    public List<NganHangGv> nganHangGv(Connection c, int hp) throws SQLException {
        List<NganHangGv> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT n.ma_ngan_hang, g.ho_va_ten, n.trang_thai, "
                + "COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Đã gửi'), COUNT(q.ma_cau_hoi) FILTER (WHERE q.trang_thai = 'Nháp'), "
                + "n.chi_tieu_so_cau, n.thoi_diem_gui_kt FROM ngan_hang_cau_hoi n JOIN giang_vien g ON g.ma_giang_vien = n.ma_giang_vien "
                + "LEFT JOIN cau_hoi q ON q.ma_ngan_hang = n.ma_ngan_hang WHERE n.ma_hoc_phan = ? "
                + "GROUP BY n.ma_ngan_hang, g.ho_va_ten ORDER BY g.ho_va_ten", hp); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new NganHangGv(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5),
                        rs.getInt(6), tg(rs.getTimestamp(7))));
            }
        }
        return ds;
    }

    /** Câu đã gửi (chưa ẩn) theo mức độ: dùng để kiểm tra đủ câu cho đề thi. */
    public KhoCau khoCau(Connection c, int hp) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT COUNT(*) FILTER (WHERE q.muc_do = 'Nhận biết'), "
                + "COUNT(*) FILTER (WHERE q.muc_do = 'Thông hiểu'), COUNT(*) FILTER (WHERE q.muc_do = 'Vận dụng') "
                + "FROM cau_hoi q JOIN ngan_hang_cau_hoi n ON n.ma_ngan_hang = q.ma_ngan_hang "
                + "WHERE n.ma_hoc_phan = ? AND q.trang_thai = 'Đã gửi'", hp); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new KhoCau(rs.getInt(1), rs.getInt(2), rs.getInt(3));
        }
    }

    public List<HocKy> hocKy(Connection c) throws SQLException {
        List<HocKy> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_hoc_ky, ten_hoc_ky || ' ' || nam_hoc, ngay_bat_dau, ngay_ket_thuc "
                + "FROM hoc_ky ORDER BY ngay_bat_dau DESC"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new HocKy(rs.getInt(1), rs.getString(2), rs.getDate(3).toLocalDate(), rs.getDate(4).toLocalDate()));
            }
        }
        return ds;
    }

    public List<LichThi> dsLichThi(Connection c) throws SQLException {
        List<LichThi> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT l.ma_lich_thi, l.ma_hoc_ky, k.ten_hoc_ky || ' ' || k.nam_hoc, l.ten_lich_thi, "
                + "l.loai, l.tu_ngay, l.den_ngay, b.ho_va_ten, (SELECT COUNT(*) FROM de_thi d WHERE d.ma_lich_thi = l.ma_lich_thi) "
                + "FROM lich_thi l JOIN hoc_ky k ON k.ma_hoc_ky = l.ma_hoc_ky "
                + "JOIN can_bo_khao_thi b ON b.ma_can_bo_khao_thi = l.ma_can_bo_kt_tao ORDER BY l.tu_ngay DESC, l.ma_lich_thi DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new LichThi(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getDate(6).toLocalDate(), rs.getDate(7).toLocalDate(), rs.getString(8), rs.getInt(9)));
            }
        }
        return ds;
    }

    public void themLichThi(Connection c, LichThi l, int canBo) throws SQLException {
        Sql.capNhat(c, "INSERT INTO lich_thi (ma_hoc_ky, ma_can_bo_kt_tao, ten_lich_thi, loai, tu_ngay, den_ngay) "
                + "VALUES (?, ?, ?, ?, ?, ?)", l.hocKyId(), canBo, l.tenLichThi().trim(), l.loai(),
                Date.valueOf(l.tuNgay()), Date.valueOf(l.denNgay()));
    }

    public void suaLichThi(Connection c, LichThi l) throws SQLException {
        Sql.capNhat(c, "UPDATE lich_thi SET ma_hoc_ky = ?, ten_lich_thi = ?, loai = ?, tu_ngay = ?, den_ngay = ? "
                + "WHERE ma_lich_thi = ?", l.hocKyId(), l.tenLichThi().trim(), l.loai(),
                Date.valueOf(l.tuNgay()), Date.valueOf(l.denNgay()), l.lichThiId());
    }

    public List<DeThi> dsDeThi(Connection c, int lichThi) throws SQLException {
        List<DeThi> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT d.ma_de_thi, d.ma_lich_thi, d.ma_hoc_phan, "
                + "h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, d.cach_tao_de, d.so_cau, d.thoi_luong_phut, "
                + "d.ti_le_nhan_biet, d.ti_le_thong_hieu, d.ti_le_van_dung, "
                + "(SELECT COUNT(*) FROM ca_thi ca WHERE ca.ma_de_thi = d.ma_de_thi) "
                + "FROM de_thi d JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan WHERE d.ma_lich_thi = ? "
                + "ORDER BY h.ky_hieu_hoc_phan", lichThi); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new DeThi(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4), rs.getString(5), rs.getInt(6),
                        rs.getInt(7), rs.getInt(8), rs.getInt(9), rs.getInt(10), rs.getInt(11)));
            }
        }
        return ds;
    }

    public void themDeThi(Connection c, DeThi d, int canBo) throws SQLException {
        Sql.capNhat(c, "INSERT INTO de_thi (ma_lich_thi, ma_hoc_phan, ma_can_bo_kt_tao, cach_tao_de, so_cau, thoi_luong_phut, "
                + "ti_le_nhan_biet, ti_le_thong_hieu, ti_le_van_dung) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                d.lichThiId(), d.hocPhanId(), canBo, d.cachTaoDe(), d.soCau(), d.thoiLuongPhut(),
                d.tiLeNhanBiet(), d.tiLeThongHieu(), d.tiLeVanDung());
    }

    public void suaDeThi(Connection c, DeThi d) throws SQLException {
        Sql.capNhat(c, "UPDATE de_thi SET ma_hoc_phan = ?, cach_tao_de = ?, so_cau = ?, thoi_luong_phut = ?, "
                + "ti_le_nhan_biet = ?, ti_le_thong_hieu = ?, ti_le_van_dung = ? WHERE ma_de_thi = ?",
                d.hocPhanId(), d.cachTaoDe(), d.soCau(), d.thoiLuongPhut(), d.tiLeNhanBiet(), d.tiLeThongHieu(),
                d.tiLeVanDung(), d.deThiId());
    }

    public List<HocPhan> dsHocPhan(Connection c) throws SQLException {
        List<HocPhan> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT ma_hoc_phan, ky_hieu_hoc_phan, ten_hoc_phan, so_tin_chi FROM hoc_phan "
                + "ORDER BY ky_hieu_hoc_phan"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new HocPhan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), null));
        }
        return ds;
    }

    /** Câu đã gửi của mọi giảng viên dạy học phần (Phòng Khảo thí chỉ xem, không sửa). */
    public List<CauHoi> cauDaGui(Connection c, int hp) throws SQLException {
        Map<Integer, List<PhuongAn>> pa = new LinkedHashMap<>();
        String tu = " FROM cau_hoi q JOIN ngan_hang_cau_hoi n ON n.ma_ngan_hang = q.ma_ngan_hang "
                + "JOIN chuong ch ON ch.ma_chuong = q.ma_chuong WHERE n.ma_hoc_phan = ? AND q.trang_thai = 'Đã gửi'";
        try (PreparedStatement ps = Sql.ps(c, "SELECT p.ma_cau_hoi, p.ky_hieu, p.noi_dung, p.la_dap_an_dung FROM phuong_an p "
                + "WHERE p.ma_cau_hoi IN (SELECT q.ma_cau_hoi" + tu + ") ORDER BY p.ma_cau_hoi, p.ky_hieu", hp);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pa.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>())
                        .add(new PhuongAn(rs.getString(2), rs.getString(3), rs.getBoolean(4)));
            }
        }
        List<CauHoi> ds = new ArrayList<>();
        try (PreparedStatement ps = Sql.ps(c, "SELECT q.ma_cau_hoi, q.ma_ngan_hang, q.ma_chuong, ch.so_chuong, q.noi_dung, "
                + "q.loai_cau_hoi, q.muc_do, q.anh_minh_hoa, q.nam_bo_sung, q.trang_thai" + tu
                + " ORDER BY ch.so_chuong, q.ma_cau_hoi", hp); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt(1);
                ds.add(new CauHoi(id, rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), rs.getString(8), null, rs.getInt(9), rs.getString(10), pa.getOrDefault(id, List.of())));
            }
        }
        return ds;
    }
}