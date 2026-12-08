package vn.edu.dau.exam.server.mod06_ontap.controller;

import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.ThiDto.NopOn;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod06_ontap.service.OnTapService;

/** Đăng ký action MOD-06 Ôn tập. Chỉ SINH_VIEN. */
public final class OnTapController {
    private static final String SV = "SINH_VIEN";

    private OnTapController() {}

    public static void dangKy(RequestDispatcher d) {
        OnTapService on = new OnTapService();
        d.register(ThiActions.ON_HOC_PHAN, (s, req) -> Message.ok(req, null, on.hocPhan(s.getMaTaiKhoan())), SV);
        d.register(ThiActions.ON_TAO, (s, req) -> Message.ok(req, "Đã tạo đề ôn tập",
                on.tao(s.getMaTaiKhoan(), Tham.so(req, "hocPhanId"))), SV);
        d.register(ThiActions.ON_NOP, (s, req) -> Message.ok(req, "Đã chấm đề ôn tập",
                on.nop(s.getMaTaiKhoan(), Tham.dto(req, NopOn.class))), SV);
        d.register(ThiActions.ON_LICH_SU, (s, req) -> Message.ok(req, null, on.lichSu(s.getMaTaiKhoan())), SV);
        d.register(ThiActions.ON_XEM, (s, req) -> Message.ok(req, null, on.xem(s.getMaTaiKhoan(), Tham.so(req, "luotId"))), SV);
    }
}