package vn.edu.dau.exam.server.log;

import com.fasterxml.jackson.databind.SerializationFeature;
import vn.edu.dau.exam.common.protocol.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Xuất danh sách log ra .log, .txt hoặc .json. */
public final class LogExporter {
    public enum DinhDang { LOG, TXT, JSON }

    private LogExporter() {}

    public static DinhDang theoDuoiFile(Path p) {
        String n = p.getFileName().toString().toLowerCase();
        if (n.endsWith(".json")) return DinhDang.JSON;
        if (n.endsWith(".txt")) return DinhDang.TXT;
        return DinhDang.LOG;
    }

    public static void xuat(List<LogRecord> ds, Path file) throws IOException {
        String noiDung = switch (theoDuoiFile(file)) {
            case JSON -> Json.MAPPER.copy().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(ds);
            case TXT -> bang(ds);
            case LOG -> {
                StringBuilder sb = new StringBuilder();
                for (LogRecord r : ds) sb.append(r.toLogLine()).append('\n');
                yield sb.toString();
            }
        };
        Files.writeString(file, noiDung, StandardCharsets.UTF_8);
    }

    private static String bang(List<LogRecord> ds) {
        String fmt = "%-23s | %-5s | %-21s | %-15s | %-22s | %-6s | %-16s | %s%n";
        StringBuilder sb = new StringBuilder(String.format(fmt, "Thời gian", "Mức", "IP", "Tài khoản",
                "Action", "KQ", "Mã lỗi", "Nội dung"));
        sb.append("-".repeat(140)).append('\n');
        for (LogRecord r : ds) {
            sb.append(String.format(fmt, r.thoiGian().format(LogRecord.FMT), r.mucDo(), n(r.ip()), n(r.taiKhoan()),
                    n(r.action()), n(r.trangThai()), n(r.maLoi()), n(r.noiDung())));
        }
        return sb.toString();
    }

    private static String n(String s) { return s == null ? "" : s; }
}