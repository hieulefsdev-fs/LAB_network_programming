package vn.edu.dau.exam.client.ui.ad;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.AdActions;
import vn.edu.dau.exam.common.dto.AdDto.CanhBao;
import vn.edu.dau.exam.common.dto.AdDto.NhatKy;
import vn.edu.dau.exam.common.dto.AdDto.Phien;
import vn.edu.dau.exam.common.dto.AdDto.XuLyCanhBao;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.Map;

/** Admin - MOD-07-04: cảnh báo bất thường (khóa tài khoản / khóa phiên), phiên đăng nhập, nhật ký (chỉ ghi thêm). */
public class NhatKyPanel extends JPanel implements ManHinh {
    private final Bang<CanhBao> canhBao = new Bang<>(new String[]{"Tài khoản", "Loại", "Phát hiện lúc", "Trạng thái", "Cách xử lý",
            "Người xử lý"}, CanhBao::taiKhoan, CanhBao::loai, c -> Ui.tg(c.thoiDiem()), CanhBao::trangThai,
            c -> c.cachXuLy() == null ? "" : c.cachXuLy(), c -> c.nguoiXuLy() == null ? "" : c.nguoiXuLy());
    private final Bang<Phien> phien = new Bang<>(new String[]{"Phiên", "Tài khoản", "Vai trò", "IP", "Bắt đầu", "Trạng thái", "Kết nối"},
            Phien::phienId, Phien::taiKhoan, Phien::vaiTro, Phien::ip, p -> Ui.tg(p.batDau()), Phien::trangThai,
            p -> p.online() ? "Online" : "");
    private final Bang<NhatKy> nhatKy = new Bang<>(new String[]{"Thời điểm", "Tài khoản", "Hành động", "IP", "Chi tiết"},
            n -> Ui.tg(n.thoiDiem()), NhatKy::taiKhoan, NhatKy::hanhDong, NhatKy::ip, NhatKy::chiTiet);
    private final JTable bangCb = new JTable(canhBao);
    private final JTable bangPhien = new JTable(phien);
    private final JTextField tim = new JTextField(20);

    public NhatKyPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel t1 = new JPanel(new BorderLayout(4, 4));
        JPanel n1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n1.add(Ui.nut("Tải lại", this::taiLai));
        n1.add(Ui.nut("Khóa tài khoản", () -> xuLy("Khóa tài khoản")));
        n1.add(Ui.nut("Khóa phiên", () -> xuLy("Khóa phiên")));
        t1.add(n1, BorderLayout.NORTH);
        Ui.rongCot(bangCb, 120, 180, 150, 90, 120, 160);
        bangCb.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                CanhBao x = canhBao.get(r);
                if (!sel && x != null) comp.setBackground("Mới".equals(x.trangThai()) ? Ui.NEN_LOI : t.getBackground());
                return comp;
            }
        });
        t1.add(new JScrollPane(bangCb), BorderLayout.CENTER);

        JPanel t2 = new JPanel(new BorderLayout(4, 4));
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(Ui.nut("Tải lại", this::napPhien));
        n2.add(Ui.nut("Khóa phiên đã chọn", this::khoaPhien));
        t2.add(n2, BorderLayout.NORTH);
        Ui.rongCot(bangPhien, 60, 120, 100, 130, 150, 100, 70);
        t2.add(new JScrollPane(bangPhien), BorderLayout.CENTER);

        JPanel t3 = new JPanel(new BorderLayout(4, 4));
        JPanel n3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n3.add(new JLabel("Tìm (tài khoản, hành động, IP, chi tiết):"));
        n3.add(tim);
        tim.addActionListener(e -> napNhatKy());
        n3.add(Ui.nut("Tìm", this::napNhatKy));
        n3.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "nhat-ky", nhatKy.tatCa())));
        t3.add(n3, BorderLayout.NORTH);
        JTable bangNk = new JTable(nhatKy);
        Ui.rongCot(bangNk, 140, 100, 170, 110, 500);
        t3.add(new JScrollPane(bangNk), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Cảnh báo bất thường", t1);
        tabs.addTab("Phiên đăng nhập", t2);
        tabs.addTab("Nhật ký hệ thống", t3);
        add(tabs, BorderLayout.CENTER);
        add(new JLabel("Cảnh báo được tạo khi sai mật khẩu 5 lần hoặc đăng nhập từ IP lạ. Nhật ký chỉ ghi thêm, không sửa, không xóa."),
                BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, AdActions.CANH_BAO_DS, null, r -> canhBao.dat(Ui.ds(r, CanhBao.class)), null);
        napPhien();
        napNhatKy();
    }

    private void napPhien() {
        Ui.goi(this, AdActions.PHIEN_DS, null, r -> phien.dat(Ui.ds(r, Phien.class)), null);
    }

    private void napNhatKy() {
        Ui.goi(this, AdActions.NHAT_KY_DS, Map.of("tuKhoa", tim.getText()), r -> nhatKy.dat(Ui.ds(r, NhatKy.class)), null);
    }

    private void xuLy(String cach) {
        CanhBao c = canhBao.get(bangCb.getSelectedRow());
        if (c == null || !"Mới".equals(c.trangThai())) {
            Ui.loi(this, "Chọn cảnh báo trạng thái Mới");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, cach + " của " + c.taiKhoan() + " (" + c.loai() + ")?", "Xử lý cảnh báo",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, AdActions.CANH_BAO_XU_LY, new XuLyCanhBao(c.id(), cach), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }

    private void khoaPhien() {
        Phien p = phien.get(bangPhien.getSelectedRow());
        if (p == null || !"Hoạt động".equals(p.trangThai())) {
            Ui.loi(this, "Chọn phiên đang hoạt động");
            return;
        }
        Ui.goi(this, AdActions.PHIEN_KHOA, Map.of("phienId", p.phienId()), r -> {
            Ui.thongBao(this, r.getMessage());
            napPhien();
        }, null);
    }
}