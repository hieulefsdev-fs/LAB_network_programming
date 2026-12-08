package vn.edu.dau.exam.server.mod01_nganhang.controller;

import vn.edu.dau.exam.common.action.NhActions;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.ChiTieu;
import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.NhDto.ImportYeuCau;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod01_nganhang.service.CauHoiService;
import vn.edu.dau.exam.server.mod01_nganhang.service.NganHangService;

/** Đăng ký action NH_* (MOD-01). Chỉ vai trò GIANG_VIEN, riêng NH_ANH cho mọi vai trò đã đăng nhập. */
public final class NganHangController {
    private static final String GV = "GIANG_VIEN";

    private NganHangController() {}

    public static void dangKy(RequestDispatcher d) {
        NganHangService nh = new NganHangService();
        CauHoiService cau = new CauHoiService(nh);

        d.register(NhActions.DS_HOC_PHAN, (s, req) -> Message.ok(req, null, nh.dsHocPhan(s.getMaTaiKhoan())), GV);
        d.register(NhActions.CHI_TIEU, (s, req) ->
                Message.ok(req, null, nh.chiTieu(s.getMaTaiKhoan(), Tham.so(req, "hocPhanId"))), GV);

        d.register(NhActions.CHUONG_DS, (s, req) ->
                Message.ok(req, null, nh.dsChuong(s.getMaTaiKhoan(), Tham.so(req, "hocPhanId"))), GV);
        d.register(NhActions.CHUONG_LUU, (s, req) ->
                Message.ok(req, "Đã lưu chương", nh.luuChuong(s.getMaTaiKhoan(), Tham.dto(req, Chuong.class))), GV);
        d.register(NhActions.CHUONG_XOA, (s, req) ->
                Message.ok(req, "Đã xóa chương", nh.xoaChuong(s.getMaTaiKhoan(), Tham.so(req, "chuongId"))), GV);

        d.register(NhActions.CAU_HOI_DS, (s, req) -> Message.ok(req, null,
                cau.ds(s.getMaTaiKhoan(), Tham.so(req, "nganHangId"), Tham.chuoi(req, "trangThai"))), GV);
        d.register(NhActions.CAU_HOI_THEM, (s, req) -> {
            ChiTieu ct = cau.them(s.getMaTaiKhoan(), Tham.dto(req, CauHoi.class));
            return Message.ok(req, "Đã lưu câu hỏi (Nháp). Còn thiếu " + ct.soCauConThieu() + " câu", ct);
        }, GV);
        d.register(NhActions.CAU_HOI_SUA, (s, req) ->
                Message.ok(req, "Đã sửa câu hỏi", cau.sua(s.getMaTaiKhoan(), Tham.dto(req, CauHoi.class))), GV);
        d.register(NhActions.CAU_HOI_XOA, (s, req) ->
                Message.ok(req, "Đã xóa câu hỏi", cau.xoa(s.getMaTaiKhoan(), Tham.so(req, "cauHoiId"), false)), GV);
        d.register(NhActions.CAU_HOI_AN, (s, req) ->
                Message.ok(req, "Đã ẩn câu hỏi", cau.xoa(s.getMaTaiKhoan(), Tham.so(req, "cauHoiId"), true)), GV);
        d.register(NhActions.CAU_HOI_IMPORT, (s, req) -> {
            ImportKetQua kq = cau.importCau(s.getMaTaiKhoan(), Tham.dto(req, ImportYeuCau.class));
            return Message.ok(req, "Nhập " + kq.soThanhCong() + " câu, " + kq.loi().size() + " dòng lỗi", kq);
        }, GV);
        d.register(NhActions.ANH, (s, req) -> Message.ok(req, null, cau.layAnh(Tham.chuoi(req, "ten"))));

        d.register(NhActions.GUI, (s, req) ->
                Message.ok(req, "Đã gửi Phòng Khảo thí", nh.gui(s.getMaTaiKhoan(), Tham.so(req, "nganHangId"))), GV);
    }
}