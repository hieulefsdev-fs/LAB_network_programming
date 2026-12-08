package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.client.log.ClientLog;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Cửa sổ "Nhật ký client": xem request/response đã gửi nhận, xuất .log / .txt / .json. */
public class ClientLogDialog extends JDialog {
    private static final String[] COT = {"Thời gian", "Mức", "", "Action", "Request", "KQ", "Mã lỗi", "ms", "Nội dung"};
    private static ClientLogDialog dangMo;

    private final List<ClientLog.Dong> ds = new ArrayList<>();
    private final JCheckBox chiLoi = new JCheckBox("Chỉ hiện lỗi");
    private final Model model = new Model();
    private final Consumer<ClientLog.Dong> nghe = d -> SwingUtilities.invokeLater(this::napLai);

    public static void mo(Window cha) {
        if (dangMo == null) dangMo = new ClientLogDialog(cha);
        dangMo.setVisible(true);
        dangMo.toFront();
    }

    private ClientLogDialog(Window cha) {
        super((Window) null, "Nhật ký client", ModalityType.MODELESS);   // không gắn cửa sổ cha để còn mở được sau khi đăng xuất
        JTable bang = new JTable(model);
        bang.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        int[] rong = {170, 50, 25, 140, 55, 60, 90, 45, 500};
        for (int i = 0; i < rong.length; i++) bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                if (!sel) comp.setBackground(ds.get(r).laLoi() ? Ui.NEN_LOI : t.getBackground());
                return comp;
            }
        });

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nut.add(chiLoi);
        for (String duoi : new String[]{"log", "txt", "json"}) {
            JButton b = new JButton("Xuất ." + duoi);
            b.addActionListener(e -> xuat(duoi));
            nut.add(b);
        }
        JButton xoa = new JButton("Xóa màn hình");
        xoa.addActionListener(e -> { ClientLog.get().xoa(); napLai(); });
        nut.add(xoa);
        chiLoi.addActionListener(e -> napLai());

        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        p.add(nut, BorderLayout.NORTH);
        p.add(new JScrollPane(bang), BorderLayout.CENTER);
        setContentPane(p);
        setSize(1100, 450);
        setLocationRelativeTo(cha);
        ClientLog.get().lang(nghe);
        napLai();
    }

    private void napLai() {
        ds.clear();
        for (ClientLog.Dong d : ClientLog.get().tatCa()) if (!chiLoi.isSelected() || d.laLoi()) ds.add(d);
        model.fireTableDataChanged();
    }

    private void xuat(String duoi) {
        Path f = Ui.chonFileXuat(this, "client-log", duoi);
        if (f == null) return;
        try {
            ClientLog.xuat(new ArrayList<>(ds), f);
            Ui.thongBao(this, "Đã xuất " + ds.size() + " dòng ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            Ui.loi(this, "Không xuất được: " + e.getMessage());
        }
    }

    private class Model extends AbstractTableModel {
        @Override public int getRowCount() { return ds.size(); }
        @Override public int getColumnCount() { return COT.length; }
        @Override public String getColumnName(int c) { return COT[c]; }

        @Override
        public Object getValueAt(int r, int c) {
            ClientLog.Dong d = ds.get(r);
            return switch (c) {
                case 0 -> d.thoiGian().format(ClientLog.FMT);
                case 1 -> d.mucDo();
                case 2 -> d.chieu();
                case 3 -> d.action();
                case 4 -> d.requestId();
                case 5 -> d.trangThai();
                case 6 -> d.maLoi();
                case 7 -> d.ms();
                default -> d.noiDung();
            };
        }
    }
}