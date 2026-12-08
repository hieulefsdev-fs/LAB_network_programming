package vn.edu.dau.exam.server.config;

import vn.edu.dau.exam.common.AppInfo;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Cấu hình server. Thứ tự ưu tiên:
 * 1. Biến môi trường (dùng trên cloud): PORT, DB_URL, DB_USER, DB_PASSWORD
 * 2. File server-local.properties ở thư mục chạy (dùng ở máy local, không đẩy lên GitHub)
 * 3. Giá trị mặc định
 */
public final class AppConfig {
    private final Properties file = new Properties();

    public AppConfig() {
        Path p = Path.of("server-local.properties");
        if (Files.exists(p)) {
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                file.load(r);
            } catch (IOException e) {
                throw new IllegalStateException("Không đọc được server-local.properties", e);
            }
        }
    }

    private String get(String env, String key, String macDinh) {
        String v = System.getenv(env);
        if (v != null && !v.isBlank()) return v.trim();
        return file.getProperty(key, macDinh).trim();
    }

    public int port() { return Integer.parseInt(get("PORT", "server.port", String.valueOf(AppInfo.CONG_MAC_DINH))); }
    public String dbUrl() { return get("DB_URL", "db.url", "jdbc:postgresql://localhost:5432/dau_exam"); }
    public String dbUser() { return get("DB_USER", "db.user", "postgres"); }
    public String dbPassword() { return get("DB_PASSWORD", "db.password", ""); }
}