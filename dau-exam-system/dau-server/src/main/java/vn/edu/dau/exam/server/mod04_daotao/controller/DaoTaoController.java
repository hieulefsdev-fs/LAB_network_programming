package vn.edu.dau.exam.server.mod04_daotao.controller;

import vn.edu.dau.exam.common.action.DtActions;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyViPham;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod04_daotao.service.KetQuaService;
import vn.edu.dau.exam.server.mod04_daotao.service.XetDieuKienService;

/** Đăng ký action DT_* (MOD-04-01 .. 04-05). Chỉ vai trò DAO_TAO. */
public final class DaoTaoController {
    private static final String DT = "DAO_TAO";

    private DaoTaoController() {}

    public static void dangKy(RequestDispatcher d) {
        XetDieuKienService sv = new XetDieuKienService();
        KetQuaService kq = new KetQuaService();

        d.register(DtActions.DANH_SACH_DS, (s, req) -> Message.ok(req, null, sv.dsDanhSach()), DT);
        d.register(DtActions.SINH_VIEN, (s, req) -> Message.ok(req, null, sv.sinhVien(Tham.so(req, "danhSachId"))), DT);
        d.register(DtActions.XET, (s, req) -> Message.ok(req, "Đã xét điều kiện dự thi",
                sv.xet(Tham.so(req, "danhSachId"))), DT);
        d.register(DtActions.NGOAI_LE, (s, req) -> {
            sv.ngoaiLe(Tham.so(req, "xetId"), Tham.chuoi(req, "ketQua"), Tham.chuoi(req, "ghiChu"));
            return Message.ok(req, "Đã điều chỉnh ngoại lệ", null);
        }, DT);
        d.register(DtActions.XAC_NHAN, (s, req) -> {
            sv.xacNhan(s.getMaTaiKhoan(), Tham.so(req, "danhSachId"));
            return Message.ok(req, "Đã xác nhận và gửi danh sách chính thức cho Phòng Khảo thí", null);
        }, DT);

        d.register(DtActions.BIEN_BAN_DS, (s, req) -> Message.ok(req, null, kq.dsBienBan()), DT);
        d.register(DtActions.XU_LY_VI_PHAM, (s, req) -> Message.ok(req,
                kq.xuLy(s.getMaTaiKhoan(), Tham.dto(req, XuLyViPham.class)), null), DT);
        d.register(DtActions.KET_QUA_DS, (s, req) -> Message.ok(req, null, kq.dsKetQua()), DT);
        d.register(DtActions.CAP_NHAT_KET_QUA, (s, req) -> Message.ok(req, "Đã cập nhật kết quả học tập", kq.capNhat()), DT);
    }
}