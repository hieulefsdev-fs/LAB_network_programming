package vn.edu.dau.exam.client.net;

import vn.edu.dau.exam.client.log.ClientLog;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.common.protocol.MessageType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Kết nối TCP tới server. Mỗi thông điệp là 1 dòng JSON.
 * Luồng "tcp-reader" đọc liên tục: RESPONSE được ghép với request theo id, EVENT chuyển cho listener.
 */
public final class TcpClient {
    public static final int TIMEOUT_GIAY = 10;
    private static final TcpClient INSTANCE = new TcpClient();

    private final Map<String, CompletableFuture<Message>> choPhanHoi = new ConcurrentHashMap<>();
    private final List<Consumer<Message>> suKien = new CopyOnWriteArrayList<>();
    private final AtomicLong dem = new AtomicLong();
    private final Object khoaGhi = new Object();
    private volatile Socket socket;
    private volatile BufferedWriter out;
    private volatile Runnable khiMatKetNoi;
    private String host;
    private int port;

    private TcpClient() {}

    public static TcpClient get() { return INSTANCE; }

    public synchronized void ketNoi(String host, int port) throws IOException {
        dong();
        Socket s = new Socket();
        s.connect(new InetSocketAddress(host, port), 5000);
        s.setTcpNoDelay(true);
        s.setKeepAlive(true);
        this.host = host;
        this.port = port;
        out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
        socket = s;
        Thread t = new Thread(() -> docLienTuc(s, in), "tcp-reader");
        t.setDaemon(true);
        t.start();
        ClientLog.get().info("Đã kết nối tới " + diaChi());
    }

    public boolean daKetNoi(String host, int port) {
        return daKetNoi() && host.equals(this.host) && port == this.port;
    }

    public boolean daKetNoi() {
        Socket s = socket;
        return s != null && !s.isClosed();
    }

    public String diaChi() { return host + ":" + port; }

    /** Đầu socket phía client (IP:cổng do hệ điều hành cấp), để đối chiếu với tab Server. */
    public String socketCucBo() {
        Socket s = socket;
        return s == null ? "-" : s.getLocalAddress().getHostAddress() + ":" + s.getLocalPort();
    }

    /** Gửi request và chờ response (tối đa 10 giây). Không gọi trên luồng giao diện. */
    public Message gui(String action, Object data) throws IOException {
        if (!daKetNoi()) throw new IOException("Chưa kết nối tới server");
        String id = "c-" + dem.incrementAndGet();
        Message req = Message.request(id, action, data);
        String line = Json.toLine(req);
        CompletableFuture<Message> f = new CompletableFuture<>();
        choPhanHoi.put(id, f);
        long t0 = System.nanoTime();
        try {
            synchronized (khoaGhi) {
                out.write(line);
                out.write('\n');
                out.flush();
            }
            ClientLog.get().gui(req, line);
            Message res = f.get(TIMEOUT_GIAY, TimeUnit.SECONDS);
            ClientLog.get().nhan(res, (System.nanoTime() - t0) / 1_000_000);
            return res;
        } catch (TimeoutException e) {
            ClientLog.get().loi(action, id, "E_TIMEOUT", "Server không phản hồi sau " + TIMEOUT_GIAY + " giây");
            throw new IOException("Server không phản hồi sau " + TIMEOUT_GIAY + " giây");
        } catch (ExecutionException e) {
            throw new IOException("Mất kết nối tới server");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Đã hủy yêu cầu");
        } finally {
            choPhanHoi.remove(id);
        }
    }

    private void docLienTuc(Socket s, BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) xuLy(line);
        } catch (IOException ignored) {
            // socket bị đóng
        }
        choPhanHoi.values().forEach(f -> f.completeExceptionally(new IOException("Mất kết nối")));
        if (s != socket) {                           // do mình chủ động đóng (đăng xuất / kết nối lại)
            ClientLog.get().info("Đã ngắt kết nối " + s.getRemoteSocketAddress());
            return;
        }
        socket = null;
        ClientLog.get().loi(null, null, "E_CONN", "Mất kết nối tới server " + diaChi());
        Runnable r = khiMatKetNoi;
        if (r != null) r.run();
    }

    private void xuLy(String line) {
        Message m;
        try {
            m = Json.fromLine(line);
        } catch (Exception e) {
            ClientLog.get().loi(null, null, "E_JSON", "Server gửi dữ liệu không phải JSON: "
                    + (line.length() > 200 ? line.substring(0, 200) : line));
            return;
        }
        if (m.getType() == MessageType.EVENT) {
            ClientLog.get().suKien(m);
            suKien.forEach(l -> l.accept(m));
            return;
        }
        CompletableFuture<Message> f = m.getId() == null ? null : choPhanHoi.get(m.getId());
        if (f != null) f.complete(m);
        else ClientLog.get().loi(m.getAction(), m.getId(), m.getErrorCode(), "Phản hồi không khớp request: " + m.getMessage());
    }

    public void dong() {
        Socket s = socket;
        socket = null;
        if (s == null) return;
        try { s.close(); } catch (IOException ignored) { }
    }

    public void setKhiMatKetNoi(Runnable r) { khiMatKetNoi = r; }

    public void langSuKien(Consumer<Message> l) { suKien.add(l); }

    public void boLangSuKien(Consumer<Message> l) { suKien.remove(l); }
}