package vn.edu.dau.exam.client.ui.khoa;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KhoaActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.CanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.DoiCanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThemCanBo;
import vn.edu.dau.exam.common.dto.CoiThiDto.YeuCau;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

/** Khoa / Trưởng bộ môn - MOD-03-02 phân công tự động, MOD-03-03 đổi / bổ sung thủ công, MOD-03-04 gửi Phòng Khảo thí. */
public class PhanCongPanel extends JPanel implements ManHinh {
    private final Bang<YeuCau> yc = new Bang<>(new String[]{"Lịch thi", "Cán bộ/phòng", "Số phòng", "Đã phân công", "Còn thiếu",
            "Trạng thái", "Phản hồi của Khảo thí"}, YeuCau::lichThi, YeuCau::soCanBoMoiPhong, YeuCau::soPhong, YeuCau::soPhanCong,
            YeuCau::soCanBoConThieu, YeuCau::trangThai, y -> y.phanHoi() == null ? "" : y.phanHoi());
    private final Bang<PhanCong> pc = new Bang<>(new String[]{"Ngày", "Giờ", "Phòng", "Học phần", "Cán bộ coi thi", "Cách phân công",
            "Lý do đổi / bổ sung"}, p -> NgayChon.hien(p.ngay()), p -> NgayChon.hienGio(p.gioBatDau()) + "-" + NgayChon.hienGio(p.gioKetThuc()),
            PhanCong::phong, PhanCong::hocPhan, PhanCong::canBo, p -> p.cach() == null ? "" : p.cach(),
            p -> p.lyDo() == null ? "" : p.lyDo());
    private final Bang<CanBo> cb = new Bang<>(new String[]{"Mã số", "Họ tên", "Số buổi coi thi", "Lịch dạy sắp tới"},
            CanBo::maSo, CanBo::hoTen, CanBo::soBuoiCoi, CanBo::lichDay);
    private final JTable bangYc = new JTable(yc);
    private final JTable bangPc = new JTable(pc);

    public PhanCongPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Phân công tự động", this::tuDong));
        tren.add(Ui.nut("Đổi cán bộ...", this::doi));
        tren.add(Ui.nut("Bổ sung vào chỗ thiếu...", this::them));
        tren.add(Ui.nut("Gửi Phòng Khảo thí", this::gui));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "phan-cong-coi-thi", pc.tatCa())));
        bangYc.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napPhanCong(); });
        Ui.rongCot(bangYc, 220, 90, 70, 90, 80, 100, 260);
        Ui.rongCot(bangPc, 90, 100, 60, 70, 200, 100, 200);
        bangPc.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                PhanCong p = pc.get(r);
                if (!sel && p != null) comp.setBackground(p.canBoId() == null ? Ui.NEN_LOI : t.getBackground());
                return comp;
            }
        });
        JTable bangCb = new JTable(cb);
        Ui.rongCot(bangCb, 70, 170, 100, 400);
        JPanel phai = new JPanel(new BorderLayout());
        phai.add(new JLabel("Cán bộ coi thi của khoa (lịch dạy, số buổi đã coi):"), BorderLayout.NORTH);
        phai.add(new JScrollPane(bangCb), BorderLayout.CENTER);
        JSplitPane duoi = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangPc), phai);
        duoi.setResizeWeight(0.6);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangYc), duoi);
        tach.setResizeWeight(0.25);
        add(tren, BorderLayout.NORTH);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Tự động: mỗi phòng chọn cán bộ rảnh có ít buổi coi thi nhất, tự loại người trùng lịch dạy / coi thi. "
                + "Dòng nền đỏ là chỗ còn thiếu cán bộ."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        int dong = bangYc.getSelectedRow();
        Ui.goi(this, KhoaActions.YEU_CAU_DS, null, r -> {
            yc.dat(Ui.ds(r, YeuCau.class));
            if (yc.getRowCount() > 0) {
                int d = Math.max(0, Math.min(dong, yc.getRowCount() - 1));
                bangYc.setRowSelectionInterval(d, d);
            } else {
                pc.dat(List.of());
            }
        }, null);
        Ui.goi(this, KhoaActions.CAN_BO_DS, null, r -> cb.dat(Ui.ds(r, CanBo.class)), null);
    }

    private void napPhanCong() {
        YeuCau y = yc.get(bangYc.getSelectedRow());
        if (y == null) return;
        Ui.goi(this, KhoaActions.PHAN_CONG_DS, Map.of("yeuCauId", y.yeuCauId()), r -> pc.dat(Ui.ds(r, PhanCong.class)), null);
    }

    private YeuCau chon() {
        YeuCau y = yc.get(bangYc.getSelectedRow());
        if (y == null) Ui.loi(this, "Chọn yêu cầu coi thi ở bảng trên");
        return y;
    }

    private void tuDong() {
        YeuCau y = chon();
        if (y == null) return;
        if (y.soPhanCong() > 0 && JOptionPane.showConfirmDialog(this, "Phân công lại từ đầu? Các dòng đã đổi thủ công sẽ bị thay.",
                "Phân công tự động", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KhoaActions.TU_DONG, Map.of("yeuCauId", y.yeuCauId()), r -> {
            int thieu = r.getData().path("soThieu").asInt();
            Ui.thongBao(this, "Đã phân công " + r.getData().path("soPhanCong").asInt() + " lượt cán bộ cho "
                    + r.getData().path("soPhong").asInt() + " phòng." + (thieu > 0 ? "\nCòn thiếu " + thieu
                    + " cán bộ: bổ sung thủ công hoặc báo Phòng Khảo thí khi gửi." : ""));
            taiLai();
        }, null);
    }

    /** Hộp thoại chọn cán bộ + lý do; trả về {cán bộ, lý do} hoặc null. */
    private Object[] chonCanBo(String tieuDe, String moTa) {
        JComboBox<CanBo> chon = new JComboBox<>(cb.tatCa().toArray(new CanBo[0]));
        JTextField lyDo = new JTextField(30);
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel(moTa));
        p.add(new JLabel("Cán bộ:"));
        p.add(chon);
        p.add(new JLabel("Lý do (bắt buộc):"));
        p.add(lyDo);
        if (JOptionPane.showConfirmDialog(this, p, tieuDe, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        if (chon.getSelectedItem() == null) return null;
        return new Object[]{chon.getSelectedItem(), lyDo.getText()};
    }

    private void doi() {
        PhanCong p = pc.get(bangPc.getSelectedRow());
        if (p == null || p.canBoId() == null) {
            Ui.loi(this, "Chọn dòng đã có cán bộ để đổi");
            return;
        }
        Object[] k = chonCanBo("Đổi cán bộ coi thi", "Phòng " + p.phong() + " " + NgayChon.hien(p.ngay()) + ", thay " + p.canBo());
        if (k == null) return;
        Ui.goi(this, KhoaActions.DOI_CAN_BO, new DoiCanBo(p.phanCongId(), ((CanBo) k[0]).canBoId(), (String) k[1]), r -> taiLai(), null);
    }

    private void them() {
        PhanCong p = pc.get(bangPc.getSelectedRow());
        if (p == null || p.canBoId() != null) {
            Ui.loi(this, "Chọn dòng \"(còn thiếu)\" để bổ sung cán bộ");
            return;
        }
        Object[] k = chonCanBo("Bổ sung cán bộ coi thi", "Phòng " + p.phong() + " " + NgayChon.hien(p.ngay()) + " "
                + NgayChon.hienGio(p.gioBatDau()));
        if (k == null) return;
        Ui.goi(this, KhoaActions.THEM_CAN_BO, new ThemCanBo(p.yeuCauId(), p.phongCaId(), ((CanBo) k[0]).canBoId(), (String) k[1]),
                r -> taiLai(), null);
    }

    private void gui() {
        YeuCau y = chon();
        if (y == null) return;
        if (JOptionPane.showConfirmDialog(this, "Gửi phân công coi thi " + y.lichThi() + " cho Phòng Khảo thí?",
                "Gửi phân công", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KhoaActions.GUI, Map.of("yeuCauId", y.yeuCauId()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }
}