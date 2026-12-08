package vn.edu.dau.exam.server.gui;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Color;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Tiện ích giao diện dùng chung cho các tab của server. */
final class Ui {
    static final Color XANH = new Color(0x2E7D32);
    static final Color DO = new Color(0xC62828);
    static final Color CAM = new Color(0xE65100);
    static final Color NEN_WARN = new Color(0xFFF3E0);
    static final Color NEN_ERROR = new Color(0xFFEBEE);

    private Ui() {}

    static void caiGiaoDien() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        }
    }

    /** Hộp thoại chọn nơi lưu file xuất (.log / .txt / .json). Trả về null nếu bỏ qua. */
    static Path chonFileXuat(JComponent cha, String tienTo, String duoi) {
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

    static void thongBao(JComponent cha, String s) {
        JOptionPane.showMessageDialog(cha, s, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    static void loi(JComponent cha, String s) {
        JOptionPane.showMessageDialog(cha, s, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    static void doRongCot(JTable t, int... rong) {
        for (int i = 0; i < rong.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        }
    }
}