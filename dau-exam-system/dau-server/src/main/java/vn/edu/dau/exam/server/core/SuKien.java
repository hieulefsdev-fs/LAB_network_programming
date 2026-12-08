package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.Message;

import java.util.Collection;
import java.util.Set;

/** Đẩy EVENT tới client đang kết nối theo tài khoản hoặc vai trò (thay cho WebSocket trong báo cáo). */
public final class SuKien {
    private SuKien() {}

    public static int toiTaiKhoan(Collection<Integer> maTk, String event, Object data) {
        Set<Integer> ds = Set.copyOf(maTk);
        return ConnectionManager.get().guiToi(s -> s.getMaTaiKhoan() != null && ds.contains(s.getMaTaiKhoan()),
                Message.event(event, data));
    }

    public static int toiVaiTro(Set<String> vaiTro, String event, Object data) {
        return ConnectionManager.get().guiToi(s -> s.getVaiTro() != null && vaiTro.contains(s.getVaiTro()),
                Message.event(event, data));
    }

    public static boolean dangOnline(int maTk) {
        return ConnectionManager.get().all().stream().anyMatch(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk);
    }
}