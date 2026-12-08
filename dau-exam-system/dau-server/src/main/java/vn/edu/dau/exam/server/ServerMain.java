package vn.edu.dau.exam.server;

import vn.edu.dau.exam.common.AppInfo;
import vn.edu.dau.exam.common.action.SysActions;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.config.AppConfig;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.TcpServer;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.gui.ServerWindow;
import vn.edu.dau.exam.server.log.LogService;
import vn.edu.dau.exam.server.core.TacVuDinhKy;
import vn.edu.dau.exam.server.mod01_nganhang.controller.NganHangController;
import vn.edu.dau.exam.server.mod02_tochuc.controller.CongBoController;
import vn.edu.dau.exam.server.mod02_tochuc.controller.KhaoThiController;
import vn.edu.dau.exam.server.mod02_tochuc.controller.ToChucController;
import vn.edu.dau.exam.server.mod03_coithi.controller.CoiThiController;
import vn.edu.dau.exam.server.mod04_daotao.controller.DaoTaoController;
import vn.edu.dau.exam.server.mod05_thi.controller.ThiController;
import vn.edu.dau.exam.server.mod05_thi.service.ThiService;
import vn.edu.dau.exam.server.mod06_ontap.controller.OnTapController;
import vn.edu.dau.exam.server.mod07_quantri.controller.AuthController;
import vn.edu.dau.exam.server.mod07_quantri.controller.QuanTriController;
import vn.edu.dau.exam.server.mod07_quantri.service.AuthService;
import vn.edu.dau.exam.server.mod07_quantri.service.SaoLuuService;
import vn.edu.dau.exam.server.thongbao.ThongBaoController;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.TimeZone;

/**
 * Chạy server.
 *   java -jar dau-server.jar           -> có giao diện 3 tab (chạy trên máy)
 *   java -jar dau-server.jar --nogui   -> không giao diện (chạy trên cloud), log ra console + file
 */
public class ServerMain {
    public static void main(String[] args) throws Exception {
        // Windows báo múi giờ "Asia/Saigon" (tên cũ) mà PostgreSQL 16 không nhận -> dùng tên chuẩn
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        boolean coGiaoDien = !Arrays.asList(args).contains("--nogui") && !GraphicsEnvironment.isHeadless();

        LogService log = LogService.get();
        AppConfig cfg = new AppConfig();
        log.info("Khởi động " + AppInfo.TEN_HE_THONG + (coGiaoDien ? "" : " (không giao diện)"));

        // 1. CSDL
        try {
            Database.khoiTao(cfg);
            int n = Database.migrate();
            log.info("Kết nối CSDL " + cfg.dbUrl() + " - Flyway chạy " + n + " migration, có " + Database.demSoBang() + " bảng");
            int cu = AuthService.donPhienCu();
            if (cu > 0) log.info("Đóng " + cu + " phiên đăng nhập còn treo từ lần chạy trước");
        } catch (Exception e) {
            log.error("Không kết nối được CSDL " + cfg.dbUrl(), e);
            Database.dong();
            if (coGiaoDien) {
                JOptionPane.showMessageDialog(null, "Không kết nối được CSDL:\n" + e.getMessage()
                        + "\n\nKiểm tra Docker / PostgreSQL đã chạy chưa.", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
        }

        // 2. Đăng ký action của các module, chạy tác vụ định kỳ
        ThiService thi = new ThiService();
        SaoLuuService saoLuu = new SaoLuuService();
        dangKyAction(thi, saoLuu);
        TacVuDinhKy tacVu = new TacVuDinhKy();
        tacVu.batDau(thi, saoLuu);

        // 3. Mở cổng TCP
        TcpServer server = new TcpServer();
        Runnable dungHet = () -> {
            tacVu.dung();
            server.stop();
            Database.dong();
        };
        if (coGiaoDien) {
            SwingUtilities.invokeLater(() -> {
                ServerWindow w = new ServerWindow(server, cfg.port(), cfg.dbUrl(), dungHet);
                w.setVisible(true);
                w.khoiDongServer();
            });
        } else {
            server.start(cfg.port());
            Runtime.getRuntime().addShutdownHook(new Thread(dungHet));
        }
    }

    /** Nơi các module đăng ký action của mình. */
    static void dangKyAction(ThiService thi, SaoLuuService saoLuu) {
        RequestDispatcher d = RequestDispatcher.get();
        d.register(SysActions.PING, (s, req) -> Message.ok(req, "pong",
                Map.of("gioServer", LocalDateTime.now().toString(), "phienBan", "1.0.0")), RequestDispatcher.PUBLIC);
        AuthController.dangKy(d);          // MOD-07-01 Đăng nhập
        ThongBaoController.dangKy(d);      // Thông báo giữa các đối tượng
        NganHangController.dangKy(d);      // MOD-01 Ngân hàng câu hỏi
        KhaoThiController.dangKy(d);       // MOD-02-01 .. 02-03 Tiếp nhận ngân hàng, lịch thi, đề thi
        ToChucController.dangKy(d);        // MOD-02-04, 02-05 Ca thi, danh sách thi
        CongBoController.dangKy(d);        // MOD-02-06 .. 02-08 Xếp phòng, công bố, gửi điểm; phúc khảo
        CoiThiController.dangKy(d);        // MOD-03 Phân công coi thi
        DaoTaoController.dangKy(d);        // MOD-04 Phòng Đào tạo
        ThiController.dangKy(d, thi);      // MOD-05 Thi và giám sát thi
        OnTapController.dangKy(d);         // MOD-06 Ôn tập
        QuanTriController.dangKy(d, saoLuu); // MOD-07-02 .. 07-06 Quản trị hệ thống
    }
}