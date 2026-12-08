package vn.edu.dau.exam.server.mod02_tochuc.service;

import vn.edu.dau.exam.common.dto.KtDto;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.KtDto.KhoCau;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.KtDto.YeuCauBoSung;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod02_tochuc.dao.KhaoThiDao;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** MOD-02-01 tiếp nhận ngân hàng, MOD-02-02 lịch thi, MOD-02-03 đề thi. */
public class KhaoThiService {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KhaoThiDao dao = new KhaoThiDao();

    private int canBo(Connection c, int maTk) throws SQLException {
        Integer cb = dao.maCanBo(c, maTk);
        if (cb == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ cán bộ khảo thí");
        return cb;
    }

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    // ---------- MOD-02-01 ----------
    /** Chưa đủ câu: gửi thông báo yêu cầu bổ sung tới giảng viên (DF-02). */
    public void yeuCauBoSung(YeuCauBoSung y) throws SQLException {
        if (y.soCau() < 1 || y.soCau() > 500) throw loi("Số câu cần bổ sung từ 1 đến 500");
        String ghiChu = y.ghiChu() == null ? "" : y.ghiChu().trim();
        if (ghiChu.length() > 500) throw loi("Ghi chú tối đa 500 ký tự");
        try (Connection c = Database.ketNoi()) {
            Integer maTkGv = Sql.so(c, "SELECT g.ma_tai_khoan FROM ngan_hang_cau_hoi n JOIN giang_vien g "
                    + "ON g.ma_giang_vien = n.ma_giang_vien WHERE n.ma_ngan_hang = ?", y.nganHangId());
            if (maTkGv == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy ngân hàng " + y.nganHangId());
            String hp = Sql.chuoi(c, "SELECT h.ky_hieu_hoc_phan || ' - ' || h.ten_hoc_phan FROM ngan_hang_cau_hoi n "
                    + "JOIN hoc_phan h ON h.ma_hoc_phan = n.ma_hoc_phan WHERE n.ma_ngan_hang = ?", y.nganHangId());
            ThongBao.gui(c, maTkGv, "Yêu cầu bổ sung câu hỏi", "Phòng Khảo thí yêu cầu bổ sung " + y.soCau()
                    + " câu hỏi học phần " + hp + (ghiChu.isEmpty() ? "" : ". Ghi chú: " + ghiChu));
        }
    }

    // ---------- MOD-02-02 Lịch thi ----------
    public List<LichThi> luuLichThi(int maTk, LichThi l) throws SQLException {
        if (l.tenLichThi() == null || l.tenLichThi().isBlank() || l.tenLichThi().length() > 150) {
            throw loi("Tên lịch thi bắt buộc, tối đa 150 ký tự");
        }
        if (!KtDto.LOAI_LICH.contains(l.loai())) throw loi("Loại lịch thi phải là Giữa kỳ / Cuối kỳ / Thi lại");
        if (l.tuNgay() == null || l.denNgay() == null) throw loi("Nhập từ ngày và đến ngày");
        if (l.tuNgay().isAfter(l.denNgay())) throw loi("Từ ngày phải trước hoặc bằng đến ngày");
        try (Connection c = Database.ketNoi()) {
            int cb = canBo(c, maTk);
            HocKy hk = dao.hocKy(c).stream().filter(h -> h.hocKyId() == l.hocKyId()).findFirst()
                    .orElseThrow(() -> loi("Học kỳ không tồn tại"));
            if (l.tuNgay().isBefore(hk.batDau()) || l.denNgay().isAfter(hk.ketThuc())) {
                throw loi("Thời gian thi phải nằm trong học kỳ (" + hk.batDau().format(NGAY) + " - " + hk.ketThuc().format(NGAY) + ")");
            }
            if (l.lichThiId() != null && Sql.so(c, "SELECT 1 FROM lich_thi WHERE ma_lich_thi = ? "
                    + "AND thoi_diem_cong_bo IS NOT NULL", l.lichThiId()) != null) {
                throw new AppException(ErrorCode.E_BUSINESS, "Lịch thi đã công bố, không sửa được");
            }
            if (l.lichThiId() == null) dao.themLichThi(c, l, cb);
            else dao.suaLichThi(c, l);
            return dao.dsLichThi(c);
        }
    }

    public List<LichThi> xoaLichThi(int lichThiId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            int soDe = Sql.so(c, "SELECT COUNT(*) FROM de_thi WHERE ma_lich_thi = ?", lichThiId);
            if (soDe > 0) throw new AppException(ErrorCode.E_BUSINESS, "Lịch thi đã có " + soDe + " đề thi, xóa đề thi trước");
            Sql.capNhat(c, "DELETE FROM lich_thi WHERE ma_lich_thi = ?", lichThiId);
            return dao.dsLichThi(c);
        }
    }

    // ---------- MOD-02-03 Đề thi ----------
    public List<DeThi> luuDeThi(int maTk, DeThi d) throws SQLException {
        if (d.soCau() < 1 || d.soCau() > 200) throw loi("Số câu từ 1 đến 200");
        if (d.thoiLuongPhut() < 5 || d.thoiLuongPhut() > 300) throw loi("Thời lượng từ 5 đến 300 phút");
        if (d.tiLeNhanBiet() < 0 || d.tiLeThongHieu() < 0 || d.tiLeVanDung() < 0
                || d.tiLeNhanBiet() + d.tiLeThongHieu() + d.tiLeVanDung() != 100) {
            throw loi("Tổng tỉ lệ Nhận biết + Thông hiểu + Vận dụng phải bằng 100%");
        }
        if (!KtDto.CACH_TAO_DE.contains(d.cachTaoDe())) throw loi("Cách tạo đề phải là Random hoặc GV duyệt");
        try (Connection c = Database.ketNoi()) {
            int cb = canBo(c, maTk);
            if (Sql.so(c, "SELECT 1 FROM lich_thi WHERE ma_lich_thi = ?", d.lichThiId()) == null) {
                throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy lịch thi");
            }
            Integer trung = Sql.so(c, "SELECT ma_de_thi FROM de_thi WHERE ma_lich_thi = ? AND ma_hoc_phan = ?",
                    d.lichThiId(), d.hocPhanId());
            if (trung != null && !trung.equals(d.deThiId())) {
                throw new AppException(ErrorCode.E_BUSINESS, "Lịch thi này đã có đề cho học phần đã chọn");
            }
            if (d.deThiId() != null && Sql.so(c, "SELECT COUNT(*) FROM ca_thi WHERE ma_de_thi = ?", d.deThiId()) > 0) {
                throw new AppException(ErrorCode.E_BUSINESS, "Đề thi đã có ca thi, không sửa được");
            }
            kiemTraKho(dao.khoCau(c, d.hocPhanId()), d);
            if (d.deThiId() == null) dao.themDeThi(c, d, cb);
            else dao.suaDeThi(c, d);
            return dao.dsDeThi(c, d.lichThiId());
        }
    }

    /** Bước 2 MOD-02-03: kho câu đã gửi của học phần phải đủ cho từng mức độ. */
    static void kiemTraKho(KhoCau kho, DeThi d) {
        int[] can = KtDto.phanBo(d.soCau(), d.tiLeNhanBiet(), d.tiLeThongHieu(), d.tiLeVanDung());
        int[] co = {kho.nhanBiet(), kho.thongHieu(), kho.vanDung()};
        String[] ten = {"Nhận biết", "Thông hiểu", "Vận dụng"};
        StringBuilder thieu = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (can[i] > co[i]) thieu.append(thieu.isEmpty() ? "" : "; ").append(ten[i]).append(" cần ").append(can[i])
                    .append(" câu, kho có ").append(co[i]);
        }
        if (!thieu.isEmpty()) {
            throw new AppException(ErrorCode.E_BUSINESS, "Kho câu không đủ: " + thieu + ". Hãy yêu cầu giảng viên bổ sung");
        }
    }

    public List<DeThi> xoaDeThi(int deThiId) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Integer lich = Sql.so(c, "SELECT ma_lich_thi FROM de_thi WHERE ma_de_thi = ?", deThiId);
            if (lich == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy đề thi");
            if (Sql.so(c, "SELECT COUNT(*) FROM ca_thi WHERE ma_de_thi = ?", deThiId) > 0) {
                throw new AppException(ErrorCode.E_BUSINESS, "Đề thi đã có ca thi, không xóa được");
            }
            Sql.capNhat(c, "DELETE FROM de_thi WHERE ma_de_thi = ?", deThiId);
            return dao.dsDeThi(c, lich);
        }
    }
}