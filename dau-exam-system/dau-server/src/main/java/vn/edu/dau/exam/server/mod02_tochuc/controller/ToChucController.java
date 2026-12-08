package vn.edu.dau.exam.server.mod02_tochuc.controller;

import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.ToChucDto.CaThiLuu;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.mod02_tochuc.dao.ToChucDao;
import vn.edu.dau.exam.server.mod02_tochuc.service.ToChucService;

import java.sql.Connection;

/** Đăng ký action KT_* của MOD-02-04 (ca thi, phòng thi) và MOD-02-05 (danh sách thi). Chỉ KHAO_THI. */
public final class ToChucController {
    private static final String KT = "KHAO_THI";

    private ToChucController() {}

    public static void dangKy(RequestDispatcher d) {
        ToChucDao dao = new ToChucDao();
        ToChucService sv = new ToChucService();

        d.register(KtActions.PHONG_DS, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, dao.dsPhong(c));
            }
        }, KT);
        d.register(KtActions.CA_THI_DS, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, dao.dsCaThi(c, Tham.so(req, "lichThiId")));
            }
        }, KT);
        d.register(KtActions.CA_THI_LUU, (s, req) ->
                Message.ok(req, "Đã lưu ca thi", sv.luuCaThi(Tham.dto(req, CaThiLuu.class))), KT);
        d.register(KtActions.CA_THI_XOA, (s, req) ->
                Message.ok(req, "Đã xóa ca thi", sv.xoaCaThi(Tham.so(req, "caThiId"))), KT);

        d.register(KtActions.DANH_SACH_DS, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, dao.dsDanhSach(c, Tham.so(req, "lichThiId")));
            }
        }, KT);
        d.register(KtActions.DANH_SACH_SV, (s, req) -> {
            try (Connection c = Database.ketNoi()) {
                return Message.ok(req, null, dao.sinhVien(c, Tham.so(req, "lichThiId"), Tham.so(req, "hocPhanId")));
            }
        }, KT);
        d.register(KtActions.DANH_SACH_GUI, (s, req) -> Message.ok(req, "Đã gửi danh sách thi sang Phòng Đào tạo",
                sv.guiDanhSach(Tham.so(req, "lichThiId"), Tham.so(req, "hocPhanId"))), KT);
    }
}