package vn.edu.dau.exam.server.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Tiện ích JDBC ngắn gọn cho các DAO (tham số luôn truyền qua PreparedStatement). */
public final class Sql {
    private Sql() {}

    public static PreparedStatement ps(Connection c, String sql, Object... p) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
        return ps;
    }

    /** Số nguyên ở cột 1 của dòng đầu; không có dòng nào thì null. */
    public static Integer so(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = ps(c, sql, p); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : null;
        }
    }

    /** Chuỗi ở cột 1 của dòng đầu; không có dòng nào thì null. */
    public static String chuoi(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = ps(c, sql, p); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    public static int capNhat(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = ps(c, sql, p)) {
            return ps.executeUpdate();
        }
    }

    /** Đọc một dòng ResultSet thành đối tượng. */
    @FunctionalInterface
    public interface Dong<T> {
        T doc(ResultSet rs) throws SQLException;
    }

    /** Danh sách đối tượng từ câu SELECT. */
    public static <T> List<T> ds(Connection c, String sql, Dong<T> f, Object... p) throws SQLException {
        List<T> kq = new ArrayList<>();
        try (PreparedStatement ps = ps(c, sql, p); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) kq.add(f.doc(rs));
        }
        return kq;
    }

    /** Thời điểm dạng chuỗi ISO (null giữ null). */
    public static String tg(Timestamp t) {
        return t == null ? null : t.toLocalDateTime().withNano(0).toString();
    }

    /** Số thực ở cột kiểu NUMERIC (null giữ null). */
    public static Double so(java.math.BigDecimal d) {
        return d == null ? null : d.doubleValue();
    }

    /** Integer ở cột có thể NULL. */
    public static Integer soHoacNull(ResultSet rs, int cot) throws SQLException {
        int v = rs.getInt(cot);
        return rs.wasNull() ? null : v;
    }
}