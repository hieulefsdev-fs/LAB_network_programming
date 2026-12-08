package vn.edu.dau.exam.server.thongbao;

import vn.edu.dau.exam.common.action.TbActions;
import vn.edu.dau.exam.common.dto.TbDto;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Lưu thông báo vào bảng thong_bao và đẩy EVENT THONG_BAO tới người nhận đang kết nối. */
public final class ThongBao {
    private ThongBao() {}

    public static void gui(Connection c, int maTk, String tieuDe, String noiDung) throws SQLException {
        gui(c, maTk, tieuDe, noiDung, false);
    }

    /** guiEmail = TRUE: đánh dấu thông báo cần gửi kèm email (DF-07). */
    public static void gui(Connection c, int maTk, String tieuDe, String noiDung, boolean guiEmail) throws SQLException {
        int id;
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO thong_bao (ma_tai_khoan_nhan, tieu_de, noi_dung, gui_email) "
                + "VALUES (?, ?, ?, ?) RETURNING ma_thong_bao")) {
            ps.setInt(1, maTk);
            ps.setString(2, tieuDe);
            ps.setString(3, noiDung);
            ps.setBoolean(4, guiEmail);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                id = rs.getInt(1);
            }
        }
        TbDto tb = new TbDto(id, tieuDe, noiDung, false, LocalDateTime.now().toString());
        ConnectionManager.get().guiToi(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk,
                Message.event(TbActions.EVENT_THONG_BAO, tb));
    }

    /** Gửi cho mọi tài khoản đang hoạt động của một vai trò. Trả về số người nhận. */
    public static int guiVaiTro(Connection c, String vaiTro, String tieuDe, String noiDung) throws SQLException {
        List<Integer> ds = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT ma_tai_khoan FROM tai_khoan WHERE vai_tro = ? AND trang_thai <> 'Khóa'")) {
            ps.setString(1, vaiTro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(rs.getInt(1));
            }
        }
        for (int id : ds) gui(c, id, tieuDe, noiDung);
        return ds.size();
    }

    public static List<TbDto> ds(Connection c, int maTk) throws SQLException {
        List<TbDto> kq = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT ma_thong_bao, tieu_de, noi_dung, da_doc, thoi_diem_gui "
                + "FROM thong_bao WHERE ma_tai_khoan_nhan = ? ORDER BY ma_thong_bao DESC LIMIT 100")) {
            ps.setInt(1, maTk);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    kq.add(new TbDto(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4),
                            rs.getTimestamp(5).toLocalDateTime().toString()));
                }
            }
        }
        return kq;
    }

    public static int daDoc(Connection c, int maTk) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE thong_bao SET da_doc = TRUE WHERE ma_tai_khoan_nhan = ? AND NOT da_doc")) {
            ps.setInt(1, maTk);
            return ps.executeUpdate();
        }
    }
}