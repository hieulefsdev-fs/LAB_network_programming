package vn.edu.dau.exam.server.mod07_quantri.controller;

import vn.edu.dau.exam.common.action.AuthActions;
import vn.edu.dau.exam.common.dto.auth.DangNhapRequest;
import vn.edu.dau.exam.common.dto.auth.DangNhapResponse;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.core.ConnectionManager;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.mod07_quantri.service.AuthService;

/** Đăng ký action AUTH_* với server. */
public final class AuthController {
    private AuthController() {}

    public static void dangKy(RequestDispatcher d) {
        AuthService service = new AuthService();

        d.register(AuthActions.DANG_NHAP, (s, req) -> {
            DangNhapRequest r = req.dataAs(DangNhapRequest.class);
            if (r == null) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu dữ liệu đăng nhập");
            AuthService.KetQua k = service.dangNhap(r.tenDangNhap(), r.matKhau(), r.ma2Lop(), s.getIp());
            DangNhapResponse kq = k.phanHoi();
            if (s.daDangNhap()) AuthService.ketThucPhien(s.getMaPhien());
            s.dangNhap(kq.maTaiKhoan(), kq.tenDangNhap(), kq.vaiTro(), k.maPhien());
            ConnectionManager.get().thayDoi();
            return Message.ok(req, "Xin chào " + (kq.hoTen() == null ? kq.tenDangNhap() : kq.hoTen()), kq);
        }, RequestDispatcher.PUBLIC);

        d.register(AuthActions.DANG_XUAT, (s, req) -> {
            service.dangXuat(s.getMaTaiKhoan(), s.getMaPhien(), s.getIp());
            s.dangXuat();
            ConnectionManager.get().thayDoi();
            return Message.ok(req, "Đã đăng xuất", null);
        });
    }
}