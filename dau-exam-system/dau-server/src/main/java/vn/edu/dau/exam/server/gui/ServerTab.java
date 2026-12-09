package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.core.ClientSession;
import vn.edu.dau.exam.server.core.ConnectionManager;
import vn.edu.dau.exam.server.core.GoiTin;
import vn.edu.dau.exam.server.core.TcpServer;
import vn.edu.dau.exam.server.log.LogRecord;
import vn.edu.dau.exam.server.log.LogService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tab Server: IP của máy server, socket đang lắng nghe, bật / tắt server, client đang kết nối (mỗi client một socket),
 * gói tin nhận / gửi qua socket và thống kê yêu cầu theo action.
 */
class ServerTab extends JPanel {
    private static final int SO_GOI_HIEN = 300;
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final TcpServer server;
    private final JTextField txtPort;
    private final JButton btnStart = new JButton("Khởi động");
    private final JButton btnStop = new JButton("Dừng");
    private final JLabel lblTrangThai = new JLabel();
    private final JLabel lblSoClient = new JLabel();
    private final JLabel lblIp = new JLabel();
    private final JLabel lblSocket = new JLabel();
    private final JLabel lblGoiTin = new JLabel(" ");
    private final DefaultTableModel mdClient = new DefaultTableModel(
            new String[]{"ID", "Socket client (IP:cổng)", "Socket server (IP:cổng)", "Tài khoản", "Vai trò", "Kết nối lúc",
                    "Số gói nhận"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel mdThongKe = new DefaultTableModel(
            new String[]{"Action", "Số yêu cầu", "Số lỗi"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel mdGoi = new DefaultTableModel(
            new String[]{"Thời điểm", "Chiều", "Socket client", "Loại", "Action / Event", "Byte", "Nội dung gói (chuỗi JSON)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblClient = new JTable(mdClient);

    ServerTab(TcpServer server, int port, String thongTinCsdl) {
        super(new BorderLayout(8, 8));
        this.server = server;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtPort = new JTextField(String.valueOf(port), 6);
        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dong1.add(new JLabel("Cổng TCP:"));
        dong1.add(txtPort);
        dong1.add(btnStart);
        dong1.add(btnStop);
        lblTrangThai.setFont(lblTrangThai.getFont().deriveFont(Font.BOLD));
        dong1.add(lblTrangThai);
        dong1.add(lblSoClient);
        dong1.add(new JLabel("   CSDL: " + thongTinCsdl));
        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        lblIp.setFont(lblIp.getFont().deriveFont(Font.BOLD));
        lblSocket.setFont(lblSocket.getFont().deriveFont(Font.BOLD));
        dong2.add(lblIp);
        dong2.add(lblSocket);
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);
        add(top, BorderLayout.NORTH);

        JPanel pnClient = new JPanel(new BorderLayout(4, 4));
        pnClient.setBorder(BorderFactory.createTitledBorder("Client đang kết nối (mỗi client một socket, một luồng phục vụ)"));
        tblClient.setAutoCreateRowSorter(true);
        Ui.doRongCot(tblClient, 35, 150, 150, 90, 90, 110, 80);
        pnClient.add(new JScrollPane(tblClient), BorderLayout.CENTER);
        JButton btnNgat = new JButton("Ngắt client đã chọn");
        JPanel pnNgat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnNgat.add(btnNgat);
        pnClient.add(pnNgat, BorderLayout.SOUTH);

        JPanel pnTk = new JPanel(new BorderLayout());
        pnTk.setBorder(BorderFactory.createTitledBorder("Thống kê yêu cầu theo action"));
        JTable tblTk = new JTable(mdThongKe);
        tblTk.setAutoCreateRowSorter(true);
        pnTk.add(new JScrollPane(tblTk), BorderLayout.CENTER);

        JPanel pnGoi = new JPanel(new BorderLayout(4, 4));
        pnGoi.setBorder(BorderFactory.createTitledBorder("Gói tin qua socket: NHẬN = client gửi yêu cầu, GỬI = server trả kết quả / đẩy sự kiện"));
        JTable tblGoi = new JTable(mdGoi);
        Ui.doRongCot(tblGoi, 95, 55, 140, 80, 160, 55, 700);
        tblGoi.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                if (!sel) {
                    Object chieu = t.getModel().getValueAt(t.convertRowIndexToModel(r), 1);
                    comp.setForeground("NHẬN".equals(chieu) ? new Color(0x1565C0) : new Color(0x2E7D32));
                }
                return comp;
            }
        });
        pnGoi.add(lblGoiTin, BorderLayout.NORTH);
        pnGoi.add(new JScrollPane(tblGoi), BorderLayout.CENTER);

        JSplitPane tren = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnClient, pnTk);
        tren.setResizeWeight(0.7);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tren, pnGoi);
        split.setResizeWeight(0.45);
        add(split, BorderLayout.CENTER);

        btnStart.addActionListener(e -> khoiDong());
        btnStop.addActionListener(e -> {
            server.stop();
            capNhat();
        });
        btnNgat.addActionListener(e -> ngatClient());

        for (GoiTin.Dong d : GoiTin.get().ganDay()) themGoi(d);
        GoiTin.get().addListener(d -> SwingUtilities.invokeLater(() -> themGoi(d)));
        ConnectionManager.get().addListener(() -> SwingUtilities.invokeLater(this::capNhat));
        new Timer(2000, e -> capNhat()).start();
        capNhat();
    }

    private void themGoi(GoiTin.Dong d) {
        mdGoi.insertRow(0, new Object[]{d.luc().format(GIO), d.chieu(), d.socketClient(), d.loai(), d.ten(), d.soByte(), d.noiDung()});
        if (mdGoi.getRowCount() > SO_GOI_HIEN) mdGoi.removeRow(mdGoi.getRowCount() - 1);
        lblGoiTin.setText(GoiTin.get().thongKe());
    }

    void khoiDong() {
        try {
            int p = Integer.parseInt(txtPort.getText().trim());
            server.start(p);
        } catch (NumberFormatException ex) {
            Ui.loi(this, "Cổng phải là số");
        } catch (Exception ex) {
            LogService.get().error("Không mở được cổng " + txtPort.getText(), ex);
            Ui.loi(this, "Không mở được cổng " + txtPort.getText() + ": " + ex.getMessage());
        }
        capNhat();
    }

    private void ngatClient() {
        int row = tblClient.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) mdClient.getValueAt(tblClient.convertRowIndexToModel(row), 0);
        for (ClientSession s : ConnectionManager.get().all()) {
            if (s.getId() == id) {
                LogService.get().log("WARN", s.getIp(), s.getTenDangNhap(), null, null, null, null, null,
                        "Quản trị server ngắt kết nối " + s.getDiaChi(), null);
                s.close();
            }
        }
    }

    private void capNhat() {
        boolean chay = server.isRunning();
        lblTrangThai.setText(chay ? "● Đang chạy" : "● Đã dừng");
        lblTrangThai.setForeground(chay ? Ui.XANH : Ui.DO);
        btnStart.setEnabled(!chay);
        btnStop.setEnabled(chay);
        txtPort.setEnabled(!chay);
        lblIp.setText("IP máy server: " + String.join(", ", TcpServer.ipMay()));
        lblSocket.setText(chay ? "   Socket phục vụ (ServerSocket): " + server.diaChiLangNghe() + " - client kết nối tới <IP máy server>:"
                + server.getPort() : "   Socket phục vụ: chưa mở");

        List<ClientSession> ds = ConnectionManager.get().all();
        lblSoClient.setText("   Số client: " + ds.size());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM");
        mdClient.setRowCount(0);
        for (ClientSession s : ds) {
            mdClient.addRow(new Object[]{s.getId(), s.getDiaChi(), s.getDiaChiServer(), s.getTenDangNhap(), s.getVaiTro(),
                    s.getKetNoiLuc().format(f), s.getSoYeuCau()});
        }

        Map<String, int[]> tk = new TreeMap<>();
        for (LogRecord r : LogService.get().ganDay()) {
            if (r.action() == null) continue;
            int[] v = tk.computeIfAbsent(r.action(), k -> new int[2]);
            v[0]++;
            if ("ERROR".equals(r.trangThai())) v[1]++;
        }
        mdThongKe.setRowCount(0);
        tk.forEach((a, v) -> mdThongKe.addRow(new Object[]{a, v[0], v[1]}));
    }
}