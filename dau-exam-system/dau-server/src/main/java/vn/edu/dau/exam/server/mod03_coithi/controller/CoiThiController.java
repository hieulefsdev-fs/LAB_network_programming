package vn.edu.dau.exam.server.mod03_coithi.controller;

import vn.edu.dau.exam.common.action.KhoaActions;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.DoiCanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.DuyetPhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.GuiYeuCau;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThemCanBo;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod03_coithi.service.PhanCongService;

/** Đăng ký action MOD-03: phần Phòng Khảo thí (KT_*), Khoa (KHOA_*) và lịch coi thi của cán bộ coi thi. */
public final class CoiThiController {
    private static final String KT = "KHAO_THI";
    private static final String KHOA = "KHOA";

    private CoiThiController() {}

    public static void dangKy(RequestDispatcher d) {
        PhanCongService sv = new PhanCongService();

        // Phòng Khảo thí: MOD-03-01 gửi yêu cầu, MOD-03-04 xác nhận
        d.register(KtActions.KHOA_DS, (s, req) -> Message.ok(req, null, sv.dsKhoa()), KT);
        d.register(KtActions.YEU_CAU_COI_THI_DS, (s, req) -> Message.ok(req, null, sv.dsYeuCauKt(Tham.so(req, "lichThiId"))), KT);
        d.register(KtActions.YEU_CAU_COI_THI_GUI, (s, req) -> {
            sv.guiYeuCau(s.getMaTaiKhoan(), Tham.dto(req, GuiYeuCau.class));
            return Message.ok(req, "Đã gửi yêu cầu cán bộ coi thi cho Khoa", null);
        }, KT);
        d.register(KtActions.PHAN_CONG_DS, (s, req) -> Message.ok(req, null, sv.dsPhanCongKt(Tham.so(req, "yeuCauId"))), KT);
        d.register(KtActions.PHAN_CONG_DUYET, (s, req) -> Message.ok(req, sv.duyet(Tham.dto(req, DuyetPhanCong.class)), null), KT);

        // Khoa / Trưởng bộ môn: MOD-03-02, 03-03, 03-04
        d.register(KhoaActions.YEU_CAU_DS, (s, req) -> Message.ok(req, null, sv.dsYeuCauKhoa(s.getMaTaiKhoan())), KHOA);
        d.register(KhoaActions.CAN_BO_DS, (s, req) -> Message.ok(req, null, sv.dsCanBo(s.getMaTaiKhoan())), KHOA);
        d.register(KhoaActions.PHAN_CONG_DS, (s, req) -> Message.ok(req, null,
                sv.dsPhanCongKhoa(s.getMaTaiKhoan(), Tham.so(req, "yeuCauId"))), KHOA);
        d.register(KhoaActions.TU_DONG, (s, req) -> Message.ok(req, "Đã phân công tự động",
                sv.tuDong(s.getMaTaiKhoan(), Tham.so(req, "yeuCauId"))), KHOA);
        d.register(KhoaActions.DOI_CAN_BO, (s, req) -> {
            sv.doiCanBo(s.getMaTaiKhoan(), Tham.dto(req, DoiCanBo.class));
            return Message.ok(req, "Đã đổi cán bộ coi thi", null);
        }, KHOA);
        d.register(KhoaActions.THEM_CAN_BO, (s, req) -> {
            sv.themCanBo(s.getMaTaiKhoan(), Tham.dto(req, ThemCanBo.class));
            return Message.ok(req, "Đã bổ sung cán bộ coi thi", null);
        }, KHOA);
        d.register(KhoaActions.GUI, (s, req) -> Message.ok(req, sv.gui(s.getMaTaiKhoan(), Tham.so(req, "yeuCauId")), null), KHOA);

        // Cán bộ coi thi: lịch coi thi đã xác nhận
        d.register(ThiActions.LICH_COI_THI, (s, req) -> Message.ok(req, null, sv.lichCoi(s.getMaTaiKhoan())), "COI_THI");
    }
}