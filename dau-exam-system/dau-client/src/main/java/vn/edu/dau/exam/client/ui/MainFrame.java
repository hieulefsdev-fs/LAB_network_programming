package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.client.net.TcpClient;
import vn.edu.dau.exam.common.AppInfo;
import vn.edu.dau.exam.common.action.AuthActions;
import vn.edu.dau.exam.common.action.SysActions;
import vn.edu.dau.exam.common.action.TbActions;
import vn.edu.dau.exam.common.dto.TbDto;
import vn.edu.dau.exam.common.dto.auth.DangNhapResponse;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Cửa sổ chính sau khi đăng nhập: menu chức năng theo vai trò, thanh trạng thái kết nối. */
public class MainFrame extends JFrame {
    private static final String TRANG_CHU = "Trang chủ";

    private final DangNhapResponse tk;
    private final CardLayout the = new CardLayout();
    private final JPanel noiDung = new JPanel(the);
    private final JLabel ketNoi = new JLabel();
    private final JLabel ping = new JLabel(" ");
    private final Timer hen = new Timer(15_000, e -> kiemTraPing());
    private final Map<String, JPanel> manHinh = new HashMap<>();
    private final Consumer<Message> ngheSuKien = m -> SwingUtilities.invokeLater(() -> suKien(m));
    private final ThongBaoPanel thongBao = new ThongBaoPanel(n -> capNhatChuaDoc(n), this::chonMenu);
    private JList<String> menu;
    private int chuaDoc;
    private boolean dangDong;

    public MainFrame(DangNhapResponse tk) {
        super(AppInfo.TEN_HE_THONG + " - " + ten(tk) + " (" + ChucNang.tenVaiTro(tk.vaiTro()) + ")");
        this.tk = tk;
        setJMenuBar(taoMenu());

        DefaultListModel<String> ds = new DefaultListModel<>();
        ds.addElement(TRANG_CHU);
        noiDung.add(trangChu(), TRANG_CHU);
        for (String cn : ChucNang.theoVaiTro(tk.vaiTro())) ds.addElement(cn);
        ds.addElement(ChucNang.THONG_BAO);
        manHinh.put(ChucNang.THONG_BAO, thongBao);
        noiDung.add(thongBao, ChucNang.THONG_BAO);
        menu = new JList<>(ds);
        menu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menu.setFixedCellHeight(32);
        menu.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
                if (ChucNang.THONG_BAO.equals(v) && chuaDoc > 0) v = v + " (" + chuaDoc + " mới)";
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, sel, f);
                c.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
                return c;
            }
        });
        menu.setSelectedIndex(0);
        menu.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menu.getSelectedValue() != null) moManHinh(menu.getSelectedValue());
        });
        JScrollPane trai = new JScrollPane(menu);
        trai.setPreferredSize(new Dimension(220, 0));

        JPanel thanh = new JPanel(new GridLayout(1, 3));
        thanh.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        thanh.add(ketNoi);
        thanh.add(new JLabel(tk.tenDangNhap() + " - " + ChucNang.tenVaiTro(tk.vaiTro()), SwingConstants.CENTER));
        ping.setHorizontalAlignment(SwingConstants.RIGHT);
        thanh.add(ping);

        JPanel goc = new JPanel(new BorderLayout());
        goc.add(trai, BorderLayout.WEST);
        goc.add(noiDung, BorderLayout.CENTER);
        goc.add(thanh, BorderLayout.SOUTH);
        setContentPane(goc);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { thoat(); }
        });
        TcpClient.get().setKhiMatKetNoi(() -> SwingUtilities.invokeLater(this::matKetNoi));
        TcpClient.get().langSuKien(ngheSuKien);
        daKetNoi(true);
        hen.start();
        kiemTraPing();
        thongBao.taiLai();
    }

    /** Tạo màn hình lần đầu khi chọn, những lần sau chỉ tải lại dữ liệu. */
    private void moManHinh(String ten) {
        if (!TRANG_CHU.equals(ten) && !manHinh.containsKey(ten)) {
            JPanel p = ChucNang.manHinh(ten);
            if (p == null) p = dangXayDung(ten);
            manHinh.put(ten, p);
            noiDung.add(p, ten);
        }
        the.show(noiDung, ten);
        if (manHinh.get(ten) instanceof ManHinh m) m.taiLai();
    }

    /** EVENT do server đẩy về (không phải trả lời cho request nào). */
    private void suKien(Message m) {
        if (dangDong) return;
        if (TbActions.EVENT_THONG_BAO.equals(m.getEvent())) {
            TbDto tb = m.dataAs(TbDto.class);
            capNhatChuaDoc(chuaDoc + 1);
            Ui.toast(tb.tieuDe(), tb.noiDung());
            if (thongBao.isShowing()) thongBao.taiLai();
            return;
        }
        if (AuthActions.EVENT_BUOC_DANG_XUAT.equals(m.getEvent())) {
            dangDong = true;
            hen.stop();
            JOptionPane.showMessageDialog(this, m.getData().path("lyDo").asText("Phiên đăng nhập đã kết thúc")
                    + ".\nLiên hệ Admin nếu cần hỗ trợ.", "Bị đăng xuất", JOptionPane.WARNING_MESSAGE);
            veDangNhap();
            return;
        }
        // Các EVENT khác (phát mã, kết thúc bài, giám sát) chuyển cho màn hình đã mở
        for (JPanel p : manHinh.values()) {
            if (p instanceof NgheSuKien n) n.suKien(m);
        }
    }

    void chonMenu(String ten) {
        menu.setSelectedValue(ten, true);
    }

    private void capNhatChuaDoc(int n) {
        chuaDoc = n;
        if (menu != null) menu.repaint();
    }

    private static String ten(DangNhapResponse tk) {
        return tk.hoTen() == null ? tk.tenDangNhap() : tk.hoTen();
    }

    private JMenuBar taoMenu() {
        JMenu ht = new JMenu("Hệ thống");
        JMenuItem nk = new JMenuItem("Nhật ký client");
        nk.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        nk.addActionListener(e -> ClientLogDialog.mo(this));
        JMenuItem dx = new JMenuItem("Đăng xuất");
        dx.addActionListener(e -> dangXuat());
        JMenuItem th = new JMenuItem("Thoát");
        th.addActionListener(e -> thoat());
        ht.add(nk);
        ht.addSeparator();
        ht.add(dx);
        ht.add(th);
        JMenuBar mb = new JMenuBar();
        mb.add(ht);
        return mb;
    }

    private JPanel trangChu() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel chao = new JLabel("Xin chào " + ten(tk));
        chao.setFont(chao.getFont().deriveFont(Font.BOLD, 20f));
        p.add(chao);
        p.add(new JLabel("Tài khoản: " + tk.tenDangNhap() + " (mã " + tk.maTaiKhoan() + ")"));
        p.add(new JLabel("Vai trò: " + ChucNang.tenVaiTro(tk.vaiTro())));
        p.add(new JLabel("Đăng nhập lúc (giờ server): " + tk.gioServer().replace('T', ' ').substring(0, Math.min(19, tk.gioServer().length()))));
        p.add(new JLabel("Chọn chức năng ở menu bên trái."));
        JPanel bao = new JPanel(new BorderLayout());
        bao.add(p, BorderLayout.NORTH);
        return bao;
    }

    private JPanel dangXayDung(String ten) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel t = new JLabel(ten);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 18f));
        p.add(t, BorderLayout.NORTH);
        JLabel s = new JLabel("Chức năng đang được xây dựng.", SwingConstants.CENTER);
        s.setForeground(Ui.XAM);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    private void daKetNoi(boolean ok) {
        ketNoi.setForeground(ok ? Ui.XANH : Ui.DO);
        ketNoi.setText(ok ? "● Socket " + TcpClient.get().socketCucBo() + " → server " + TcpClient.get().diaChi()
                : "● Mất kết nối " + TcpClient.get().diaChi());
    }

    private void kiemTraPing() {
        long t0 = System.currentTimeMillis();
        Ui.goi(null, SysActions.PING, null,
                res -> ping.setText("Ping " + (System.currentTimeMillis() - t0) + " ms"),
                loi -> ping.setText("Ping lỗi: " + loi));
    }

    private void matKetNoi() {
        if (dangDong) return;
        hen.stop();
        daKetNoi(false);
        JOptionPane.showMessageDialog(this, "Mất kết nối tới server " + TcpClient.get().diaChi()
                + ".\nVui lòng đăng nhập lại.", "Mất kết nối", JOptionPane.WARNING_MESSAGE);
        veDangNhap();
    }

    private void dangXuat() {
        Ui.goi(this, AuthActions.DANG_XUAT, null, res -> veDangNhap(), loi -> veDangNhap());
    }

    private void veDangNhap() {
        dong();
        new LoginFrame().setVisible(true);
    }

    private void thoat() {
        if (JOptionPane.showConfirmDialog(this, "Đăng xuất và thoát chương trình?", "Thoát",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!TcpClient.get().daKetNoi()) System.exit(0);
        Ui.goi(this, AuthActions.DANG_XUAT, null, res -> System.exit(0), loi -> System.exit(0));
    }

    private void dong() {
        dangDong = true;
        hen.stop();
        TcpClient.get().setKhiMatKetNoi(null);
        TcpClient.get().boLangSuKien(ngheSuKien);
        TcpClient.get().dong();
        dispose();
    }
}