package vn.edu.dau.exam.client.ui.gv;

import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.NhActions;
import vn.edu.dau.exam.common.dto.NhDto;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.ChiTieu;
import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Window;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** MOD-01-04 nhập tay / MOD-01-06 sửa câu hỏi. Câu đã gửi hoặc đã ẩn chỉ mở để xem. */
class CauHoiDialog extends JDialog {
    private final JComboBox<Chuong> chuong;
    private final JComboBox<String> loai = new JComboBox<>(NhDto.LOAI.toArray(String[]::new));
    private final JComboBox<String> mucDo = new JComboBox<>(NhDto.MUC_DO.toArray(String[]::new));
    private final JTextArea noiDung = new JTextArea(5, 50);
    private final JCheckBox[] dung = new JCheckBox[4];
    private final JTextField[] pa = new JTextField[4];
    private final JLabel anh = new JLabel();
    private final JLabel thongBao = new JLabel(" ");
    private final int nganHangId;
    private final CauHoi cu;
    private final Consumer<ChiTieu> xong;
    private String anhTen;
    private byte[] anhMoi;

    CauHoiDialog(Window cha, int nganHangId, List<Chuong> dsChuong, CauHoi cu, boolean chiXem, Consumer<ChiTieu> xong) {
        super(cha, cu == null ? "Thêm câu hỏi" : chiXem ? "Xem câu hỏi (" + cu.trangThai() + " - không sửa được)"
                : "Sửa câu hỏi " + cu.cauHoiId(), ModalityType.APPLICATION_MODAL);
        this.nganHangId = nganHangId;
        this.cu = cu;
        this.xong = xong;
        chuong = new JComboBox<>(dsChuong.toArray(Chuong[]::new));
        noiDung.setLineWrap(true);
        noiDung.setWrapStyleWord(true);

        JPanel f = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        dong(f, g, 0, "Chương", chuong);
        dong(f, g, 1, "Loại câu", loai);
        dong(f, g, 2, "Mức độ", mucDo);
        dong(f, g, 3, "Nội dung", new JScrollPane(noiDung));
        for (int i = 0; i < 4; i++) {
            final int k = i;
            dung[i] = new JCheckBox(String.valueOf("ABCD".charAt(i)));
            dung[i].setToolTipText("Tick nếu là đáp án đúng");
            dung[i].addActionListener(e -> chiMotDapAn(k));
            pa[i] = new JTextField(45);
            dong(f, g, 4 + i, null, pa[i]);
            g.gridx = 0;
            f.add(dung[i], g);
        }
        JPanel pAnh = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JButton chonAnh = new JButton("Chọn ảnh...");
        JButton boAnh = new JButton("Bỏ ảnh");
        JButton xemAnh = new JButton("Xem ảnh");
        chonAnh.addActionListener(e -> chonAnh());
        boAnh.addActionListener(e -> { anhTen = null; anhMoi = null; hienAnh(); });
        xemAnh.addActionListener(e -> xemAnh());
        pAnh.add(anh);
        pAnh.add(chonAnh);
        pAnh.add(boAnh);
        pAnh.add(xemAnh);
        dong(f, g, 8, "Ảnh minh họa", pAnh);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton luu = new JButton(cu == null ? "Lưu và thêm tiếp" : "Lưu");
        JButton dong = new JButton("Đóng");
        luu.addActionListener(e -> luu());
        dong.addActionListener(e -> dispose());
        if (!chiXem) nut.add(luu);
        nut.add(dong);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(thongBao, BorderLayout.CENTER);
        duoi.add(nut, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(f, BorderLayout.CENTER);
        p.add(duoi, BorderLayout.SOUTH);
        setContentPane(p);

        if (cu != null) dien(dsChuong);
        loai.addActionListener(e -> theoLoai());
        theoLoai();
        hienAnh();
        if (chiXem) {
            for (java.awt.Component c : new java.awt.Component[]{chuong, loai, mucDo, noiDung, chonAnh, boAnh}) c.setEnabled(false);
            for (int i = 0; i < 4; i++) { dung[i].setEnabled(false); pa[i].setEditable(false); }
        }
        pack();
        setLocationRelativeTo(cha);
    }

    private static void dong(JPanel f, GridBagConstraints g, int y, String nhan, java.awt.Component o) {
        g.gridy = y;
        if (nhan != null) {
            g.gridx = 0;
            f.add(new JLabel(nhan), g);
        }
        g.gridx = 1;
        f.add(o, g);
    }

    private void dien(List<Chuong> dsChuong) {
        for (Chuong c : dsChuong) if (c.chuongId().equals(cu.chuongId())) chuong.setSelectedItem(c);
        loai.setSelectedItem(cu.loaiCauHoi());
        mucDo.setSelectedItem(cu.mucDo());
        noiDung.setText(cu.noiDung());
        for (PhuongAn p : cu.phuongAn()) {
            int i = "ABCD".indexOf(p.kyHieu());
            pa[i].setText(p.noiDung());
            dung[i].setSelected(p.laDapAnDung());
        }
        anhTen = cu.anhMinhHoa();
    }

    /** Đúng/Sai: A = Đúng, B = Sai. Điền khuyết: chỉ ô A là đáp án. Các loại khác: 4 phương án A-D. */
    private void theoLoai() {
        String l = (String) loai.getSelectedItem();
        int so = "Đúng/Sai".equals(l) ? 2 : "Điền khuyết".equals(l) ? 1 : 4;
        for (int i = 0; i < 4; i++) {
            boolean bat = i < so;
            dung[i].setEnabled(bat && !"Điền khuyết".equals(l));
            pa[i].setEnabled(bat);
            pa[i].setEditable(bat && !"Đúng/Sai".equals(l));
            if (!bat) { pa[i].setText(""); dung[i].setSelected(false); }
        }
        if ("Đúng/Sai".equals(l)) {
            pa[0].setText("Đúng");
            pa[1].setText("Sai");
        } else if ("Điền khuyết".equals(l)) {
            dung[0].setSelected(true);
            pa[0].setToolTipText("Nhập đáp án đúng cần điền");
        }
    }

    private void chiMotDapAn(int k) {
        String l = (String) loai.getSelectedItem();
        if (dung[k].isSelected() && !"Nhiều đáp án".equals(l)) {
            for (int i = 0; i < 4; i++) if (i != k) dung[i].setSelected(false);
        }
    }

    private void luu() {
        String l = (String) loai.getSelectedItem();
        int so = "Đúng/Sai".equals(l) ? 2 : "Điền khuyết".equals(l) ? 1 : 4;
        List<PhuongAn> ds = new ArrayList<>();
        for (int i = 0; i < so; i++) {
            ds.add(new PhuongAn(String.valueOf("ABCD".charAt(i)), pa[i].getText(), dung[i].isSelected()));
        }
        Chuong c = (Chuong) chuong.getSelectedItem();
        CauHoi q = new CauHoi(cu == null ? null : cu.cauHoiId(), nganHangId, c == null ? null : c.chuongId(), null,
                noiDung.getText(), l, (String) mucDo.getSelectedItem(), anhTen,
                anhMoi == null ? null : Base64.getEncoder().encodeToString(anhMoi), null, null, ds);
        Ui.goi(this, cu == null ? NhActions.CAU_HOI_THEM : NhActions.CAU_HOI_SUA, q, res -> {
            xong.accept(res.dataAs(ChiTieu.class));
            if (cu != null) {
                dispose();
                return;
            }
            noiDung.setText("");
            for (int i = 0; i < 4; i++) { dung[i].setSelected(false); if (pa[i].isEditable()) pa[i].setText(""); }
            anhTen = null;
            anhMoi = null;
            hienAnh();
            theoLoai();
            thongBao.setForeground(Ui.XANH);
            thongBao.setText(res.getMessage());
            noiDung.requestFocusInWindow();
        }, s -> {
            thongBao.setForeground(Ui.DO);
            thongBao.setText(s);
        });
    }

    private void chonAnh() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Ảnh (.png, .jpg, .gif)", "png", "jpg", "jpeg", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            byte[] b = Files.readAllBytes(fc.getSelectedFile().toPath());
            if (b.length > 512 * 1024) {
                thongBao.setForeground(Ui.DO);
                thongBao.setText("Ảnh tối đa 512 KB");
                return;
            }
            anhMoi = b;
            anhTen = fc.getSelectedFile().getName();
            hienAnh();
        } catch (Exception e) {
            Ui.loi(this, "Không đọc được ảnh: " + e.getMessage());
        }
    }

    private void hienAnh() {
        anh.setText(anhTen == null ? "(không có ảnh)" : anhTen + (anhMoi != null ? " (" + anhMoi.length / 1024 + " KB)" : ""));
    }

    private void xemAnh() {
        if (anhMoi != null) {
            hopAnh(anhMoi);
        } else if (anhTen != null) {
            Ui.goi(this, NhActions.ANH, Map.of("ten", anhTen),
                    res -> hopAnh(Base64.getDecoder().decode(res.getData().path("base64").asText())), null);
        }
    }

    private void hopAnh(byte[] b) {
        ImageIcon ic = new ImageIcon(b);
        if (ic.getIconWidth() > 700) {
            ic = new ImageIcon(ic.getImage().getScaledInstance(700, -1, Image.SCALE_SMOOTH));
        }
        JOptionPane.showMessageDialog(this, new JLabel(ic), "Ảnh minh họa", JOptionPane.PLAIN_MESSAGE);
    }
}