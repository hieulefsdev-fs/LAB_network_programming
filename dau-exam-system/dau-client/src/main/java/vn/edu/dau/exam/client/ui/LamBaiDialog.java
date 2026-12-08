package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.common.dto.ThiDto.CauThi;
import vn.edu.dau.exam.common.dto.ThiDto.PhuongAnThi;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Cửa sổ làm bài dùng chung: THI (MOD-05-04: tự lưu từng câu lên server, đếm ngược theo giờ server),
 * ON_TAP (MOD-06-02: làm xong mới nộp và chấm), XEM (xem lại kèm đáp án đúng: ôn tập, phúc khảo).
 */
public class LamBaiDialog extends JDialog {
    public enum CheDo { THI, ON_TAP, XEM }

    private static final Color NEN_DA_LAM = new Color(0xC8E6C9);
    private static final Color NEN_SAI = new Color(0xFFCDD2);

    private final CheDo cheDo;
    private final List<CauThi> cau;
    private final Map<Integer, String> chon = new HashMap<>();
    private final String actionAnh;
    private final Map<String, ImageIcon> anh = new HashMap<>();
    private final List<JButton> soCau = new ArrayList<>();
    private final JLabel tieuDeCau = new JLabel();
    private final JTextArea noiDung = new JTextArea();
    private final JLabel hinh = new JLabel();
    private final JPanel phuongAn = new JPanel(new GridLayout(0, 1, 4, 6));
    private final JLabel trangThai = new JLabel(" ");
    private final JLabel tienDo = new JLabel(" ");
    private final JLabel dongHo = new JLabel(" ", SwingConstants.RIGHT);
    private final JButton nutNop = new JButton();
    private JTextField dienKhuyet;
    private int hienTai = 1;
    private BiConsumer<Integer, String> khiChon = (t, d) -> { };
    private Runnable khiNop = () -> { };
    private Timer timer;
    private boolean daDong;

    public LamBaiDialog(Window cha, String tieuDe, String thongTin, List<CauThi> cau, CheDo cheDo, String actionAnh) {
        super(cha, tieuDe, ModalityType.MODELESS);
        this.cau = cau;
        this.cheDo = cheDo;
        this.actionAnh = actionAnh;
        for (CauThi c : cau) if (c.daChon() != null) chon.put(c.thuTu(), c.daChon());

        JLabel tt = new JLabel(thongTin);
        tt.setFont(tt.getFont().deriveFont(Font.BOLD, 14f));
        dongHo.setFont(dongHo.getFont().deriveFont(Font.BOLD, 22f));
        JPanel dau = new JPanel(new BorderLayout());
        dau.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        dau.add(tt, BorderLayout.CENTER);
        dau.add(dongHo, BorderLayout.EAST);

        JPanel luoi = new JPanel(new GridLayout(0, 5, 4, 4));
        for (CauThi c : cau) {
            JButton b = new JButton(String.valueOf(c.thuTu()));
            b.setMargin(new java.awt.Insets(2, 2, 2, 2));
            b.addActionListener(e -> hien(c.thuTu()));
            soCau.add(b);
            luoi.add(b);
        }
        JPanel trai = new JPanel(new BorderLayout());
        trai.setBorder(BorderFactory.createTitledBorder("Câu hỏi"));
        trai.add(luoi, BorderLayout.NORTH);
        JScrollPane cuonTrai = new JScrollPane(trai);
        cuonTrai.setPreferredSize(new Dimension(240, 0));

        noiDung.setEditable(false);
        noiDung.setLineWrap(true);
        noiDung.setWrapStyleWord(true);
        noiDung.setFont(noiDung.getFont().deriveFont(15f));
        noiDung.setOpaque(false);
        tieuDeCau.setFont(tieuDeCau.getFont().deriveFont(Font.BOLD, 15f));
        JPanel cauHoi = new JPanel(new BorderLayout(6, 8));
        cauHoi.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JPanel tren = new JPanel(new BorderLayout(4, 6));
        tren.add(tieuDeCau, BorderLayout.NORTH);
        tren.add(noiDung, BorderLayout.CENTER);
        tren.add(hinh, BorderLayout.SOUTH);
        cauHoi.add(tren, BorderLayout.NORTH);
        JPanel bao = new JPanel(new BorderLayout());
        bao.add(phuongAn, BorderLayout.NORTH);
        cauHoi.add(bao, BorderLayout.CENTER);

        JPanel duoi = new JPanel(new BorderLayout());
        duoi.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JPanel dieuHuong = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dieuHuong.add(Ui.nut("◀ Câu trước", () -> hien(hienTai - 1)));
        dieuHuong.add(Ui.nut("Câu sau ▶", () -> hien(hienTai + 1)));
        dieuHuong.add(tienDo);
        duoi.add(dieuHuong, BorderLayout.WEST);
        duoi.add(trangThai, BorderLayout.CENTER);
        nutNop.setText(cheDo == CheDo.THI ? "Nộp bài" : cheDo == CheDo.ON_TAP ? "Nộp và chấm" : "Đóng");
        nutNop.addActionListener(e -> {
            if (cheDo == CheDo.XEM) dispose();
            else xacNhanNop();
        });
        duoi.add(nutNop, BorderLayout.EAST);

        JPanel goc = new JPanel(new BorderLayout());
        goc.add(dau, BorderLayout.NORTH);
        goc.add(cuonTrai, BorderLayout.WEST);
        goc.add(new JScrollPane(cauHoi), BorderLayout.CENTER);
        goc.add(duoi, BorderLayout.SOUTH);
        setContentPane(goc);
        setSize(1050, 680);
        setLocationRelativeTo(cha);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { dongCuaSo(); }
        });
        if (cheDo == CheDo.XEM) {
            long dung = cau.stream().filter(c -> Boolean.TRUE.equals(c.dung())).count();
            dongHo.setText(dung + "/" + cau.size() + " câu đúng");
        }
        if (!cau.isEmpty()) hien(1);
        capNhatLuoi();
    }

    /** Callback khi sinh viên đổi đáp án một câu (THI: lưu ngay lên server). */
    public void setKhiChon(BiConsumer<Integer, String> f) { khiChon = f; }

    /** Callback khi bấm nộp (sau khi đã xác nhận). */
    public void setKhiNop(Runnable r) { khiNop = r; }

    public Map<Integer, String> dapAn() {
        luuDienKhuyet();
        return new HashMap<>(chon);
    }

    public void baoTrangThai(String s, boolean loi) {
        trangThai.setForeground(loi ? Ui.DO : Ui.XANH);
        trangThai.setText(s);
    }

    /** Đếm ngược tới hạn nộp theo giờ server; hết giờ gọi hetGio một lần. */
    public void demNguoc(LocalDateTime hanNop, LocalDateTime gioServer, Runnable hetGio) {
        Duration lech = Duration.between(LocalDateTime.now(), gioServer);
        timer = new Timer(500, null);
        timer.addActionListener(e -> {
            long giay = Duration.between(LocalDateTime.now().plus(lech), hanNop).getSeconds();
            if (giay <= 0) {
                dongHo.setText("Hết giờ");
                timer.stop();
                hetGio.run();
                return;
            }
            dongHo.setForeground(giay <= 300 ? Ui.DO : Color.DARK_GRAY);
            dongHo.setText(String.format("Còn %02d:%02d", giay / 60, giay % 60));
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    /** Đóng cửa sổ khi bài đã kết thúc (nộp, hết giờ, bị dừng). */
    public void ketThuc(String thongBao) {
        if (daDong) return;
        daDong = true;
        if (timer != null) timer.stop();
        dispose();
        if (thongBao != null) JOptionPane.showMessageDialog(getOwner(), thongBao, "Kết thúc bài làm", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        daDong = true;
        super.dispose();
    }

    private void dongCuaSo() {
        if (cheDo == CheDo.XEM) {
            dispose();
            return;
        }
        String s = cheDo == CheDo.THI ? "Đóng cửa sổ làm bài? Bài vẫn tính giờ theo server; vào lại bằng mã để làm tiếp."
                : "Đóng đề ôn tập? Các câu đã chọn chưa được lưu.";
        if (JOptionPane.showConfirmDialog(this, s, "Đóng", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
    }

    private void xacNhanNop() {
        luuDienKhuyet();
        long chuaLam = cau.stream().filter(c -> chon.get(c.thuTu()) == null).count();
        String s = (chuaLam > 0 ? "Còn " + chuaLam + " câu chưa làm.\n" : "") + (cheDo == CheDo.THI
                ? "Nộp bài? Sau khi nộp không làm tiếp được." : "Nộp và chấm đề ôn tập?");
        if (JOptionPane.showConfirmDialog(this, s, nutNop.getText(), JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) khiNop.run();
    }

    private void doi(int thuTu, String dapAn) {
        String cu = chon.get(thuTu);
        if (dapAn == null || dapAn.isBlank()) chon.remove(thuTu);
        else chon.put(thuTu, dapAn);
        capNhatLuoi();
        if (!java.util.Objects.equals(cu, chon.get(thuTu))) khiChon.accept(thuTu, chon.get(thuTu));
    }

    private void luuDienKhuyet() {
        if (dienKhuyet != null && cheDo != CheDo.XEM) {
            String v = dienKhuyet.getText().trim();
            if (!v.equals(chon.getOrDefault(hienTai, ""))) doi(hienTai, v);
        }
    }

    private void capNhatLuoi() {
        for (int i = 0; i < soCau.size(); i++) {
            CauThi c = cau.get(i);
            JButton b = soCau.get(i);
            Color nen = null;
            if (cheDo == CheDo.XEM && c.dung() != null) nen = c.dung() ? NEN_DA_LAM : NEN_SAI;
            else if (chon.get(c.thuTu()) != null) nen = NEN_DA_LAM;
            b.setBackground(nen);
            b.setFont(b.getFont().deriveFont(c.thuTu() == hienTai ? Font.BOLD : Font.PLAIN));
            b.setBorder(c.thuTu() == hienTai ? BorderFactory.createLineBorder(Ui.XANH, 2) : BorderFactory.createEtchedBorder());
        }
        long da = cau.stream().filter(c -> chon.get(c.thuTu()) != null).count();
        tienDo.setText("   Đã làm " + da + "/" + cau.size() + "   ");
    }

    private void hien(int thuTu) {
        if (thuTu < 1 || thuTu > cau.size()) return;
        luuDienKhuyet();
        hienTai = thuTu;
        CauThi c = cau.get(thuTu - 1);
        tieuDeCau.setText("Câu " + thuTu + "/" + cau.size() + "  (" + c.loai() + ")");
        noiDung.setText(c.noiDung());
        hienAnh(c.anh());
        phuongAn.removeAll();
        dienKhuyet = null;
        String daChon = chon.get(thuTu);
        boolean khoa = cheDo == CheDo.XEM;
        if ("Điền khuyết".equals(c.loai())) {
            JTextField f = new JTextField(daChon == null ? "" : daChon, 40);
            f.setEditable(!khoa);
            f.addActionListener(e -> luuDienKhuyet());
            f.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) { luuDienKhuyet(); }
            });
            dienKhuyet = f;
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
            p.add(new JLabel("Câu trả lời:"));
            p.add(f);
            if (!khoa) p.add(Ui.nut("Lưu", this::luuDienKhuyet));
            phuongAn.add(p);
        } else {
            boolean nhieu = "Nhiều đáp án".equals(c.loai());
            ButtonGroup g = new ButtonGroup();
            List<AbstractButton> ds = new ArrayList<>();
            for (PhuongAnThi p : c.phuongAn()) {
                AbstractButton b = nhieu ? new JCheckBox() : new JRadioButton();
                b.setText("<html>" + p.kyHieu() + ". " + html(p.noiDung()) + "</html>");
                b.setFont(b.getFont().deriveFont(14f));
                b.setActionCommand(p.kyHieu());
                b.setSelected(daChon != null && List.of(daChon.split(",")).contains(p.kyHieu()));
                if (khoa && c.dapAnDung() != null && List.of(c.dapAnDung().split(",")).contains(p.kyHieu())) {
                    b.setForeground(Ui.XANH);
                    b.setText("<html><b>" + p.kyHieu() + ". " + html(p.noiDung()) + "  ✔</b></html>");
                }
                if (!nhieu) g.add(b);
                ds.add(b);
                phuongAn.add(b);
            }
            for (AbstractButton b : ds) {
                if (khoa) {
                    // Xem lại: giữ nguyên lựa chọn cũ (không làm mờ chữ như setEnabled(false))
                    boolean goc = b.isSelected();
                    b.addActionListener(e -> {
                        g.clearSelection();
                        for (AbstractButton x : ds) x.setSelected(daChon != null && List.of(daChon.split(",")).contains(x.getActionCommand()));
                    });
                    b.setSelected(goc);
                    continue;
                }
                b.addActionListener(e -> {
                    List<String> k = new ArrayList<>();
                    for (AbstractButton x : ds) if (x.isSelected()) k.add(x.getActionCommand());
                    doi(thuTu, String.join(",", k));
                });
            }
            if (!khoa && !nhieu) {
                JPanel boChon = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                boChon.add(Ui.nut("Bỏ chọn", () -> {
                    g.clearSelection();
                    doi(thuTu, null);
                }));
                phuongAn.add(boChon);
            }
        }
        if (khoa) {
            JLabel kq = new JLabel("Đáp án đúng: " + (c.dapAnDung() == null ? "" : c.dapAnDung()) + "    Bạn chọn: "
                    + (daChon == null ? "(không làm)" : daChon) + "    " + (Boolean.TRUE.equals(c.dung()) ? "ĐÚNG" : "SAI"));
            kq.setFont(kq.getFont().deriveFont(Font.BOLD, 14f));
            kq.setForeground(Boolean.TRUE.equals(c.dung()) ? Ui.XANH : Ui.DO);
            phuongAn.add(kq);
        }
        phuongAn.revalidate();
        phuongAn.repaint();
        capNhatLuoi();
    }

    private static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void hienAnh(String ten) {
        hinh.setIcon(null);
        hinh.setText(null);
        if (ten == null || actionAnh == null) return;
        if (anh.containsKey(ten)) {
            hinh.setIcon(anh.get(ten));
            return;
        }
        hinh.setText("Đang tải ảnh...");
        Ui.goi(this, actionAnh, Map.of("ten", ten), r -> {
            byte[] b = Base64.getDecoder().decode(r.getData().path("base64").asText());
            ImageIcon ic = new ImageIcon(b);
            if (ic.getIconWidth() > 600) {
                ic = new ImageIcon(ic.getImage().getScaledInstance(600, -1, Image.SCALE_SMOOTH));
            }
            anh.put(ten, ic);
            if (cau.get(hienTai - 1).anh() != null && cau.get(hienTai - 1).anh().equals(ten)) {
                hinh.setText(null);
                hinh.setIcon(ic);
            }
        }, loi -> hinh.setText("Không tải được ảnh: " + loi));
    }

    /** Mở cửa sổ xem lại bài (đáp án đúng, đúng / sai từng câu). */
    public static void xem(Component cha, String tieuDe, String thongTin, List<CauThi> cau, String actionAnh) {
        new LamBaiDialog(javax.swing.SwingUtilities.getWindowAncestor(cha), tieuDe, thongTin, cau, CheDo.XEM, actionAnh)
                .setVisible(true);
    }
}