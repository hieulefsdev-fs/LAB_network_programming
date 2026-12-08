package vn.edu.dau.exam.client.ui.coithi;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.NgheSuKien;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.DungBai;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhongGs;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThiSinhGs;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * MOD-05-02 phát mã vào thi và MOD-05-06 giám sát thi. Cán bộ coi thi: phòng được phân công, được dừng bài và lập biên bản.
 * Phòng Khảo thí: xem mọi phòng đã công bố và phát mã.
 */
public class GiamSatPanel extends JPanel implements ManHinh, NgheSuKien {
    private static final Color NEN_DUNG = new Color(0xFFCDD2);
    private static final Color NEN_LAM = new Color(0xE8F5E9);

    private final boolean coiThi;
    private final Bang<PhongGs> phong = new Bang<>(new String[]{"Học phần", "Ngày", "Giờ", "Phòng", "Thí sinh", "Đang làm",
            "Đã kết thúc", "Mã vào thi", "Phát mã lúc", "Cán bộ coi thi"}, PhongGs::hocPhan, p -> NgayChon.hien(p.ngay()),
            p -> NgayChon.hienGio(p.gioBatDau()) + "-" + NgayChon.hienGio(p.gioKetThuc()), PhongGs::phong, PhongGs::soThiSinh,
            PhongGs::dangLam, PhongGs::daKetThuc, p -> p.maCode() == null ? "" : p.maCode(), p -> Ui.tg(p.thoiDiemPhatMa()),
            PhongGs::canBo);
    private final Bang<ThiSinhGs> ts = new Bang<>(new String[]{"SBD", "MSSV", "Họ tên", "Máy", "Trạng thái", "Đã làm", "Bắt đầu",
            "Kết thúc", "Vi phạm", "SV ký lúc"}, ThiSinhGs::soBaoDanh, ThiSinhGs::mssv, ThiSinhGs::hoTen,
            t -> t.online() ? "Đang kết nối" : "Không kết nối", ThiSinhGs::trangThai,
            t -> t.baiLamId() == null ? "" : t.soDaLam() + "/" + t.soCau(), t -> t.batDau() == null ? "" : t.batDau(),
            t -> t.ketThuc() == null ? "" : t.ketThuc(), t -> t.viPham() == null ? "" : t.viPham(), t -> t.daKy() == null ? "" : t.daKy());
    private final JTable bangPhong = new JTable(phong);
    private final JTable bangTs = new JTable(ts);
    private final JLabel ma = new JLabel("Mã vào thi: ------");
    private final Timer napLai = new Timer(700, e -> napPhong());
    private final Timer dinhKy = new Timer(20_000, null);

    public GiamSatPanel(boolean coiThi) {
        super(new BorderLayout(6, 6));
        this.coiThi = coiThi;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        napLai.setRepeats(false);
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::napPhong));
        tren.add(Ui.nut("Phát mã vào thi", this::phatMa));
        ma.setFont(ma.getFont().deriveFont(Font.BOLD, 26f));
        ma.setForeground(Ui.XANH);
        tren.add(ma);
        bangPhong.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) chonPhong(); });
        Ui.rongCot(bangPhong, 180, 85, 95, 60, 60, 60, 75, 90, 140, 200);
        Ui.rongCot(bangTs, 50, 95, 170, 100, 90, 60, 70, 70, 220, 100);
        bangTs.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                ThiSinhGs x = ts.get(r);
                if (!sel && x != null) {
                    comp.setBackground("Bị dừng".equals(x.trangThai()) ? NEN_DUNG : "Đang làm".equals(x.trangThai()) ? NEN_LAM : t.getBackground());
                    comp.setForeground(x.online() || x.baiLamId() != null ? t.getForeground() : Ui.XAM);
                }
                return comp;
            }
        });
        JPanel duoi = new JPanel(new BorderLayout(4, 4));
        JPanel n = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n.add(new JLabel("Thí sinh trong phòng:"));
        if (coiThi) {
            n.add(Ui.nut("Dừng bài và lập biên bản...", this::dungBai));
            n.add(Ui.nut("Sinh viên đã ký biên bản", this::daKy));
        }
        n.add(Ui.nut("Xuất biên bản .txt", this::xuatBienBan));
        n.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "giam-sat", ts.tatCa())));
        duoi.add(n, BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangTs), BorderLayout.CENTER);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangPhong), duoi);
        tach.setResizeWeight(0.3);
        add(tren, BorderLayout.NORTH);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Chỉ phát mã được khi tới giờ bắt đầu ca. Trạng thái thí sinh tự cập nhật khi có thay đổi."), BorderLayout.SOUTH);
        dinhKy.addActionListener(e -> {
            if (!isDisplayable()) dinhKy.stop();          // đã đăng xuất, cửa sổ chính đã đóng
            else if (isShowing()) napPhong();
        });
        dinhKy.start();
    }

    @Override
    public void taiLai() { napPhong(); }

    @Override
    public void suKien(Message m) {
        if (!ThiActions.EVENT_GIAM_SAT.equals(m.getEvent())) return;
        PhongGs p = phong.get(bangPhong.getSelectedRow());
        if (p != null && p.phongCaId() == m.getData().path("phongCaId").asInt()) napLai.restart();
    }

    private void napPhong() {
        PhongGs cu = phong.get(bangPhong.getSelectedRow());
        Ui.goi(this, ThiActions.PHONG_DS, null, r -> {
            List<PhongGs> ds = Ui.ds(r, PhongGs.class);
            phong.dat(ds);
            for (int i = 0; i < ds.size(); i++) {
                if (cu != null && ds.get(i).phongCaId() == cu.phongCaId()) bangPhong.setRowSelectionInterval(i, i);
            }
            if (bangPhong.getSelectedRow() < 0 && !ds.isEmpty()) bangPhong.setRowSelectionInterval(0, 0);
            if (ds.isEmpty()) {
                ts.dat(List.of());
                ma.setText("Mã vào thi: ------");
            }
        }, null);
    }

    private void chonPhong() {
        PhongGs p = phong.get(bangPhong.getSelectedRow());
        if (p == null) return;
        ma.setText("Mã vào thi: " + (p.maCode() == null ? "------" : p.maCode()));
        napThiSinh();
    }

    private void napThiSinh() {
        PhongGs p = phong.get(bangPhong.getSelectedRow());
        if (p == null) return;
        int dong = bangTs.getSelectedRow();
        Ui.goi(this, ThiActions.THI_SINH, Map.of("phongCaId", p.phongCaId()), r -> {
            ts.dat(Ui.ds(r, ThiSinhGs.class));
            if (dong >= 0 && dong < ts.getRowCount()) bangTs.setRowSelectionInterval(dong, dong);
        }, null);
    }

    private void phatMa() {
        PhongGs p = phong.get(bangPhong.getSelectedRow());
        if (p == null) {
            Ui.loi(this, "Chọn phòng thi");
            return;
        }
        Ui.goi(this, ThiActions.PHAT_MA, Map.of("phongCaId", p.phongCaId()), r -> {
            String m = r.getData().path("maCode").asText();
            ma.setText("Mã vào thi: " + m);
            Ui.thongBao(this, "Mã vào thi phòng " + p.phong() + ": " + m + "\nĐã báo tới " + r.getData().path("soMayNhan").asInt()
                    + " máy sinh viên đang kết nối. Đọc mã cho thí sinh trong phòng.");
            napPhong();
        }, null);
    }

    private ThiSinhGs chonThiSinh() {
        ThiSinhGs t = ts.get(bangTs.getSelectedRow());
        if (t == null) Ui.loi(this, "Chọn thí sinh ở bảng dưới");
        return t;
    }

    private void dungBai() {
        ThiSinhGs t = chonThiSinh();
        if (t == null) return;
        if (t.baiLamId() == null || !"Đang làm".equals(t.trangThai())) {
            Ui.loi(this, "Chỉ dừng được bài đang làm");
            return;
        }
        JTextArea nd = new JTextArea(4, 40);
        nd.setLineWrap(true);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JLabel("<html>Cưỡng chế dừng bài thi của <b>" + t.mssv() + " - " + t.hoTen() + "</b> (SBD " + t.soBaoDanh()
                + ").<br>Bài làm được khóa và lưu nguyên trạng. Nội dung vi phạm:</html>"), BorderLayout.NORTH);
        p.add(new JScrollPane(nd), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, p, "Dừng bài và lập biên bản", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        Ui.goi(this, ThiActions.DUNG_BAI, new DungBai(t.baiLamId(), nd.getText()), r -> {
            Ui.thongBao(this, r.getMessage() + ". Mời sinh viên ký biên bản rồi bấm \"Sinh viên đã ký biên bản\".");
            napThiSinh();
        }, null);
    }

    private void daKy() {
        ThiSinhGs t = chonThiSinh();
        if (t == null) return;
        if (t.bienBanId() == null) {
            Ui.loi(this, "Thí sinh chưa có biên bản");
            return;
        }
        Ui.goi(this, ThiActions.KY_BIEN_BAN, Map.of("bienBanId", t.bienBanId()), r -> napThiSinh(), null);
    }

    private void xuatBienBan() {
        ThiSinhGs t = ts.get(bangTs.getSelectedRow());
        PhongGs p = phong.get(bangPhong.getSelectedRow());
        if (t == null || p == null || t.bienBanId() == null) {
            Ui.loi(this, "Chọn thí sinh có biên bản vi phạm");
            return;
        }
        Path f = Ui.chonFileXuat(this, "bien-ban-" + t.mssv(), "txt");
        if (f == null) return;
        String s = "TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG\n\nBIÊN BẢN VI PHẠM QUY CHẾ THI\n\n"
                + "Kỳ thi: " + p.lichThi() + "\nHọc phần: " + p.hocPhan() + "\nPhòng: " + p.phong() + "   Ngày: " + NgayChon.hien(p.ngay())
                + "   Ca: " + NgayChon.hienGio(p.gioBatDau()) + "-" + NgayChon.hienGio(p.gioKetThuc())
                + "\n\nThí sinh: " + t.hoTen() + "   MSSV: " + t.mssv() + "   SBD: " + t.soBaoDanh()
                + "\nThời điểm dừng bài: " + t.ketThuc() + "\nNội dung vi phạm: " + t.viPham()
                + "\n\nCán bộ coi thi: " + p.canBo() + "\nSinh viên ký lúc: " + (t.daKy() == null ? "(chưa ký)" : t.daKy())
                + "\n\n      Cán bộ coi thi                          Thí sinh vi phạm\n      (ký, ghi rõ họ tên)                     (ký, ghi rõ họ tên)\n";
        try {
            Files.writeString(f, s);
            Ui.thongBao(this, "Đã xuất ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            Ui.loi(this, "Không xuất được: " + e.getMessage());
        }
    }
}