package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.log.LogExporter;
import vn.edu.dau.exam.server.log.LogRecord;
import vn.edu.dau.exam.server.log.LogService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Tab Log: log thời gian thực, lọc, tìm kiếm, xuất .log / .txt / .json. */
class LogTab extends JPanel {
    private final LogTableModel model = new LogTableModel(false, 5000);
    private final JTable table = new JTable(model);
    private final TableRowSorter<LogTableModel> sorter = new TableRowSorter<>(model);
    private final JComboBox<String> cboMuc = new JComboBox<>(new String[]{"Tất cả", "INFO", "WARN", "ERROR"});
    private final JTextField txtTim = new JTextField(18);
    private final JCheckBox chkCuon = new JCheckBox("Tự cuộn", true);
    private final JLabel lblDem = new JLabel();

    LogTab() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        top.add(new JLabel("Mức:"));
        top.add(cboMuc);
        top.add(new JLabel("Tìm (action, tài khoản, nội dung):"));
        top.add(txtTim);
        top.add(chkCuon);
        JButton btnLog = new JButton("Xuất .log");
        JButton btnTxt = new JButton("Xuất .txt");
        JButton btnJson = new JButton("Xuất .json");
        JButton btnXoa = new JButton("Xóa màn hình");
        top.add(btnLog);
        top.add(btnTxt);
        top.add(btnJson);
        top.add(btnXoa);
        top.add(lblDem);
        add(top, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setDefaultRenderer(Object.class, new MauDongRenderer());
        table.setDefaultRenderer(Long.class, new MauDongRenderer());
        Ui.doRongCot(table, 175, 50, 110, 100, 150, 60, 65, 140, 45, 400);
        add(new JScrollPane(table), BorderLayout.CENTER);

        cboMuc.addActionListener(e -> locLai());
        txtTim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { locLai(); }
            public void removeUpdate(DocumentEvent e) { locLai(); }
            public void changedUpdate(DocumentEvent e) { locLai(); }
        });
        btnLog.addActionListener(e -> xuat("log"));
        btnTxt.addActionListener(e -> xuat("txt"));
        btnJson.addActionListener(e -> xuat("json"));
        btnXoa.addActionListener(e -> { model.xoaHet(); capNhatDem(); });

        for (LogRecord r : LogService.get().ganDay()) model.them(r);
        LogService.get().addListener(r -> SwingUtilities.invokeLater(() -> {
            model.them(r);
            capNhatDem();
            if (chkCuon.isSelected() && table.getRowCount() > 0) {
                table.scrollRectToVisible(table.getCellRect(table.getRowCount() - 1, 0, true));
            }
        }));
        capNhatDem();
    }

    private void locLai() {
        List<RowFilter<LogTableModel, Integer>> fs = new ArrayList<>();
        String muc = (String) cboMuc.getSelectedItem();
        if (!"Tất cả".equals(muc)) fs.add(RowFilter.regexFilter("^" + muc + "$", 1));
        String tim = txtTim.getText().trim();
        if (!tim.isEmpty()) {
            String q = "(?iu)" + java.util.regex.Pattern.quote(tim);
            fs.add(RowFilter.regexFilter(q, 3, 4, 9));
        }
        sorter.setRowFilter(fs.isEmpty() ? null : RowFilter.andFilter(fs));
        capNhatDem();
    }

    private void capNhatDem() {
        lblDem.setText("  Hiển thị " + table.getRowCount() + " / " + model.getRowCount());
    }

    /** Xuất các dòng đang hiển thị (đã lọc). */
    private void xuat(String duoi) {
        Path p = Ui.chonFileXuat(this, "server-log", duoi);
        if (p == null) return;
        List<LogRecord> ds = new ArrayList<>();
        for (int i = 0; i < table.getRowCount(); i++) ds.add(model.get(table.convertRowIndexToModel(i)));
        try {
            LogExporter.xuat(ds, p);
            LogService.get().info("Đã xuất " + ds.size() + " dòng log ra " + p.toAbsolutePath());
            Ui.thongBao(this, "Đã xuất " + ds.size() + " dòng ra\n" + p.toAbsolutePath());
        } catch (Exception ex) {
            LogService.get().error("Xuất log thất bại", ex);
            Ui.loi(this, "Xuất thất bại: " + ex.getMessage());
        }
    }
}