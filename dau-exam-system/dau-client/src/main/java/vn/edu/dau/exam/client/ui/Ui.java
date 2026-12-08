package vn.edu.dau.exam.client.ui;

import com.fasterxml.jackson.databind.SerializationFeature;
import vn.edu.dau.exam.client.net.TcpClient;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JWindow;
import javax.swing.Timer;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Tiện ích giao diện client. */
public final class Ui {
    public static final Color XANH = new Color(0x2E7D32);
    public static final Color DO = new Color(0xC62828);
    public static final Color XAM = new Color(0x757575);
    public static final Color NEN_LOI = new Color(0xFFEBEE);

    private Ui() {}

    public static void caiGiaoDien() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        }
    }

    /**
     * Gửi request ở luồng nền rồi xử lý kết quả trên luồng giao diện.
     * OK -> gọi khiOk. Lỗi nghiệp vụ hoặc mất kết nối -> gọi khiLoi (null thì hiện hộp thoại lỗi).
     */
    public static void goi(Component cha, String action, Object data, Consumer<Message> khiOk, Consumer<String> khiLoi) {
        if (cha != null) cha.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Message, Void>() {
            @Override
            protected Message doInBackground() throws Exception {
                return TcpClient.get().gui(action, data);
            }

            @Override
            protected void done() {
                if (cha != null) cha.setCursor(Cursor.getDefaultCursor());
                String loi;
                try {
                    Message res = get();
                    if (res.isOk()) {
                        khiOk.accept(res);
                        return;
                    }
                    loi = res.getMessage() + " [" + res.getErrorCode() + "]";
                } catch (Exception e) {
                    Throwable c = e.getCause() == null ? e : e.getCause();
                    loi = c.getMessage();
                }
                if (khiLoi != null) khiLoi.accept(loi);
                else loi(cha, loi);
            }
        }.execute();
    }

    public static Path chonFileXuat(Component cha, String tienTo, String duoi) {
        try { Files.createDirectories(Path.of("exports")); } catch (Exception ignored) { }
        JFileChooser fc = new JFileChooser(new File("exports"));
        String ten = tienTo + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "." + duoi;
        fc.setSelectedFile(new File("exports", ten));
        fc.setFileFilter(new FileNameExtensionFilter("File ." + duoi, duoi));
        if (fc.showSaveDialog(cha) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + duoi)) f = new File(f.getParentFile(), f.getName() + "." + duoi);
        return f.toPath();
    }

    public static void thongBao(Component cha, String s) {
        JOptionPane.showMessageDialog(cha, s, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void loi(Component cha, String s) {
        JOptionPane.showMessageDialog(cha, s, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Đọc data của response thành danh sách DTO. */
    public static <T> List<T> ds(Message res, Class<T> cls) {
        if (res.getData() == null) return List.of();
        return Json.MAPPER.convertValue(res.getData(), Json.MAPPER.getTypeFactory().constructCollectionType(List.class, cls));
    }

    /** Xuất dữ liệu đang xem ra file .json trong thư mục exports. */
    public static void xuatJson(Component cha, String tienTo, Object data) {
        Path f = chonFileXuat(cha, tienTo, "json");
        if (f == null) return;
        try {
            Files.writeString(f, Json.MAPPER.copy().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(data));
            thongBao(cha, "Đã xuất ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            loi(cha, "Không xuất được: " + e.getMessage());
        }
    }

    /** Hộp thông báo nhỏ góc phải dưới màn hình, tự ẩn sau 6 giây (dùng khi server đẩy EVENT). */
    public static void toast(String tieuDe, String noiDung) {
        JWindow w = new JWindow();
        JLabel l = new JLabel("<html><b>" + tieuDe + "</b><br>" + noiDung + "</html>");
        l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(XANH, 2),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        l.setOpaque(true);
        l.setBackground(new Color(0xF1F8E9));
        w.add(l);
        w.setSize(Math.min(420, l.getPreferredSize().width + 10), l.getPreferredSize().height + 10);
        Rectangle man = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        w.setLocation(man.x + man.width - w.getWidth() - 16, man.y + man.height - w.getHeight() - 16);
        w.setAlwaysOnTop(true);
        w.setVisible(true);
        Timer t = new Timer(6000, e -> w.dispose());
        t.setRepeats(false);
        t.start();
    }

    public static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    /** Thời điểm ISO (2026-12-08T20:15:30) -> 20:15:30 08/12/2026. */
    public static String tg(String iso) {
        if (iso == null || iso.length() < 16) return iso == null ? "" : iso;
        String gio = iso.length() >= 19 ? iso.substring(11, 19) : iso.substring(11, 16);
        return gio + " " + iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }

    public static String diem(Double d) { return d == null ? "" : String.format("%.2f", d); }

    /** Đặt độ rộng các cột của bảng. */
    public static void rongCot(JTable t, int... rong) {
        for (int i = 0; i < rong.length && i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
    }

    /** Hộp thoại không chặn hiện một bảng. */
    public static JDialog moBang(Component cha, String tieuDe, JTable bang, int rong, int cao) {
        JDialog dl = new JDialog(SwingUtilities.getWindowAncestor(cha), tieuDe, Dialog.ModalityType.MODELESS);
        dl.add(new JScrollPane(bang));
        dl.setSize(rong, cao);
        dl.setLocationRelativeTo(cha);
        dl.setVisible(true);
        return dl;
    }
}