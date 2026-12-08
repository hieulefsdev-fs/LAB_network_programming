package vn.edu.dau.exam.server.mod05_thi.service;

import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.KtDto;
import vn.edu.dau.exam.common.dto.ThiDto.BaiThi;
import vn.edu.dau.exam.common.dto.ThiDto.GuiPhucKhao;
import vn.edu.dau.exam.common.dto.ThiDto.KetQuaSv;
import vn.edu.dau.exam.common.dto.ThiDto.KetThuc;
import vn.edu.dau.exam.common.dto.ThiDto.LichThiSv;
import vn.edu.dau.exam.common.dto.ThiDto.LuuDapAn;
import vn.edu.dau.exam.common.dto.ThiDto.VaoThi;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.core.SuKien;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.log.LogService;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao;
import vn.edu.dau.exam.server.mod05_thi.dao.DeDao.Loai;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** MOD-05-01, 03, 04, 05, 07 phía sinh viên: lịch thi, vào thi, làm bài, nộp bài, chấm điểm, xem điểm, phúc khảo. */
public class ThiService {
    private static final String[] MUC_DO = {"Nhận biết", "Thông hiểu", "Vận dụng"};
    private static final Set<String> GIAM_SAT = Set.of("COI_THI", "KHAO_THI");
    private final DeDao de = new DeDao();

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    /** Báo màn hình giám sát của cán bộ coi thi / Khảo thí tải lại phòng. */
    static void baoGiamSat(int phongCaId) {
        SuKien.toiVaiTro(GIAM_SAT, ThiActions.EVENT_GIAM_SAT, Map.of("phongCaId", phongCaId));
    }

    /** MOD-05-01: Sinh viên chỉ xem dữ liệu của chính mình, chỉ lịch thi đã công bố. */
    public List<LichThiSv> lichThi(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT ts.ma_thi_sinh, pc.ma_phong_thi_cua_ca, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, "
                    + "l.ten_lich_thi, ca.ngay_thi, ca.gio_bat_dau, ca.gio_ket_thuc, d.thoi_luong_phut, "
                    + "p.ten_phong || COALESCE(' - ' || p.toa_nha, ''), ts.so_bao_danh, x.ket_qua = 'Đủ', x.ly_do_khong_du, "
                    + "pc.thoi_diem_phat_ma IS NOT NULL, CASE WHEN bl.ma_bai_lam IS NULL THEN NULL "
                    + "WHEN bl.thoi_diem_ket_thuc IS NULL THEN 'Đang làm' ELSE 'Đã kết thúc (' || bl.cach_ket_thuc || ')' END "
                    + "FROM sinh_vien sv JOIN dang_ky_hoc_phan dk ON dk.ma_sinh_vien = sv.ma_sinh_vien "
                    + "JOIN xet_dieu_kien x ON x.ma_dang_ky = dk.ma_dang_ky "
                    + "JOIN danh_sach_thi ds ON ds.ma_danh_sach = x.ma_danh_sach AND ds.thoi_diem_gui_kt IS NOT NULL "
                    + "JOIN lich_thi l ON l.ma_lich_thi = ds.ma_lich_thi AND l.thoi_diem_cong_bo IS NOT NULL "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = ds.ma_hoc_phan "
                    + "JOIN de_thi d ON d.ma_lich_thi = l.ma_lich_thi AND d.ma_hoc_phan = h.ma_hoc_phan "
                    + "LEFT JOIN thi_sinh ts ON ts.ma_xet_dieu_kien = x.ma_xet_dieu_kien "
                    + "LEFT JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = ts.ma_phong_thi_cua_ca "
                    + "LEFT JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi LEFT JOIN phong_thi p ON p.ma_phong = pc.ma_phong "
                    + "LEFT JOIN bai_lam bl ON bl.ma_thi_sinh = ts.ma_thi_sinh "
                    + "WHERE sv.ma_tai_khoan = ? ORDER BY ca.ngay_thi NULLS LAST, ca.gio_bat_dau",
                    rs -> new LichThiSv(Sql.soHoacNull(rs, 1), Sql.soHoacNull(rs, 2), rs.getString(3), rs.getString(4),
                            rs.getDate(5) == null ? null : rs.getDate(5).toLocalDate(),
                            rs.getTime(6) == null ? null : rs.getTime(6).toLocalTime(),
                            rs.getTime(7) == null ? null : rs.getTime(7).toLocalTime(), rs.getInt(8), rs.getString(9),
                            rs.getString(10), rs.getBoolean(11), rs.getString(12), rs.getBoolean(13), rs.getString(14)), maTk);
        }
    }

    private record ThongTinThi(int thiSinhId, int phongCaId, String maCode, LocalDateTime batDauCa, LocalDateTime ketThucCa,
                               int thoiLuong, int deThi, int hocPhan, int soCau, int nb, int th, int vd, String hocPhanTen,
                               String sbd, String hoTen) {}

    private ThongTinThi thongTin(Connection c, int maTk, int thiSinh) throws SQLException {
        List<ThongTinThi> ds = Sql.ds(c, "SELECT ts.ma_thi_sinh, pc.ma_phong_thi_cua_ca, pc.ma_code, ca.ngay_thi + ca.gio_bat_dau, "
                + "ca.ngay_thi + ca.gio_ket_thuc, d.thoi_luong_phut, d.ma_de_thi, d.ma_hoc_phan, d.so_cau, d.ti_le_nhan_biet, "
                + "d.ti_le_thong_hieu, d.ti_le_van_dung, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, ts.so_bao_danh, sv.ho_va_ten "
                + "FROM thi_sinh ts JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = ts.ma_xet_dieu_kien "
                + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                + "JOIN phong_thi_ca pc ON pc.ma_phong_thi_cua_ca = ts.ma_phong_thi_cua_ca JOIN ca_thi ca ON ca.ma_ca_thi = pc.ma_ca_thi "
                + "JOIN de_thi d ON d.ma_de_thi = ca.ma_de_thi JOIN hoc_phan h ON h.ma_hoc_phan = d.ma_hoc_phan "
                + "JOIN lich_thi l ON l.ma_lich_thi = d.ma_lich_thi AND l.thoi_diem_cong_bo IS NOT NULL "
                + "WHERE ts.ma_thi_sinh = ? AND sv.ma_tai_khoan = ?",
                rs -> new ThongTinThi(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getTimestamp(4).toLocalDateTime(),
                        rs.getTimestamp(5).toLocalDateTime(), rs.getInt(6), rs.getInt(7), rs.getInt(8), rs.getInt(9),
                        rs.getInt(10), rs.getInt(11), rs.getInt(12), rs.getString(13), rs.getString(14), rs.getString(15)),
                thiSinh, maTk);
        if (ds.isEmpty()) throw new AppException(ErrorCode.E_NOT_FOUND, "Bạn không phải thí sinh của phòng thi này");
        return ds.get(0);
    }

    /** MOD-05-03: kiểm tra mã, tạo bài làm, sinh đề Fisher-Yates theo tỉ lệ mức độ (4.4.3). Vào lại thì trả bài cũ. */
    public BaiThi vaoThi(int maTk, VaoThi v) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            ThongTinThi t = thongTin(c, maTk, v.thiSinhId());
            Sql.so(c, "SELECT ma_thi_sinh FROM thi_sinh WHERE ma_thi_sinh = ? FOR UPDATE", t.thiSinhId());
            if (t.maCode() == null) throw nghiepVu("Cán bộ coi thi chưa phát mã, vui lòng chờ");
            if (v.maCode() == null || !t.maCode().equalsIgnoreCase(v.maCode().trim())) {
                throw new AppException(ErrorCode.E_VALIDATION, "Sai mã vào thi, kiểm tra và nhập lại");
            }
            LocalDateTime now = LocalDateTime.now().withNano(0);
            Integer cu = Sql.so(c, "SELECT ma_bai_lam FROM bai_lam WHERE ma_thi_sinh = ?", t.thiSinhId());
            int baiLam;
            if (cu != null) {
                String kt = Sql.chuoi(c, "SELECT cach_ket_thuc FROM bai_lam WHERE ma_bai_lam = ? AND thoi_diem_ket_thuc IS NOT NULL", cu);
                if (kt != null) throw nghiepVu("Bài làm đã kết thúc (" + kt + "), không vào lại được");
                baiLam = cu;
            } else {
                if (!now.isBefore(t.ketThucCa())) throw nghiepVu("Ca thi đã kết thúc");
                LocalDateTime han = now.plusMinutes(t.thoiLuong());
                if (han.isAfter(t.ketThucCa())) han = t.ketThucCa();
                baiLam = Sql.so(c, "INSERT INTO bai_lam (ma_thi_sinh, thoi_diem_bat_dau, han_nop) VALUES (?, ?, ?) RETURNING ma_bai_lam",
                        t.thiSinhId(), Timestamp.valueOf(now), Timestamp.valueOf(han));
                de.luuCau(c, Loai.BAI_LAM, baiLam, sinhDe(c, t));
            }
            BaiThi bai = baiThi(c, baiLam, t.hocPhanTen(), t.sbd(), t.hoTen());
            c.commit();
            baoGiamSat(t.phongCaId());
            return bai;
        }
    }

    /** Thuật toán 4.4.3: kho = câu đã gửi của mọi ngân hàng thuộc học phần, lấy k câu mỗi mức độ rồi trộn thứ tự. */
    private List<Integer> sinhDe(Connection c, ThongTinThi t) throws SQLException {
        int[] k = KtDto.phanBo(t.soCau(), t.nb(), t.th(), t.vd());
        List<Integer> chon = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            List<Integer> nhom = Sql.ds(c, "SELECT ch.ma_cau_hoi FROM cau_hoi ch JOIN ngan_hang_cau_hoi nh "
                    + "ON nh.ma_ngan_hang = ch.ma_ngan_hang WHERE nh.ma_hoc_phan = ? AND ch.trang_thai = 'Đã gửi' AND ch.muc_do = ?",
                    rs -> rs.getInt(1), t.hocPhan(), MUC_DO[i]);
            if (nhom.size() < k[i]) {
                throw nghiepVu("Ngân hàng chưa đủ câu " + MUC_DO[i] + " (cần " + k[i] + ", có " + nhom.size() + ")");
            }
            DeDao.xaoTron(nhom);
            chon.addAll(nhom.subList(0, k[i]));
        }
        DeDao.xaoTron(chon);
        return chon;
    }

    private BaiThi baiThi(Connection c, int baiLam, String hp, String sbd, String hoTen) throws SQLException {
        try (PreparedStatement ps = Sql.ps(c, "SELECT thoi_diem_bat_dau, han_nop, NOW() FROM bai_lam WHERE ma_bai_lam = ?", baiLam);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new BaiThi(baiLam, hp, sbd, hoTen, rs.getTimestamp(1).toLocalDateTime(), rs.getTimestamp(2).toLocalDateTime(),
                    rs.getTimestamp(3).toLocalDateTime().withNano(0), de.cau(c, Loai.BAI_LAM, baiLam, false));
        }
    }

    private record BaiCuaToi(int phongCaId, Timestamp hanNop, String cachKetThuc) {}

    private BaiCuaToi baiCuaToi(Connection c, int maTk, int baiLam) throws SQLException {
        List<BaiCuaToi> ds = Sql.ds(c, "SELECT ts.ma_phong_thi_cua_ca, bl.han_nop, bl.cach_ket_thuc FROM bai_lam bl "
                + "JOIN thi_sinh ts ON ts.ma_thi_sinh = bl.ma_thi_sinh JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = ts.ma_xet_dieu_kien "
                + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                + "WHERE bl.ma_bai_lam = ? AND sv.ma_tai_khoan = ?",
                rs -> new BaiCuaToi(rs.getInt(1), rs.getTimestamp(2), rs.getString(3)), baiLam, maTk);
        if (ds.isEmpty()) throw new AppException(ErrorCode.E_FORBIDDEN, "Bài làm không thuộc tài khoản đang đăng nhập");
        return ds.get(0);
    }

    /** MOD-05-04: lưu đáp án từng câu; quá hạn nộp theo giờ server thì từ chối (409 = E_TIMEOUT). */
    public Map<String, Object> luu(int maTk, LuuDapAn d) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            BaiCuaToi b = baiCuaToi(c, maTk, d.baiLamId());
            if (b.cachKetThuc() != null) throw nghiepVu("Bài làm đã kết thúc (" + b.cachKetThuc() + ")");
            if (LocalDateTime.now().isAfter(b.hanNop().toLocalDateTime())) {
                throw new AppException(ErrorCode.E_TIMEOUT, "Đã hết giờ làm bài, không lưu được đáp án");
            }
            String dapAn = de.chuanHoa(c, Loai.BAI_LAM, d.baiLamId(), d.thuTu(), d.dapAn());
            Sql.capNhat(c, "UPDATE chi_tiet_bai_lam SET dap_an_da_chon = ? WHERE ma_bai_lam = ? AND thu_tu_cau = ?",
                    dapAn, d.baiLamId(), d.thuTu());
            int daLam = Sql.so(c, "SELECT COUNT(*) FROM chi_tiet_bai_lam WHERE ma_bai_lam = ? AND dap_an_da_chon IS NOT NULL",
                    d.baiLamId());
            baoGiamSat(b.phongCaId());
            return Map.of("soDaLam", daLam, "gioServer", LocalDateTime.now().withNano(0).toString());
        }
    }

    /**
     * Kết thúc bài làm (chỉ khi chưa kết thúc), chấm điểm và khóa bài. Trả về true nếu lần gọi này kết thúc bài.
     * Dùng chung cho tự nộp, hết giờ và bị dừng.
     */
    static boolean ketThuc(Connection c, DeDao de, int baiLam, String cach, boolean theoHanNop) throws SQLException {
        int n = Sql.capNhat(c, "UPDATE bai_lam SET cach_ket_thuc = ?, thoi_diem_ket_thuc = "
                + (theoHanNop ? "han_nop" : "LEAST(NOW(), han_nop)") + " WHERE ma_bai_lam = ? AND thoi_diem_ket_thuc IS NULL",
                cach, baiLam);
        if (n == 0) return false;
        int[] kq = de.cham(c, Loai.BAI_LAM, baiLam);
        Sql.capNhat(c, "UPDATE bai_lam SET diem = ? WHERE ma_bai_lam = ?", DeDao.diem(kq[0], kq[1]), baiLam);
        return true;
    }

    /** MOD-05-05 bước 1: sinh viên bấm nộp (quá hạn thì tính Hết giờ). Không trả điểm: điểm xem khi được công bố. */
    public Map<String, Object> nop(int maTk, int baiLam) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            BaiCuaToi b = baiCuaToi(c, maTk, baiLam);
            boolean hetGio = LocalDateTime.now().isAfter(b.hanNop().toLocalDateTime());
            boolean ok = ketThuc(c, de, baiLam, hetGio ? "Hết giờ" : "Tự nộp", hetGio);
            String cach = Sql.chuoi(c, "SELECT cach_ket_thuc FROM bai_lam WHERE ma_bai_lam = ?", baiLam);
            c.commit();
            baoGiamSat(b.phongCaId());
            return Map.of("cachKetThuc", cach, "thongBao", ok ? "Đã nộp bài. Điểm sẽ được công bố sau khi Phòng Đào tạo cập nhật."
                    : "Bài làm đã kết thúc trước đó (" + cach + ")");
        }
    }

    /** MOD-05-05 bước 2: tác vụ định kỳ, bài quá hạn nộp thì Cách kết thúc = Hết giờ, chấm và báo máy sinh viên. */
    public int tuNopHetGio() throws SQLException {
        int dem = 0;
        try (Connection c = Database.ketNoi()) {
            List<int[]> ds = Sql.ds(c, "SELECT bl.ma_bai_lam, ts.ma_phong_thi_cua_ca, sv.ma_tai_khoan FROM bai_lam bl "
                    + "JOIN thi_sinh ts ON ts.ma_thi_sinh = bl.ma_thi_sinh JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = ts.ma_xet_dieu_kien "
                    + "JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien "
                    + "WHERE bl.thoi_diem_ket_thuc IS NULL AND bl.han_nop <= NOW()",
                    rs -> new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)});
            for (int[] b : ds) {
                c.setAutoCommit(false);
                boolean ok = ketThuc(c, de, b[0], "Hết giờ", true);
                c.commit();
                c.setAutoCommit(true);
                if (!ok) continue;
                dem++;
                SuKien.toiTaiKhoan(List.of(b[2]), ThiActions.EVENT_KET_THUC,
                        new KetThuc(b[0], "Hết giờ", "Hết giờ làm bài, bài đã được tự nộp"));
                baoGiamSat(b[1]);
            }
        }
        if (dem > 0) LogService.get().info("Tự nộp " + dem + " bài làm hết giờ");
        return dem;
    }

    /** Ảnh minh họa của câu hỏi trong bài làm / lượt ôn tập của chính sinh viên. */
    public Map<String, String> anh(int maTk, String ten) throws SQLException, IOException {
        if (ten == null || !ten.matches("[0-9a-f-]{36}\\.(png|jpg|gif)")) throw new AppException(ErrorCode.E_VALIDATION, "Tên ảnh không hợp lệ");
        try (Connection c = Database.ketNoi()) {
            Integer co = Sql.so(c, "SELECT 1 FROM cau_hoi ch WHERE ch.anh_minh_hoa = ? AND (EXISTS (SELECT 1 FROM chi_tiet_bai_lam ct "
                    + "JOIN bai_lam bl ON bl.ma_bai_lam = ct.ma_bai_lam JOIN thi_sinh ts ON ts.ma_thi_sinh = bl.ma_thi_sinh "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = ts.ma_xet_dieu_kien JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = x.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien WHERE ct.ma_cau_hoi = ch.ma_cau_hoi AND sv.ma_tai_khoan = ?) "
                    + "OR EXISTS (SELECT 1 FROM chi_tiet_on_tap co JOIN luot_on_tap lo ON lo.ma_luot_on_tap = co.ma_luot_on_tap "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = lo.ma_sinh_vien WHERE co.ma_cau_hoi = ch.ma_cau_hoi AND sv.ma_tai_khoan = ?)) "
                    + "LIMIT 1", ten, maTk, maTk);
            if (co == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Không có quyền xem ảnh này");
        }
        Path p = Path.of("uploads", "anh", ten);
        if (!Files.exists(p)) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy ảnh " + ten);
        return Map.of("ten", ten, "base64", Base64.getEncoder().encodeToString(Files.readAllBytes(p)));
    }

    // ---------- MOD-05-07 ----------
    /** Chỉ trả điểm đã công bố (đã có trong kết quả học tập), không trả chi tiết bài làm. */
    public List<KetQuaSv> ketQua(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT bl.ma_bai_lam, h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan, l.ten_lich_thi, kq.diem_thi, "
                    + "CASE WHEN xl.hinh_thuc IS NOT NULL THEN 'Vi phạm quy chế: ' || xl.hinh_thuc ELSE '' END, kq.thoi_diem_cap_nhat, "
                    + "(SELECT d.trang_thai FROM don_phuc_khao d WHERE d.ma_bai_lam = bl.ma_bai_lam ORDER BY d.ma_don DESC LIMIT 1), "
                    + "(SELECT d.phan_hoi FROM don_phuc_khao d WHERE d.ma_bai_lam = bl.ma_bai_lam ORDER BY d.ma_don DESC LIMIT 1) "
                    + "FROM ket_qua_hoc_tap kq JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = kq.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien JOIN hoc_phan h ON h.ma_hoc_phan = dk.ma_hoc_phan "
                    + "JOIN bai_lam bl ON bl.ma_bai_lam = kq.ma_bai_lam JOIN thi_sinh ts ON ts.ma_thi_sinh = bl.ma_thi_sinh "
                    + "JOIN xet_dieu_kien x ON x.ma_xet_dieu_kien = ts.ma_xet_dieu_kien JOIN danh_sach_thi ds ON ds.ma_danh_sach = x.ma_danh_sach "
                    + "JOIN lich_thi l ON l.ma_lich_thi = ds.ma_lich_thi "
                    + "LEFT JOIN bien_ban_vi_pham bb ON bb.ma_bai_lam = bl.ma_bai_lam LEFT JOIN xu_ly_vi_pham xl ON xl.ma_bien_ban = bb.ma_bien_ban "
                    + "WHERE sv.ma_tai_khoan = ? ORDER BY kq.thoi_diem_cap_nhat DESC",
                    rs -> new KetQuaSv(rs.getInt(1), rs.getString(2), rs.getString(3), Sql.so(rs.getBigDecimal(4)), rs.getString(5),
                            Sql.tg(rs.getTimestamp(6)), rs.getString(7), rs.getString(8)), maTk);
        }
    }

    /** Gửi đơn phúc khảo: lưu lý do, thời điểm gửi, trạng thái Đã gửi (DF-15). */
    public void phucKhao(int maTk, GuiPhucKhao g) throws SQLException {
        if (g.lyDo() == null || g.lyDo().isBlank() || g.lyDo().length() > 1000) {
            throw new AppException(ErrorCode.E_VALIDATION, "Ghi lý do phúc khảo (tối đa 1000 ký tự)");
        }
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer sv = Sql.so(c, "SELECT sv.ma_sinh_vien FROM ket_qua_hoc_tap kq JOIN dang_ky_hoc_phan dk ON dk.ma_dang_ky = kq.ma_dang_ky "
                    + "JOIN sinh_vien sv ON sv.ma_sinh_vien = dk.ma_sinh_vien WHERE kq.ma_bai_lam = ? AND sv.ma_tai_khoan = ?",
                    g.baiLamId(), maTk);
            if (sv == null) throw nghiepVu("Chỉ phúc khảo được bài thi đã công bố điểm của bạn");
            if (Sql.so(c, "SELECT 1 FROM don_phuc_khao WHERE ma_bai_lam = ? AND trang_thai = 'Đã gửi'", g.baiLamId()) != null) {
                throw nghiepVu("Đơn phúc khảo của bài này đang chờ xử lý");
            }
            Sql.capNhat(c, "INSERT INTO don_phuc_khao (ma_sinh_vien, ma_bai_lam, ly_do) VALUES (?, ?, ?)", sv, g.baiLamId(), g.lyDo().trim());
            String ten = Sql.chuoi(c, "SELECT ma_so_sinh_vien || ' - ' || ho_va_ten FROM sinh_vien WHERE ma_sinh_vien = ?", sv);
            ThongBao.guiVaiTro(c, "KHAO_THI", "Đơn phúc khảo mới", "Sinh viên " + ten + " gửi đơn phúc khảo: " + g.lyDo().trim());
            c.commit();
        }
    }
}