package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.common.AppInfo;
import vn.edu.dau.exam.server.core.TcpServer;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Cửa sổ chương trình Server: 3 tab Server / Log / Quản lý lỗi. */
public class ServerWindow extends JFrame {
    private final ServerTab serverTab;

    public ServerWindow(TcpServer server, int port, String thongTinCsdl, Runnable khiThoat) {
        super("SERVER - " + AppInfo.TEN_HE_THONG);
        Ui.caiGiaoDien();
        serverTab = new ServerTab(server, port, thongTinCsdl);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Server", serverTab);
        tabs.addTab("Log", new LogTab());
        tabs.addTab("Quản lý lỗi", new ErrorTab());
        setContentPane(tabs);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                int c = JOptionPane.showConfirmDialog(ServerWindow.this, "Dừng server và thoát?", "Xác nhận",
                        JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) {
                    khiThoat.run();
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    /** Mở cổng ngay khi hiện cửa sổ. */
    public void khoiDongServer() { serverTab.khoiDong(); }
}