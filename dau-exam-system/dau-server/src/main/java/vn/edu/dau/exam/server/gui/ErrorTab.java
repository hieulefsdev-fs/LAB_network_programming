package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.log.LogExporter;
import vn.edu.dau.exam.server.log.LogRecord;
import vn.edu.dau.exam.server.log.LogService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Tab Quản lý lỗi: chỉ WARN / ERROR, xem chi tiết, đánh dấu đã xử lý, thống kê, xuất file. */
class ErrorTab extends JPanel {
    private static final int COT_TT = LogTableModel.COT.length;
    private final LogTableModel model = new LogTableModel(true, 5000);
    private final JTable table = new JTable(model);
    private final TableRowSorter<LogTableModel> sorter = new TableRowSorter<>(model);
    private final JComboBox<String> cboTt = new JComboBox<>(new String[]{"Tất cả", "Mới", "Đã xem", "Đã xử lý"});
    private final JTextArea txtChiTiet = new JTextArea();
    private final JLabel lblThongKe = new JLabel();

    ErrorTab() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        top.add(new JLabel("Trạng thái:"));
        top.add(cboTt);
        JButton btnXuLy = new JButton("Đánh dấu đã xử lý");
        JButton btnLog = new JButton("Xuất .log");
        JButton btnTxt = new JButton("Xuất .txt");
        JButton btnJson = new JButton("Xuất .json");
        top.add(btnXuLy);
        top.add(btnLog);
        top.add(btnTxt);
        top.add(btnJson);
        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        lblThongKe.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        north.add(lblThongKe, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setDefaultRenderer(Object.class, new MauDongRenderer());
        table.setDefaultRenderer(Long.class, new MauDongRenderer());
        Ui.doRongCot(table, 175, 50, 110, 100, 150, 60, 65, 140, 45, 310, 80);
        txtChiTiet.setEditable(false);
        txtChiTiet.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane spCt = new JScrollPane(txtChiTiet);
        spCt.setBorder(BorderFactory.createTitledBorder("Chi tiết lỗi (dữ liệu yêu cầu đã che, stack trace)"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), spCt);
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        cboTt.addActionListener(e -> {
            String tt = (String) cboTt.getSelectedItem();
            sorter.setRowFilter("Tất cả".equals(tt) ? null : RowFilter.regexFilter("^" + tt + "$", COT_TT));
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int v = table.getSelectedRow();
            if (v < 0) return;
            int row = table.convertRowIndexToModel(v);
            LogRecord r = model.get(row);
            txtChiTiet.setText("Mã lỗi   : " + n(r.maLoi()) + "\nAction   : " + n(r.action()) + "\nTài khoản: " + n(r.taiKhoan())
                    + "\nIP       : " + n(r.ip()) + "\nNội dung : " + n(r.noiDung()) + "\n\n" + (r.chiTiet() == null ? "" : r.chiTiet()));
            txtChiTiet.setCaretPosition(0);
            if ("Mới".equals(model.getTrangThai(row))) model.setTrangThai(row, "Đã xem");
        });
        btnXuLy.addActionListener(e -> {
            for (int v : table.getSelectedRows()) model.setTrangThai(table.convertRowIndexToModel(v), "Đã xử lý");
            capNhatThongKe();
        });
        btnLog.addActionListener(e -> xuat("log"));
        btnTxt.addActionListener(e -> xuat("txt"));
        btnJson.addActionListener(e -> xuat("json"));

        for (LogRecord r : LogService.get().ganDay()) if (r.laLoi()) model.them(r);
        LogService.get().addListener(r -> {
            if (r.laLoi()) SwingUtilities.invokeLater(() -> { model.them(r); capNhatThongKe(); });
        });
        capNhatThongKe();
    }

    private static String n(String s) { return s == null ? "-" : s; }

    private void capNhatThongKe() {
        Map<String, Integer> theoMa = new TreeMap<>();
        Map<String, Integer> theoModule = new TreeMap<>();
        int chuaXuLy = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            LogRecord r = model.get(i);
            theoMa.merge(r.maLoi() == null ? "(khác)" : r.maLoi(), 1, Integer::sum);
            String mod = r.action() == null ? "(kết nối)" : r.action().split("_")[0];
            theoModule.merge(mod, 1, Integer::sum);
            if (!"Đã xử lý".equals(model.getTrangThai(i))) chuaXuLy++;
        }
        lblThongKe.setText("<html><b>Tổng: " + model.getRowCount() + "</b> (chưa xử lý " + chuaXuLy + ")"
                + " &nbsp;|&nbsp; Theo mã lỗi: " + theoMa + " &nbsp;|&nbsp; Theo module: " + theoModule + "</html>");
    }

    private void xuat(String duoi) {
        Path p = Ui.chonFileXuat(this, "server-loi", duoi);
        if (p == null) return;
        List<LogRecord> ds = new ArrayList<>();
        for (int i = 0; i < table.getRowCount(); i++) ds.add(model.get(table.convertRowIndexToModel(i)));
        try {
            LogExporter.xuat(ds, p);
            Ui.thongBao(this, "Đã xuất " + ds.size() + " lỗi ra\n" + p.toAbsolutePath());
        } catch (Exception ex) {
            LogService.get().error("Xuất lỗi thất bại", ex);
            Ui.loi(this, "Xuất thất bại: " + ex.getMessage());
        }
    }
}