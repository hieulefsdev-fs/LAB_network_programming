package vn.edu.dau.exam.server.mod03_coithi.service;

import vn.edu.dau.exam.common.dto.CoiThiDto.CanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.DoiCanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.DuyetPhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.GuiYeuCau;
import vn.edu.dau.exam.common.dto.CoiThiDto.Khoa;
import vn.edu.dau.exam.common.dto.CoiThiDto.LichCoi;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThemCanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.YeuCau;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.log.LogService;
import vn.edu.dau.exam.server.mod03_coithi.dao.CoiThiDao;
import vn.edu.dau.exam.server.mod03_coithi.dao.CoiThiDao.PhongCan;
import vn.edu.dau.exam.server.thongbao.ThongBao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** MOD-03 Phân công coi thi: yêu cầu (03-01), tự động (03-02), thủ công (03-03), gửi và xác nhận (03-04). */
public class PhanCongService {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final CoiThiDao dao = new CoiThiDao();

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    private static boolean duocSua(YeuCau y) {
        return "Chờ".equals(y.trangThai()) || "Cần sửa".equals(y.trangThai());
    }

    // ================= Phòng Khảo thí =================
    public List<Khoa> dsKhoa() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT ma_khoa, ky_hieu_khoa, ten_khoa FROM khoa ORDER BY ky_hieu_khoa",
                    rs -> new Khoa(rs.getInt(1), rs.getString(2), rs.getString(3)));
        }
    }

    public List<YeuCau> dsYeuCauKt(int lichThi) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.yeuCauTheoLich(c, lichThi);
        }
    }

    /** MOD-03-01: tạo yêu cầu trạng thái Chờ và gửi cho Khoa (DF-05). */
    public void guiYeuCau(int maTk, GuiYeuCau g) throws SQLException {
        if (g.soCanBoMoiPhong() < 1 || g.soCanBoMoiPhong() > 5) throw loi("Số cán bộ mỗi phòng từ 1 đến 5");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer kt = Sql.so(c, "SELECT ma_can_bo_khao_thi FROM can_bo_khao_thi WHERE ma_tai_khoan = ?", maTk);
            if (kt == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ cán bộ khảo thí");
            String lich = Sql.chuoi(c, "SELECT ten_lich_thi FROM lich_thi WHERE ma_lich_thi = ?", g.lichThiId());
            if (lich == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy lịch thi");
            String khoa = Sql.chuoi(c, "SELECT ten_khoa FROM khoa WHERE ma_khoa = ?", g.khoaId());
            if (khoa == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy khoa");
            if (Sql.so(c, "SELECT 1 FROM yeu_cau_coi_thi WHERE ma_lich_thi = ? AND ma_khoa = ?", g.lichThiId(), g.khoaId()) != null) {
                throw nghiepVu("Đã gửi yêu cầu cho khoa này trong lịch thi");
            }
            List<PhongCan> phong = dao.phongCanCoiThi(c, g.lichThiId());
            if (phong.isEmpty()) throw nghiepVu("Lịch thi chưa có phòng nào đã xếp thí sinh (MOD-02-06)");
            Sql.capNhat(c, "INSERT INTO yeu_cau_coi_thi (ma_lich_thi, ma_khoa, ma_can_bo_kt_gui, so_can_bo_moi_phong) "
                    + "VALUES (?, ?, ?, ?)", g.lichThiId(), g.khoaId(), kt, g.soCanBoMoiPhong());
            for (int tk : Sql.ds(c, "SELECT ma_tai_khoan FROM can_bo_khoa WHERE ma_khoa = ?", rs -> rs.getInt(1), g.khoaId())) {
                ThongBao.gui(c, tk, "Yêu cầu cán bộ coi thi", "Phòng Khảo thí yêu cầu " + g.soCanBoMoiPhong()
                        + " cán bộ / phòng cho " + phong.size() + " phòng thi của " + lich);
            }
            c.commit();
        }
    }

    public List<PhanCong> dsPhanCongKt(int yeuCau) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            YeuCau y = dao.yeuCau(c, yeuCau);
            if (y == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy yêu cầu coi thi");
            return dao.phanCong(c, y);
        }
    }

    /** MOD-03-04: Phòng Khảo thí đồng ý (Đã xác nhận, thông báo + email lịch coi thi) hoặc yêu cầu sửa. */
    public String duyet(DuyetPhanCong d) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            YeuCau y = dao.yeuCau(c, d.yeuCauId());
            if (y == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy yêu cầu coi thi");
            if (!"Đã gửi".equals(y.trangThai())) throw nghiepVu("Khoa chưa gửi phân công (trạng thái: " + y.trangThai() + ")");
            String kq;
            if (!d.dongY()) {
                if (d.phanHoi() == null || d.phanHoi().isBlank()) throw loi("Ghi phản hồi để Khoa điều chỉnh");
                Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET trang_thai = 'Cần sửa', phan_hoi_cua_khao_thi = ? WHERE ma_yeu_cau = ?",
                        d.phanHoi().trim(), y.yeuCauId());
                for (int tk : Sql.ds(c, "SELECT ma_tai_khoan FROM can_bo_khoa WHERE ma_khoa = ?", rs -> rs.getInt(1), y.khoaId())) {
                    ThongBao.gui(c, tk, "Phân công coi thi cần sửa", y.lichThi() + ": " + d.phanHoi().trim());
                }
                kq = "Đã gửi phản hồi, Khoa điều chỉnh rồi gửi lại";
            } else {
                Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET trang_thai = 'Đã xác nhận', thoi_diem_kt_xac_nhan = NOW(), "
                        + "phan_hoi_cua_khao_thi = ? WHERE ma_yeu_cau = ?", d.phanHoi(), y.yeuCauId());
                Map<Integer, StringBuilder> lich = new HashMap<>();
                Map<Integer, String> email = new HashMap<>();
                for (PhanCong p : dao.phanCong(c, y)) {
                    if (p.canBoId() == null) continue;
                    int tk = Sql.so(c, "SELECT ma_tai_khoan FROM can_bo_coi_thi WHERE ma_can_bo_coi_thi = ?", p.canBoId());
                    lich.computeIfAbsent(tk, k -> new StringBuilder()).append("\n- ").append(p.ngay().format(NGAY)).append(' ')
                            .append(p.gioBatDau().format(GIO)).append('-').append(p.gioKetThuc().format(GIO))
                            .append(" phòng ").append(p.phong()).append(" (").append(p.hocPhan()).append(')');
                    email.put(tk, Sql.chuoi(c, "SELECT email FROM tai_khoan WHERE ma_tai_khoan = ?", tk));
                }
                for (Map.Entry<Integer, StringBuilder> e : lich.entrySet()) {
                    ThongBao.gui(c, e.getKey(), "Lịch coi thi", y.lichThi() + ":" + e.getValue(), true);
                    LogService.get().info("Đánh dấu gửi email lịch coi thi tới " + email.get(e.getKey()));
                }
                kq = "Đã xác nhận phân công, gửi lịch coi thi tới " + lich.size() + " cán bộ";
            }
            c.commit();
            return kq;
        }
    }

    // ================= Khoa / Trưởng bộ môn =================
    private int khoaCuaToi(Connection c, int maTk) throws SQLException {
        Integer k = Sql.so(c, "SELECT ma_khoa FROM can_bo_khoa WHERE ma_tai_khoan = ?", maTk);
        if (k == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ cán bộ khoa");
        return k;
    }

    private YeuCau yeuCauCuaKhoa(Connection c, int maTk, int yeuCau) throws SQLException {
        YeuCau y = dao.yeuCau(c, yeuCau);
        if (y == null || y.khoaId() != khoaCuaToi(c, maTk)) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy yêu cầu");
        return y;
    }

    public List<YeuCau> dsYeuCauKhoa(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.yeuCauTheoKhoa(c, khoaCuaToi(c, maTk));
        }
    }

    public List<CanBo> dsCanBo(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.canBo(c, khoaCuaToi(c, maTk));
        }
    }

    public List<PhanCong> dsPhanCongKhoa(int maTk, int yeuCau) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.phanCong(c, yeuCauCuaKhoa(c, maTk, yeuCau));
        }
    }

    /** Thuật toán 4.4.4: xét phòng theo ngày giờ, mỗi phòng chọn k cán bộ rảnh có ít buổi coi thi nhất. */
    public Map<String, Object> tuDong(int maTk, int yeuCau) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            YeuCau y = yeuCauCuaKhoa(c, maTk, yeuCau);
            if (!duocSua(y)) throw nghiepVu("Yêu cầu đang ở trạng thái " + y.trangThai() + ", không phân công lại được");
            int cbk = Sql.so(c, "SELECT ma_can_bo_khoa FROM can_bo_khoa WHERE ma_tai_khoan = ?", maTk);
            List<PhongCan> phong = dao.phongCanCoiThi(c, y.lichThiId());
            if (phong.isEmpty()) throw nghiepVu("Lịch thi chưa có phòng nào đã xếp thí sinh");
            Sql.capNhat(c, "DELETE FROM phan_cong_coi_thi WHERE ma_yeu_cau = ?", y.yeuCauId());
            Map<Integer, Integer> soBuoi = new HashMap<>();
            List<CanBo> canBo = dao.canBo(c, y.khoaId());
            for (CanBo cb : canBo) soBuoi.put(cb.canBoId(), cb.soBuoiCoi());
            int thieu = 0, tao = 0;
            for (PhongCan p : phong) {
                List<CanBo> ungVien = new ArrayList<>();
                for (CanBo cb : canBo) {
                    if (dao.trungLich(c, cb.canBoId(), p.ngay(), p.bd(), p.kt(), 0) == null) ungVien.add(cb);
                }
                ungVien.sort(Comparator.comparingInt((CanBo cb) -> soBuoi.get(cb.canBoId())).thenComparing(CanBo::maSo));
                List<CanBo> chon = ungVien.subList(0, Math.min(y.soCanBoMoiPhong(), ungVien.size()));
                for (CanBo cb : chon) {
                    Sql.capNhat(c, "INSERT INTO phan_cong_coi_thi (ma_yeu_cau, ma_phong_thi_cua_ca, ma_can_bo_coi_thi, cach_phan_cong) "
                            + "VALUES (?, ?, ?, 'Tự động')", y.yeuCauId(), p.phongCaId(), cb.canBoId());
                    soBuoi.merge(cb.canBoId(), 1, Integer::sum);
                    tao++;
                }
                thieu += y.soCanBoMoiPhong() - chon.size();
            }
            Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET ma_can_bo_khoa = ?, so_can_bo_con_thieu = ? WHERE ma_yeu_cau = ?",
                    cbk, thieu, y.yeuCauId());
            c.commit();
            return Map.of("soPhong", phong.size(), "soPhanCong", tao, "soThieu", thieu);
        }
    }

    private void capNhatThieu(Connection c, YeuCau y) throws SQLException {
        int thieu = (int) dao.phanCong(c, y).stream().filter(p -> p.canBoId() == null).count();
        Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET so_can_bo_con_thieu = ? WHERE ma_yeu_cau = ?", thieu, y.yeuCauId());
    }

    private void kiemTraCanBo(Connection c, YeuCau y, int canBo, PhanCong p, int boQua) throws SQLException {
        Integer khoa = Sql.so(c, "SELECT ma_khoa FROM can_bo_coi_thi WHERE ma_can_bo_coi_thi = ?", canBo);
        if (khoa == null || khoa != y.khoaId()) throw loi("Cán bộ không thuộc khoa");
        if (Sql.so(c, "SELECT 1 FROM phan_cong_coi_thi WHERE ma_phong_thi_cua_ca = ? AND ma_can_bo_coi_thi = ? "
                + "AND ma_phan_cong <> ?", p.phongCaId(), canBo, boQua) != null) {
            throw nghiepVu("Cán bộ đã được phân công phòng này");
        }
        String trung = dao.trungLich(c, canBo, p.ngay(), p.gioBatDau(), p.gioKetThuc(), boQua);
        if (trung != null) throw nghiepVu("Trùng lịch: cán bộ " + trung);
    }

    /** MOD-03-03: đổi cán bộ, chặn nếu trùng lịch dạy / lịch coi thi, ghi Thủ công và lý do. */
    public void doiCanBo(int maTk, DoiCanBo d) throws SQLException {
        if (d.lyDo() == null || d.lyDo().isBlank()) throw loi("Ghi lý do đổi cán bộ");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            Integer yc = Sql.so(c, "SELECT ma_yeu_cau FROM phan_cong_coi_thi WHERE ma_phan_cong = ?", d.phanCongId());
            if (yc == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy dòng phân công");
            YeuCau y = yeuCauCuaKhoa(c, maTk, yc);
            if (!duocSua(y)) throw nghiepVu("Phân công đã gửi / đã xác nhận, không đổi được");
            PhanCong p = dao.phanCong(c, y).stream().filter(x -> Integer.valueOf(d.phanCongId()).equals(x.phanCongId()))
                    .findFirst().orElseThrow(() -> new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy dòng phân công"));
            if (p.canBoId() == d.canBoMoiId()) throw loi("Chọn cán bộ khác cán bộ hiện tại");
            kiemTraCanBo(c, y, d.canBoMoiId(), p, d.phanCongId());
            Sql.capNhat(c, "UPDATE phan_cong_coi_thi SET ma_can_bo_coi_thi = ?, cach_phan_cong = 'Thủ công', ly_do_doi_can_bo = ? "
                    + "WHERE ma_phan_cong = ?", d.canBoMoiId(), d.lyDo().trim(), d.phanCongId());
            c.commit();
        }
    }

    /** Bổ sung cán bộ vào chỗ còn thiếu (thủ công). */
    public void themCanBo(int maTk, ThemCanBo t) throws SQLException {
        if (t.lyDo() == null || t.lyDo().isBlank()) throw loi("Ghi lý do bổ sung cán bộ");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            YeuCau y = yeuCauCuaKhoa(c, maTk, t.yeuCauId());
            if (!duocSua(y)) throw nghiepVu("Phân công đã gửi / đã xác nhận, không sửa được");
            PhanCong cho = dao.phanCong(c, y).stream().filter(x -> x.phongCaId() == t.phongCaId() && x.canBoId() == null)
                    .findFirst().orElseThrow(() -> nghiepVu("Phòng này đã đủ cán bộ"));
            kiemTraCanBo(c, y, t.canBoId(), cho, 0);
            Sql.capNhat(c, "INSERT INTO phan_cong_coi_thi (ma_yeu_cau, ma_phong_thi_cua_ca, ma_can_bo_coi_thi, cach_phan_cong, "
                    + "ly_do_doi_can_bo) VALUES (?, ?, ?, 'Thủ công', ?)", y.yeuCauId(), t.phongCaId(), t.canBoId(), t.lyDo().trim());
            if (Sql.so(c, "SELECT ma_can_bo_khoa FROM yeu_cau_coi_thi WHERE ma_yeu_cau = ? AND ma_can_bo_khoa IS NOT NULL",
                    y.yeuCauId()) == null) {
                Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET ma_can_bo_khoa = (SELECT ma_can_bo_khoa FROM can_bo_khoa "
                        + "WHERE ma_tai_khoan = ?) WHERE ma_yeu_cau = ?", maTk, y.yeuCauId());
            }
            capNhatThieu(c, y);
            c.commit();
        }
    }

    /** MOD-03-04 bước 1: Khoa gửi phân công (Đã gửi, DF-06). */
    public String gui(int maTk, int yeuCau) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            YeuCau y = yeuCauCuaKhoa(c, maTk, yeuCau);
            if (!duocSua(y)) throw nghiepVu("Phân công đang ở trạng thái " + y.trangThai());
            capNhatThieu(c, y);
            y = dao.yeuCau(c, yeuCau);
            if (y.soPhanCong() == 0) throw nghiepVu("Chưa phân công cán bộ nào, bấm Phân công tự động trước");
            Sql.capNhat(c, "UPDATE yeu_cau_coi_thi SET trang_thai = 'Đã gửi' WHERE ma_yeu_cau = ?", yeuCau);
            String noiDung = "Khoa " + y.khoa() + " gửi phân công " + y.soPhanCong() + " lượt cán bộ cho " + y.lichThi()
                    + (y.soCanBoConThieu() > 0 ? ". Còn thiếu " + y.soCanBoConThieu() + " cán bộ, đề nghị bổ sung từ đơn vị khác" : "");
            ThongBao.guiVaiTro(c, "KHAO_THI", "Phân công coi thi chờ xác nhận", noiDung);
            c.commit();
            return y.soCanBoConThieu() > 0 ? "Đã gửi, báo Phòng Khảo thí còn thiếu " + y.soCanBoConThieu() + " cán bộ"
                    : "Đã gửi phân công cho Phòng Khảo thí";
        }
    }

    // ================= Cán bộ coi thi =================
    public List<LichCoi> lichCoi(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return dao.lichCoi(c, maTk);
        }
    }
}