package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.client.net.TcpClient;
import vn.edu.dau.exam.common.AppInfo;
import vn.edu.dau.exam.common.action.AuthActions;
import vn.edu.dau.exam.common.action.SysActions;
import vn.edu.dau.exam.common.dto.auth.DangNhapRequest;
import vn.edu.dau.exam.common.dto.auth.DangNhapResponse;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Màn hình kết nối + đăng nhập. Nhớ server, cổng, tên đăng nhập vào client.properties. */
public class LoginFrame extends JFrame {
    private static final Path CAU_HINH = Path.of("client.properties");

    private final JTextField host = new JTextField("localhost", 16);
    private final JTextField port = new JTextField(String.valueOf(AppInfo.CONG_MAC_DINH), 6);
    private final JTextField ten = new JTextField(16);
    private final JPasswordField matKhau = new JPasswordField(16);
    private final JLabel trangThai = new JLabel(" ");
    private final JButton nutDangNhap = new JButton("Đăng nhập");

    public LoginFrame() {
        super(AppInfo.TEN_HE_THONG + " - Đăng nhập");
        docCauHinh();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel tieuDe = new JLabel(AppInfo.TEN_HE_THONG);
        tieuDe.setFont(tieuDe.getFont().deriveFont(Font.BOLD, 18f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 3;
        p.add(tieuDe, g);

        g.gridwidth = 1;
        dong(p, g, 1, "Server", host);
        g.gridx = 2; p.add(port, g);
        dong(p, g, 2, "Tên đăng nhập", ten);
        dong(p, g, 3, "Mật khẩu", matKhau);

        JButton nutKiemTra = new JButton("Kiểm tra kết nối");
        JButton nutNhatKy = new JButton("Nhật ký client");
        JPanel nut = new JPanel();
        nut.add(nutKiemTra);
        nut.add(nutDangNhap);
        nut.add(nutNhatKy);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 3;
        p.add(nut, g);
        g.gridy = 5;
        p.add(trangThai, g);

        nutKiemTra.addActionListener(e -> kiemTra());
        nutDangNhap.addActionListener(e -> dangNhap());
        matKhau.addActionListener(e -> dangNhap());
        nutNhatKy.addActionListener(e -> ClientLogDialog.mo(this));
        getRootPane().setDefaultButton(nutDangNhap);

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        (ten.getText().isBlank() ? ten : matKhau).requestFocusInWindow();
    }

    private static void dong(JPanel p, GridBagConstraints g, int y, String nhan, java.awt.Component o) {
        g.gridx = 0; g.gridy = y;
        p.add(new JLabel(nhan), g);
        g.gridx = 1;
        p.add(o, g);
    }

    /** Kết nối (nếu chưa) ở luồng nền rồi chạy tiếp trên luồng giao diện. */
    private void ketNoiRoi(Runnable tiep) {
        String h = host.getText().trim();
        int cong;
        try {
            cong = Integer.parseInt(port.getText().trim());
        } catch (NumberFormatException e) {
            baoLoi("Cổng phải là số");
            return;
        }
        if (TcpClient.get().daKetNoi(h, cong)) {
            tiep.run();
            return;
        }
        baoTin("Đang kết nối " + h + ":" + cong + "...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                TcpClient.get().ketNoi(h, cong);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    tiep.run();
                } catch (Exception e) {
                    baoLoi("Không kết nối được " + h + ":" + cong + " (" + e.getCause().getMessage() + ")");
                }
            }
        }.execute();
    }

    private void kiemTra() {
        ketNoiRoi(() -> {
            long t0 = System.currentTimeMillis();
            Ui.goi(this, SysActions.PING, null, res -> baoTin("Kết nối tốt - server phiên bản "
                    + res.getData().path("phienBan").asText() + ", độ trễ "
                    + (System.currentTimeMillis() - t0) + " ms"), this::baoLoi);
        });
    }

    private void dangNhap() {
        String tenDn = ten.getText().trim();
        String mk = new String(matKhau.getPassword());
        if (tenDn.isEmpty() || mk.isEmpty()) {
            baoLoi("Nhập tên đăng nhập và mật khẩu");
            return;
        }
        nutDangNhap.setEnabled(false);
        ketNoiRoi(() -> guiDangNhap(tenDn, mk, null));
    }

    /** Tài khoản bật xác thực 2 lớp: server trả E_2FA thì hỏi mã 6 số rồi gửi lại. */
    private void guiDangNhap(String tenDn, String mk, String ma2Lop) {
        Ui.goi(this, AuthActions.DANG_NHAP, new DangNhapRequest(tenDn, mk, ma2Lop), res -> {
            luuCauHinh();
            DangNhapResponse kq = res.dataAs(DangNhapResponse.class);
            new MainFrame(kq).setVisible(true);
            dispose();
        }, loi -> {
            if (loi.endsWith("[E_2FA]")) {
                String ma = javax.swing.JOptionPane.showInputDialog(this, "Nhập mã xác thực 2 lớp (6 số trên ứng dụng Authenticator):",
                        "Xác thực 2 lớp", javax.swing.JOptionPane.QUESTION_MESSAGE);
                if (ma != null && !ma.isBlank()) {
                    guiDangNhap(tenDn, mk, ma.trim());
                    return;
                }
            }
            nutDangNhap.setEnabled(true);
            matKhau.setText("");
            baoLoi(loi);
        });
    }

    private void baoTin(String s) {
        trangThai.setForeground(Ui.XANH);
        trangThai.setText(s);
    }

    private void baoLoi(String s) {
        nutDangNhap.setEnabled(true);
        trangThai.setForeground(Ui.DO);
        trangThai.setText(s);
    }

    private void docCauHinh() {
        if (!Files.exists(CAU_HINH)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(CAU_HINH)) {
            p.load(r);
            host.setText(p.getProperty("host", host.getText()));
            port.setText(p.getProperty("port", port.getText()));
            ten.setText(p.getProperty("tenDangNhap", ""));
        } catch (Exception ignored) { }
    }

    private void luuCauHinh() {
        Properties p = new Properties();
        p.setProperty("host", host.getText().trim());
        p.setProperty("port", port.getText().trim());
        p.setProperty("tenDangNhap", ten.getText().trim());
        try (Writer w = Files.newBufferedWriter(CAU_HINH)) {
            p.store(w, "Cau hinh client DAU");
        } catch (Exception ignored) { }
    }
}