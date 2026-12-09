package vn.edu.dau.exam.server.mod07_quantri.controller;

import vn.edu.dau.exam.common.action.AdActions;
import vn.edu.dau.exam.common.dto.AdDto;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod07_quantri.service.QuanTriService;
import vn.edu.dau.exam.server.mod07_quantri.service.SaoLuuService;

import java.util.Map;

/** Đăng ký action AD_* (MOD-07-02 .. 07-06). Chỉ ADMIN. */
public final class QuanTriController {
    private static final String AD = "ADMIN";

    private QuanTriController() {}

    public static void dangKy(RequestDispatcher d, SaoLuuService sl) {
        QuanTriService qt = new QuanTriService();

        d.register(AdActions.TAI_KHOAN_DS, (s, req) -> Message.ok(req, null,
                qt.dsTaiKhoan(Tham.chuoi(req, "tuKhoa"), Tham.chuoi(req, "vaiTro"))), AD);
        d.register(AdActions.THEM_TAI_KHOAN, (s, req) -> {
            AdDto.ImportTk r = Tham.dto(req, AdDto.ImportTk.class);
            String mk = qt.themTaiKhoan(s.getMaTaiKhoan(), s.getIp(), r);
            return Message.ok(req, "Đã thêm tài khoản " + r.tenDangNhap().trim(), mk == null ? Map.of() : Map.of("matKhau", mk));
        }, AD);
        d.register(AdActions.KHOA_TAI_KHOAN, (s, req) -> Message.ok(req, qt.khoa(s.getMaTaiKhoan(), s.getIp(),
                Tham.so(req, "maTaiKhoan"), Boolean.parseBoolean(Tham.chuoi(req, "khoa"))), null), AD);
        d.register(AdActions.DAT_LAI_MAT_KHAU, (s, req) -> Message.ok(req, "Đã đặt lại mật khẩu", Map.of("matKhau",
                qt.datLaiMatKhau(s.getMaTaiKhoan(), s.getIp(), Tham.dto(req, AdDto.DatLaiMatKhau.class)))), AD);
        d.register(AdActions.HOC_KY_DS, (s, req) -> Message.ok(req, null, qt.dsHocKy()), AD);
        d.register(AdActions.IMPORT, (s, req) -> Message.ok(req, "Đã import tài khoản",
                qt.importTaiKhoan(s.getMaTaiKhoan(), s.getIp(), Tham.dto(req, AdDto.ImportYeuCau.class))), AD);
        d.register(AdActions.DOT_IMPORT_DS, (s, req) -> Message.ok(req, null, qt.dsDotImport()), AD);

        d.register(AdActions.NHAT_KY_DS, (s, req) -> Message.ok(req, null, qt.dsNhatKy(Tham.chuoi(req, "tuKhoa"))), AD);
        d.register(AdActions.CANH_BAO_DS, (s, req) -> Message.ok(req, null, qt.dsCanhBao()), AD);
        d.register(AdActions.CANH_BAO_XU_LY, (s, req) -> Message.ok(req, qt.xuLyCanhBao(s.getMaTaiKhoan(), s.getIp(),
                Tham.dto(req, AdDto.XuLyCanhBao.class)), null), AD);
        d.register(AdActions.PHIEN_DS, (s, req) -> Message.ok(req, null, qt.dsPhien()), AD);
        d.register(AdActions.PHIEN_KHOA, (s, req) -> Message.ok(req, qt.khoaPhien(s.getMaTaiKhoan(), s.getIp(),
                Tham.so(req, "phienId")), null), AD);

        d.register(AdActions.SAO_LUU_DS, (s, req) -> Message.ok(req, null, sl.ds()), AD);
        d.register(AdActions.SAO_LUU_TAO, (s, req) -> Message.ok(req, "Đã sao lưu", sl.tao(s.getMaTaiKhoan())), AD);
        d.register(AdActions.SAO_LUU_KIEM_TRA, (s, req) -> Message.ok(req, sl.kiemTra(s.getMaTaiKhoan(), Tham.so(req, "id")), null), AD);
        d.register(AdActions.PHUC_HOI, (s, req) -> Message.ok(req, sl.phucHoi(s.getMaTaiKhoan(),
                Tham.dto(req, AdDto.YeuCauPhucHoi.class)), null), AD);
        d.register(AdActions.PHUC_HOI_DS, (s, req) -> Message.ok(req, null, sl.dsPhucHoi()), AD);

        d.register(AdActions.BAT_2_LOP, (s, req) -> Message.ok(req, null, qt.bat2Lop(s.getMaTaiKhoan())), AD);
        d.register(AdActions.XAC_NHAN_2_LOP, (s, req) -> {
            qt.xacNhan2Lop(s.getMaTaiKhoan(), s.getIp(), Tham.chuoi(req, "ma"));
            return Message.ok(req, "Đã bật xác thực 2 lớp. Lần đăng nhập sau cần nhập mã trên điện thoại", null);
        }, AD);
        d.register(AdActions.TAT_2_LOP, (s, req) -> {
            qt.tat2Lop(s.getMaTaiKhoan(), s.getIp(), Tham.so(req, "maTaiKhoan"));
            return Message.ok(req, "Đã tắt xác thực 2 lớp", null);
        }, AD);
    }
}