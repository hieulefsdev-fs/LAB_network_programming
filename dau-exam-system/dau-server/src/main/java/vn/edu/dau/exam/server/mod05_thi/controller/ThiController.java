package vn.edu.dau.exam.server.mod05_thi.controller;

import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.DungBai;
import vn.edu.dau.exam.common.dto.ThiDto.GuiPhucKhao;
import vn.edu.dau.exam.common.dto.ThiDto.LuuDapAn;
import vn.edu.dau.exam.common.dto.ThiDto.VaoThi;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod05_thi.service.GiamSatService;
import vn.edu.dau.exam.server.mod05_thi.service.ThiService;

/** Đăng ký action MOD-05: SV_* (sinh viên) và GS_* (cán bộ coi thi, Phòng Khảo thí). */
public final class ThiController {
    private static final String SV = "SINH_VIEN";

    private ThiController() {}

    public static void dangKy(RequestDispatcher d, ThiService thi) {
        GiamSatService gs = new GiamSatService();

        d.register(ThiActions.LICH_THI, (s, req) -> Message.ok(req, null, thi.lichThi(s.getMaTaiKhoan())), SV);
        d.register(ThiActions.VAO_THI, (s, req) -> Message.ok(req, "Bắt đầu làm bài",
                thi.vaoThi(s.getMaTaiKhoan(), Tham.dto(req, VaoThi.class))), SV);
        d.register(ThiActions.LUU_DAP_AN, (s, req) -> Message.ok(req, "Đã lưu",
                thi.luu(s.getMaTaiKhoan(), Tham.dto(req, LuuDapAn.class))), SV);
        d.register(ThiActions.NOP_BAI, (s, req) -> Message.ok(req, "Đã nộp bài",
                thi.nop(s.getMaTaiKhoan(), Tham.so(req, "baiLamId"))), SV);
        d.register(ThiActions.ANH, (s, req) -> Message.ok(req, null, thi.anh(s.getMaTaiKhoan(), Tham.chuoi(req, "ten"))), SV);
        d.register(ThiActions.KET_QUA, (s, req) -> Message.ok(req, null, thi.ketQua(s.getMaTaiKhoan())), SV);
        d.register(ThiActions.PHUC_KHAO, (s, req) -> {
            thi.phucKhao(s.getMaTaiKhoan(), Tham.dto(req, GuiPhucKhao.class));
            return Message.ok(req, "Đã gửi đơn phúc khảo", null);
        }, SV);

        d.register(ThiActions.PHONG_DS, (s, req) -> Message.ok(req, null, gs.dsPhong(s)), "COI_THI", "KHAO_THI");
        d.register(ThiActions.PHAT_MA, (s, req) -> Message.ok(req, "Đã phát mã vào thi",
                gs.phatMa(s, Tham.so(req, "phongCaId"))), "COI_THI", "KHAO_THI");
        d.register(ThiActions.THI_SINH, (s, req) -> Message.ok(req, null, gs.thiSinh(s, Tham.so(req, "phongCaId"))),
                "COI_THI", "KHAO_THI");
        d.register(ThiActions.DUNG_BAI, (s, req) -> {
            gs.dungBai(s, Tham.dto(req, DungBai.class));
            return Message.ok(req, "Đã dừng bài thi và lập biên bản", null);
        }, "COI_THI");
        d.register(ThiActions.KY_BIEN_BAN, (s, req) -> {
            gs.kyBienBan(s, Tham.so(req, "bienBanId"));
            return Message.ok(req, "Đã ghi thời điểm sinh viên ký biên bản", null);
        }, "COI_THI");
    }
}