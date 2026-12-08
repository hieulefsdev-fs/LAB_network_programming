package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.core.ClientSession;
import vn.edu.dau.exam.server.core.ConnectionManager;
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
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Tab Server: bật / tắt server, xem client đang kết nối, thống kê yêu cầu theo action. */
class ServerTab extends JPanel {
    private final TcpServer server;
    private final JTextField txtPort;
    private final JButton btnStart = new JButton("Khởi động");
    private final JButton btnStop = new JButton("Dừng");
    private final JLabel lblTrangThai = new JLabel();
    private final JLabel lblSoClient = new JLabel();
    private final DefaultTableModel mdClient = new DefaultTableModel(
            new String[]{"ID", "Địa chỉ", "Tài khoản", "Vai trò", "Kết nối lúc", "Số yêu cầu"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel mdThongKe = new DefaultTableModel(
            new String[]{"Action", "Số yêu cầu", "Số lỗi"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblClient = new JTable(mdClient);

    ServerTab(TcpServer server, int port, String thongTinCsdl) {
        super(new BorderLayout(8, 8));
        this.server = server;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtPort = new JTextField(String.valueOf(port), 6);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        top.add(new JLabel("Cổng TCP:"));
        top.add(txtPort);
        top.add(btnStart);
        top.add(btnStop);
        lblTrangThai.setFont(lblTrangThai.getFont().deriveFont(Font.BOLD));
        top.add(lblTrangThai);
        top.add(lblSoClient);
        top.add(new JLabel("   CSDL: " + thongTinCsdl));
        add(top, BorderLayout.NORTH);

        JPanel pnClient = new JPanel(new BorderLayout(4, 4));
        pnClient.setBorder(BorderFactory.createTitledBorder("Client đang kết nối"));
        tblClient.setAutoCreateRowSorter(true);
        Ui.doRongCot(tblClient, 40, 200, 120, 100, 140, 80);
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

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnClient, pnTk);
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        btnStart.addActionListener(e -> khoiDong());
        btnStop.addActionListener(e -> {
            server.stop();
            capNhat();
        });
        btnNgat.addActionListener(e -> ngatClient());

        ConnectionManager.get().addListener(() -> SwingUtilities.invokeLater(this::capNhat));
        new Timer(2000, e -> capNhat()).start();
        capNhat();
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

        List<ClientSession> ds = ConnectionManager.get().all();
        lblSoClient.setText("   Số client: " + ds.size());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM");
        mdClient.setRowCount(0);
        for (ClientSession s : ds) {
            mdClient.addRow(new Object[]{s.getId(), s.getDiaChi(), s.getTenDangNhap(), s.getVaiTro(),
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