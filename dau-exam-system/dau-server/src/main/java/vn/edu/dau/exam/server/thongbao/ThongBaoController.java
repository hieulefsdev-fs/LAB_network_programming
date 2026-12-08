package vn.edu.dau.exam.server.thongbao;

import vn.edu.dau.exam.common.action.TbActions;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.db.Database;

import java.sql.Connection;
import java.util.Map;

/** TB_DS: thông báo của tôi; TB_DA_DOC: đánh dấu tất cả đã đọc. Mọi vai trò đã đăng nhập. */
public final class ThongBaoController {
    private ThongBaoController() {}

    public static void dangKy(RequestDispatcher d) {
        d.register(TbActions.DS, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, ThongBao.ds(c, s.getMaTaiKhoan()));
            }
        });
        d.register(TbActions.DA_DOC, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, Map.of("soDaDoc", ThongBao.daDoc(c, s.getMaTaiKhoan())));
            }
        });
    }
}