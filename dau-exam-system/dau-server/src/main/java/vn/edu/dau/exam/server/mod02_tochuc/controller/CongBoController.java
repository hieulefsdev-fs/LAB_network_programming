package vn.edu.dau.exam.server.mod02_tochuc.controller;

import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyPhucKhao;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod02_tochuc.service.CongBoService;
import vn.edu.dau.exam.server.mod02_tochuc.service.XepPhongService;

/** Đăng ký action KT_* của MOD-02-06 (xếp phòng), MOD-02-07 (công bố), MOD-02-08 (gửi điểm) và phúc khảo. Chỉ KHAO_THI. */
public final class CongBoController {
    private static final String KT = "KHAO_THI";

    private CongBoController() {}

    public static void dangKy(RequestDispatcher d) {
        XepPhongService xp = new XepPhongService();
        CongBoService cb = new CongBoService();

        d.register(KtActions.XEP_PHONG, (s, req) -> Message.ok(req, "Đã xếp thí sinh vào phòng",
                xp.xep(Tham.so(req, "lichThiId"), Tham.so(req, "hocPhanId"))), KT);
        d.register(KtActions.XEP_PHONG_HUY, (s, req) -> {
            xp.huy(Tham.so(req, "lichThiId"), Tham.so(req, "hocPhanId"));
            return Message.ok(req, "Đã hủy kết quả xếp phòng", null);
        }, KT);
        d.register(KtActions.THI_SINH_DS, (s, req) -> Message.ok(req, null,
                xp.ds(Tham.so(req, "lichThiId"), Tham.so(req, "hocPhanId"))), KT);

        d.register(KtActions.CONG_BO, (s, req) -> Message.ok(req, "Đã công bố lịch thi cho sinh viên",
                cb.congBo(Tham.so(req, "lichThiId"))), KT);
        d.register(KtActions.CA_KET_QUA_DS, (s, req) -> Message.ok(req, null, cb.dsCa(Tham.so(req, "lichThiId"))), KT);
        d.register(KtActions.BAI_LAM_DS, (s, req) -> Message.ok(req, null, cb.dsBaiLam(Tham.so(req, "caThiId"))), KT);
        d.register(KtActions.GUI_DIEM, (s, req) -> Message.ok(req, "Đã gửi điểm và biên bản về Phòng Đào tạo",
                cb.guiDiem(Tham.so(req, "caThiId"))), KT);

        d.register(KtActions.PHUC_KHAO_DS, (s, req) -> Message.ok(req, null, cb.dsPhucKhao()), KT);
        d.register(KtActions.PHUC_KHAO_XEM_BAI, (s, req) -> Message.ok(req, null, cb.xemBai(Tham.so(req, "baiLamId"))), KT);
        d.register(KtActions.PHUC_KHAO_XU_LY, (s, req) -> Message.ok(req, "Đã trả lời đơn phúc khảo",
                cb.xuLyPhucKhao(Tham.dto(req, XuLyPhucKhao.class))), KT);
    }
}