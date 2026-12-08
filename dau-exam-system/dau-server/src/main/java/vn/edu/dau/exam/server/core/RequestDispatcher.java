package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.common.protocol.MessageType;
import vn.edu.dau.exam.server.log.LogService;

import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Nhận REQUEST, kiểm tra đăng nhập + vai trò, gọi đúng ActionHandler, ghi log, trả RESPONSE. */
public final class RequestDispatcher {
    /** Vai trò đặc biệt: không cần đăng nhập. */
    public static final String PUBLIC = "PUBLIC";

    private record Route(ActionHandler handler, Set<String> vaiTro) {}

    private static final RequestDispatcher INSTANCE = new RequestDispatcher();
    private final Map<String, Route> routes = new ConcurrentHashMap<>();

    private RequestDispatcher() {}

    public static RequestDispatcher get() { return INSTANCE; }

    /**
     * Đăng ký action. vaiTro = PUBLIC: không cần đăng nhập; để trống: mọi vai trò đã đăng nhập;
     * còn lại: chỉ các vai trò được liệt kê.
     */
    public void register(String action, ActionHandler handler, String... vaiTro) {
        if (routes.putIfAbsent(action, new Route(handler, Set.of(vaiTro))) != null) {
            throw new IllegalStateException("Action bị đăng ký trùng: " + action);
        }
    }

    public Set<String> actions() { return routes.keySet(); }

    public Message dispatch(ClientSession s, Message req) {
        long t0 = System.nanoTime();
        String action = req.getAction();
        Message res;
        String chiTiet = req.getData() == null ? null : Json.toLine(req.getData());
        try {
            if (req.getType() != MessageType.REQUEST || req.getId() == null || action == null) {
                throw new AppException(ErrorCode.E_JSON, "Thiếu trường id / type=REQUEST / action");
            }
            Route r = routes.get(action);
            if (r == null) throw new AppException(ErrorCode.E_UNKNOWN_ACTION, "Action không tồn tại: " + action);
            if (!r.vaiTro().contains(PUBLIC)) {
                if (!s.daDangNhap()) throw new AppException(ErrorCode.E_AUTH, "Chưa đăng nhập");
                if (!r.vaiTro().isEmpty() && !r.vaiTro().contains(s.getVaiTro())) {
                    throw new AppException(ErrorCode.E_FORBIDDEN, "Vai trò " + s.getVaiTro() + " không được dùng " + action);
                }
            }
            res = r.handler().handle(s, req);
            ghiLog("INFO", s, req, res, null, t0, chiTiet);
            nhatKyThaoTac(s, action, chiTiet);
        } catch (AppException e) {
            res = Message.error(req.getId(), action, e.getCode(), e.getMessage());
            ghiLog(e.getCode().mucLog, s, req, res, e.getCode(), t0, chiTiet);
        } catch (SQLException e) {
            res = Message.error(req.getId(), action, ErrorCode.E_DB, "Lỗi cơ sở dữ liệu");
            ghiLog("ERROR", s, req, res, ErrorCode.E_DB, t0, e.getMessage() + "\n" + LogService.stack(e));
        } catch (Exception e) {
            res = Message.error(req.getId(), action, ErrorCode.E_SERVER, "Lỗi máy chủ");
            ghiLog("ERROR", s, req, res, ErrorCode.E_SERVER, t0, LogService.stack(e));
        }
        return res;
    }

    /** Thao tác chỉ đọc hoặc quá thường xuyên: không ghi bảng nhat_ky. */
    private static final Set<String> KHONG_GHI = Set.of("SYS_PING", "AUTH_DANG_NHAP", "AUTH_DANG_XUAT", "TB_DA_DOC",
            "NH_CHI_TIEU", "NH_ANH", "KT_KHO_CAU", "KT_DANH_SACH_SV", "DT_SINH_VIEN", "SV_LICH_THI", "SV_LUU_DAP_AN", "SV_ANH",
            "SV_KET_QUA", "SV_ON_HOC_PHAN", "SV_ON_XEM", "GS_THI_SINH", "GS_LICH_COI_THI", "KT_PHUC_KHAO_XEM_BAI");

    /** MOD-07-04: ghi nhật ký mọi thao tác thay đổi dữ liệu của người dùng đã đăng nhập (chỉ ghi thêm). */
    private static void nhatKyThaoTac(ClientSession s, String action, String chiTiet) {
        if (!s.daDangNhap() || action.contains("_DS") || KHONG_GHI.contains(action)) return;
        String ct = LogService.che(chiTiet);
        if (ct != null && ct.length() > 1000) ct = ct.substring(0, 1000) + "...";
        try (java.sql.Connection c = vn.edu.dau.exam.server.db.Database.ketNoi()) {
            vn.edu.dau.exam.server.db.Sql.capNhat(c, "INSERT INTO nhat_ky (ma_tai_khoan, hanh_dong, dia_chi_ip, chi_tiet) VALUES (?, ?, ?, ?)",
                    s.getMaTaiKhoan(), action, s.getIp(), ct);
        } catch (Exception e) {
            LogService.get().warn("Không ghi được nhật ký thao tác " + action + ": " + e.getMessage());
        }
    }

    private void ghiLog(String muc, ClientSession s, Message req, Message res, ErrorCode code, long t0, String chiTiet) {
        long ms = (System.nanoTime() - t0) / 1_000_000;
        LogService.get().log(muc, s.getIp(), s.getTenDangNhap(), req.getAction(), req.getId(), res.getStatus(),
                code == null ? null : code.name(), ms, res.getMessage(), chiTiet);
    }
}