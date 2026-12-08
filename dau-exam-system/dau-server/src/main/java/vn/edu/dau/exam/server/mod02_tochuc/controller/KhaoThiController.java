package vn.edu.dau.exam.server.mod02_tochuc.controller;

import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.KtDto.YeuCauBoSung;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.ActionHandler;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.mod02_tochuc.dao.KhaoThiDao;
import vn.edu.dau.exam.server.mod02_tochuc.service.KhaoThiService;

import java.sql.Connection;

/** Đăng ký action KT_* (MOD-02-01, 02, 03). Chỉ vai trò KHAO_THI. */
public final class KhaoThiController {
    private static final String KT = "KHAO_THI";

    private KhaoThiController() {}

    /** Action chỉ đọc: mở kết nối, gọi DAO, trả kết quả. */
    private interface Doc { Object chay(Connection c, KhaoThiDao dao, Message req) throws Exception; }

    private static ActionHandler doc(KhaoThiDao dao, Doc f) {
        return (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, f.chay(c, dao, req));
            }
        };
    }

    public static void dangKy(RequestDispatcher d) {
        KhaoThiDao dao = new KhaoThiDao();
        KhaoThiService sv = new KhaoThiService();

        d.register(KtActions.NGAN_HANG_TK, doc(dao, (c, x, req) -> x.thongKe(c)), KT);
        d.register(KtActions.NGAN_HANG_GV, doc(dao, (c, x, req) -> x.nganHangGv(c, Tham.so(req, "hocPhanId"))), KT);
        d.register(KtActions.CAU_HOI_DS, doc(dao, (c, x, req) -> x.cauDaGui(c, Tham.so(req, "hocPhanId"))), KT);
        d.register(KtActions.KHO_CAU, doc(dao, (c, x, req) -> x.khoCau(c, Tham.so(req, "hocPhanId"))), KT);
        d.register(KtActions.HOC_KY_DS, doc(dao, (c, x, req) -> x.hocKy(c)), KT);
        d.register(KtActions.HOC_PHAN_DS, doc(dao, (c, x, req) -> x.dsHocPhan(c)), KT);
        d.register(KtActions.LICH_THI_DS, doc(dao, (c, x, req) -> x.dsLichThi(c)), KT);
        d.register(KtActions.DE_THI_DS, doc(dao, (c, x, req) -> x.dsDeThi(c, Tham.so(req, "lichThiId"))), KT);

        d.register(KtActions.YEU_CAU_BO_SUNG, (s, req) -> {
            sv.yeuCauBoSung(Tham.dto(req, YeuCauBoSung.class));
            return Message.ok(req, "Đã gửi yêu cầu bổ sung cho giảng viên", null);
        }, KT);
        d.register(KtActions.LICH_THI_LUU, (s, req) ->
                Message.ok(req, "Đã lưu lịch thi", sv.luuLichThi(s.getMaTaiKhoan(), Tham.dto(req, LichThi.class))), KT);
        d.register(KtActions.LICH_THI_XOA, (s, req) ->
                Message.ok(req, "Đã xóa lịch thi", sv.xoaLichThi(Tham.so(req, "lichThiId"))), KT);
        d.register(KtActions.DE_THI_LUU, (s, req) ->
                Message.ok(req, "Đã lưu đề thi", sv.luuDeThi(s.getMaTaiKhoan(), Tham.dto(req, DeThi.class))), KT);
        d.register(KtActions.DE_THI_XOA, (s, req) ->
                Message.ok(req, "Đã xóa đề thi", sv.xoaDeThi(Tham.so(req, "deThiId"))), KT);
    }
}