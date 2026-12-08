package vn.edu.dau.exam.server.log;

import vn.edu.dau.exam.common.protocol.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Ghi log của server: ra màn hình, ra file logs/server-<ngày>.log và logs/server-<ngày>.jsonl,
 * giữ 5000 bản ghi gần nhất trong bộ nhớ cho tab Log / Quản lý lỗi.
 */
public final class LogService {
    private static final LogService INSTANCE = new LogService();
    private static final int GIU_TOI_DA = 5000;
    /** Che giá trị nhạy cảm trong JSON trước khi ghi log. */
    private static final Pattern NHAY_CAM = Pattern.compile(
            "(\"(?:matKhau|matKhauMoi|ma2Lop|ma|laDapAnDung|password|anhBase64|base64)\"\\s*:\\s*)(\"[^\"]*\"|true|false|-?\\d+)");

    private final Deque<LogRecord> boNho = new ArrayDeque<>();
    private final List<Consumer<LogRecord>> listeners = new CopyOnWriteArrayList<>();
    private final Path thuMuc = Path.of("logs");
    private volatile boolean inRaManHinh = true;

    private LogService() {}

    public static LogService get() { return INSTANCE; }

    public void setInRaManHinh(boolean b) { inRaManHinh = b; }

    public void addListener(Consumer<LogRecord> l) { listeners.add(l); }

    public static String che(String s) {
        return s == null ? null : NHAY_CAM.matcher(s).replaceAll("$1\"***\"");
    }

    public void info(String noiDung) { log("INFO", null, null, null, null, null, null, null, noiDung, null); }
    public void warn(String noiDung) { log("WARN", null, null, null, null, null, null, null, noiDung, null); }
    public void error(String noiDung, Throwable t) { log("ERROR", null, null, null, null, null, "E_SERVER", null, noiDung, stack(t)); }

    public void log(String mucDo, String ip, String taiKhoan, String action, String requestId, String trangThai,
                    String maLoi, Long ms, String noiDung, String chiTiet) {
        write(new LogRecord(LocalDateTime.now(), mucDo, "SERVER", ip, taiKhoan, action, requestId,
                trangThai, maLoi, ms, noiDung, che(chiTiet)));
    }

    public synchronized void write(LogRecord r) {
        boNho.addLast(r);
        while (boNho.size() > GIU_TOI_DA) boNho.removeFirst();
        String line = r.toLogLine();
        if (inRaManHinh) System.out.println(line);
        try {
            Files.createDirectories(thuMuc);
            String ngay = LocalDate.now().toString();
            Files.writeString(thuMuc.resolve("server-" + ngay + ".log"), line + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            Files.writeString(thuMuc.resolve("server-" + ngay + ".jsonl"), Json.toLine(r) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Không ghi được file log: " + e.getMessage());
        }
        for (Consumer<LogRecord> l : listeners) {
            try { l.accept(r); } catch (RuntimeException ignored) { }
        }
    }

    public synchronized List<LogRecord> ganDay() { return new ArrayList<>(boNho); }

    public static String stack(Throwable t) {
        if (t == null) return null;
        java.io.StringWriter sw = new java.io.StringWriter();
        t.printStackTrace(new java.io.PrintWriter(sw));
        return sw.toString();
    }
}