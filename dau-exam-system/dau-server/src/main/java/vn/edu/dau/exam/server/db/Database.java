package vn.edu.dau.exam.server.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import vn.edu.dau.exam.server.config.AppConfig;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Bể kết nối CSDL (HikariCP) và tạo / cập nhật bảng (Flyway). Chỉ server dùng lớp này. */
public final class Database {
    private static HikariDataSource ds;

    private Database() {}

    public static synchronized void khoiTao(AppConfig cfg) {
        if (ds != null) return;
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(cfg.dbUrl());
        hc.setUsername(cfg.dbUser());
        hc.setPassword(cfg.dbPassword());
        hc.setMaximumPoolSize(10);
        hc.setPoolName("dau-pool");
        ds = new HikariDataSource(hc);
    }

    public static DataSource dataSource() {
        if (ds == null) throw new IllegalStateException("Chưa khởi tạo CSDL");
        return ds;
    }

    public static Connection ketNoi() throws SQLException {
        return dataSource().getConnection();
    }

    /** Chạy các file db/migration/V*.sql chưa được áp dụng. Trả về số migration vừa chạy. */
    public static int migrate() {
        MigrateResult r = Flyway.configure()
                .dataSource(dataSource())
                .locations("classpath:db/migration")
                .load()
                .migrate();
        return r.migrationsExecuted;
    }

    public static int demSoBang() throws SQLException {
        String sql = "SELECT count(*) FROM information_schema.tables "
                + "WHERE table_schema = 'public' AND table_name <> 'flyway_schema_history'";
        try (Connection c = ketNoi(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void dong() {
        if (ds != null) ds.close();
    }
}