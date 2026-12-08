package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.log.LogService;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/** Danh sách client đang kết nối; dùng cho tab Server và để đẩy EVENT. */
public final class ConnectionManager {
    private static final ConnectionManager INSTANCE = new ConnectionManager();

    private final List<ClientSession> sessions = new CopyOnWriteArrayList<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private ConnectionManager() {}

    public static ConnectionManager get() { return INSTANCE; }

    public void add(ClientSession s) { sessions.add(s); thayDoi(); }
    public void remove(ClientSession s) { if (sessions.remove(s)) thayDoi(); }
    public List<ClientSession> all() { return List.copyOf(sessions); }
    public void addListener(Runnable r) { listeners.add(r); }

    public void thayDoi() {
        for (Runnable r : listeners) {
            try { r.run(); } catch (RuntimeException ignored) { }
        }
    }

    /** Đẩy EVENT tới các client thỏa điều kiện. Trả về số client đã gửi được. */
    public int guiToi(Predicate<ClientSession> dieuKien, Message event) {
        int n = 0;
        for (ClientSession s : sessions) {
            if (!dieuKien.test(s)) continue;
            try {
                s.send(event);
                n++;
            } catch (Exception e) {
                LogService.get().log("WARN", s.getIp(), s.getTenDangNhap(), null, null, "ERROR", "E_SERVER", null,
                        "Không gửi được EVENT " + event.getEvent(), e.getMessage());
            }
        }
        return n;
    }

    /**
     * Admin khóa tài khoản / phiên: gửi EVENT BUOC_DANG_XUAT rồi đóng kết nối. Trả về số kết nối bị đóng.
     */
    public int buocDangXuat(Predicate<ClientSession> dieuKien, String lyDo) {
        int n = 0;
        for (ClientSession s : sessions) {
            if (!dieuKien.test(s)) continue;
            try {
                s.send(Message.event(vn.edu.dau.exam.common.action.AuthActions.EVENT_BUOC_DANG_XUAT,
                        java.util.Map.of("lyDo", lyDo)));
            } catch (Exception ignored) {
                // vẫn đóng kết nối
            }
            s.dangXuat();
            s.close();
            n++;
        }
        if (n > 0) thayDoi();
        return n;
    }

    public void dongTatCa() {
        for (ClientSession s : sessions) s.close();
        sessions.clear();
        thayDoi();
    }
}