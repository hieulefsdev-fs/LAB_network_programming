package vn.edu.dau.exam.client.log;

import com.fasterxml.jackson.databind.SerializationFeature;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Nhật ký phía client: ghi logs/client-<ngày>.log + .jsonl, giữ 2000 dòng để xem và xuất file. */
public final class ClientLog {
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final ClientLog INSTANCE = new ClientLog();
    private static final int GIU_TOI_DA = 2000;

    public record Dong(LocalDateTime thoiGian, String mucDo, String chieu, String action, String requestId,
                       String trangThai, String maLoi, Long ms, String noiDung) {
        public boolean laLoi() { return !"INFO".equals(mucDo); }

        public String toLogLine() {
            StringBuilder sb = new StringBuilder(thoiGian.format(FMT)).append(' ').append(String.format("%-5s", mucDo));
            for (Object o : new Object[]{chieu, action, requestId, trangThai, maLoi, ms == null ? null : ms + "ms"}) {
                if (o != null && !o.toString().isEmpty()) sb.append(' ').append(o);
            }
            return sb.append(" - ").append(n(noiDung)).toString();
        }
    }

    private final List<Dong> ds = new ArrayList<>();
    private final List<Consumer<Dong>> listeners = new CopyOnWriteArrayList<>();

    private ClientLog() {}

    public static ClientLog get() { return INSTANCE; }

    public void info(String s) { ghi(new Dong(LocalDateTime.now(), "INFO", "", null, null, null, null, null, s)); }

    public void loi(String action, String id, String maLoi, String s) {
        ghi(new Dong(LocalDateTime.now(), "ERROR", "", action, id, "ERROR", maLoi, null, s));
    }

    public void gui(Message req, String json) {
        ghi(new Dong(LocalDateTime.now(), "INFO", "->", req.getAction(), req.getId(), null, null, null, anDi(json)));
    }

    public void nhan(Message res, long ms) {
        String data = res.getData() == null ? "" : " | " + anDi(res.getData().toString());
        ghi(new Dong(LocalDateTime.now(), res.isOk() ? "INFO" : "WARN", "<-", res.getAction(), res.getId(),
                res.getStatus(), res.getErrorCode(), ms, n(res.getMessage()) + data));
    }

    public void suKien(Message ev) {
        ghi(new Dong(LocalDateTime.now(), "INFO", "<-", ev.getEvent(), null, "EVENT", null, null,
                ev.getData() == null ? "" : anDi(ev.getData().toString())));
    }

    private void ghi(Dong d) {
        synchronized (ds) {
            ds.add(d);
            if (ds.size() > GIU_TOI_DA) ds.remove(0);
        }
        System.out.println(d.toLogLine());
        try {
            Path dir = Path.of("logs");
            Files.createDirectories(dir);
            String ngay = LocalDate.now().toString();
            Files.writeString(dir.resolve("client-" + ngay + ".log"), d.toLogLine() + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            Files.writeString(dir.resolve("client-" + ngay + ".jsonl"), Json.toLine(d) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) { }
        listeners.forEach(l -> l.accept(d));
    }

    public List<Dong> tatCa() {
        synchronized (ds) { return new ArrayList<>(ds); }
    }

    public void xoa() {
        synchronized (ds) { ds.clear(); }
    }

    public void lang(Consumer<Dong> l) { listeners.add(l); }

    public void boLang(Consumer<Dong> l) { listeners.remove(l); }

    /** Xuất theo đuôi file: .json (mảng JSON), .txt (bảng), còn lại .log (mỗi dòng 1 bản ghi). */
    public static void xuat(List<Dong> ds, Path file) throws IOException {
        String ten = file.getFileName().toString().toLowerCase();
        StringBuilder sb = new StringBuilder();
        if (ten.endsWith(".json")) {
            sb.append(Json.MAPPER.copy().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(ds));
        } else if (ten.endsWith(".txt")) {
            String f = "%-23s | %-5s | %-2s | %-16s | %-6s | %-6s | %-12s | %s%n";
            sb.append(String.format(f, "Thời gian", "Mức", "", "Action", "Request", "KQ", "Mã lỗi", "Nội dung"));
            sb.append("-".repeat(120)).append('\n');
            for (Dong d : ds) {
                sb.append(String.format(f, d.thoiGian().format(FMT), d.mucDo(), n(d.chieu()), n(d.action()),
                        n(d.requestId()), n(d.trangThai()), n(d.maLoi()), n(d.noiDung())));
            }
        } else {
            for (Dong d : ds) sb.append(d.toLogLine()).append('\n');
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    /** Che mật khẩu trước khi ghi log. */
    static String anDi(String json) {
        String s = json.replaceAll("\"(matKhau|matKhauMoi|ma2Lop|ma|password|anhBase64|base64)\"\\s*:\\s*\"[^\"]*\"", "\"$1\":\"***\"");
        return s.length() > 500 ? s.substring(0, 500) + "..." : s;
    }

    private static String n(Object s) { return s == null ? "" : s.toString(); }
}