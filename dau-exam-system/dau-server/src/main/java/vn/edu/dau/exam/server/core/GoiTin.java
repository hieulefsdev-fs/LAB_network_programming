package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.server.log.LogService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Nhật ký gói tin đi qua socket: mỗi gói là 1 dòng chuỗi JSON (UTF-8, kết thúc bằng '\n').
 * File (ảnh minh họa, dữ liệu Excel) cũng đi trong gói dưới dạng chuỗi Base64 / danh sách dòng.
 * Dùng cho tab Server để thể hiện: nhận gói từ client -> xử lý -> gửi kết quả về.
 */
public final class GoiTin {
    /** chieu: NHẬN (client -> server) hoặc GỬI (server -> client). */
    public record Dong(LocalDateTime luc, String chieu, String socketClient, String loai, String ten, int soByte,
                       String noiDung) {}

    private static final int TOI_DA = 500;
    private static final Pattern LOAI = Pattern.compile("\"type\"\\s*:\\s*\"(\\w+)\"");
    private static final Pattern TEN = Pattern.compile("\"(?:action|event)\"\\s*:\\s*\"(\\w+)\"");
    private static final GoiTin INSTANCE = new GoiTin();

    private final ArrayDeque<Dong> ganDay = new ArrayDeque<>();
    private final List<Consumer<Dong>> listeners = new CopyOnWriteArrayList<>();
    private final AtomicLong goiNhan = new AtomicLong(), byteNhan = new AtomicLong();
    private final AtomicLong goiGui = new AtomicLong(), byteGui = new AtomicLong();

    private GoiTin() {}

    public static GoiTin get() { return INSTANCE; }

    public void addListener(Consumer<Dong> l) { listeners.add(l); }

    public void nhan(ClientSession s, String dong) { ghi(s, "NHẬN", dong, goiNhan, byteNhan); }

    public void gui(ClientSession s, String dong) { ghi(s, "GỬI", dong, goiGui, byteGui); }

    private void ghi(ClientSession s, String chieu, String dong, AtomicLong dem, AtomicLong tongByte) {
        int n = dong.getBytes(StandardCharsets.UTF_8).length + 1;          // + ký tự xuống dòng
        dem.incrementAndGet();
        tongByte.addAndGet(n);
        String loai = tim(LOAI, dong), ten = tim(TEN, dong);
        String nd = LogService.che(dong);
        if (nd.length() > 400) nd = nd.substring(0, 400) + "... (" + n + " byte)";
        Dong d = new Dong(LocalDateTime.now(), chieu, s.getDiaChi(), loai, ten, n, nd);
        synchronized (ganDay) {
            ganDay.addLast(d);
            if (ganDay.size() > TOI_DA) ganDay.removeFirst();
        }
        for (Consumer<Dong> l : listeners) {
            try { l.accept(d); } catch (RuntimeException ignored) { }
        }
    }

    private static String tim(Pattern p, String s) {
        Matcher m = p.matcher(s.length() > 300 ? s.substring(0, 300) : s);
        return m.find() ? m.group(1) : "";
    }

    public List<Dong> ganDay() {
        synchronized (ganDay) {
            return new ArrayList<>(ganDay);
        }
    }

    public String thongKe() {
        return "Đã nhận " + goiNhan.get() + " gói (" + byteNhan.get() + " byte), đã gửi " + goiGui.get() + " gói ("
                + byteGui.get() + " byte)";
    }
}