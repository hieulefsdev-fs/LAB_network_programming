package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.DuyetPhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.GuiYeuCau;
import vn.edu.dau.exam.common.dto.CoiThiDto.Khoa;
import vn.edu.dau.exam.common.dto.CoiThiDto.PhanCong;
import vn.edu.dau.exam.common.dto.CoiThiDto.YeuCau;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;

/** Phòng Khảo thí - MOD-03-01 gửi yêu cầu cán bộ coi thi cho Khoa, MOD-03-04 xác nhận hoặc yêu cầu sửa phân công. */
public class YeuCauCoiThiPanel extends JPanel implements ManHinh {
    private final ChonLich lich = new ChonLich(this::napYeuCau);
    private final JComboBox<Khoa> khoa = new JComboBox<>();
    private final JSpinner soCanBo = new JSpinner(new SpinnerNumberModel(2, 1, 5, 1));
    private final Bang<YeuCau> yc = new Bang<>(new String[]{"Khoa", "Cán bộ/phòng", "Số phòng", "Đã phân công", "Còn thiếu",
            "Trạng thái", "Người phân công", "Phản hồi của Khảo thí"}, YeuCau::khoa, YeuCau::soCanBoMoiPhong, YeuCau::soPhong,
            YeuCau::soPhanCong, YeuCau::soCanBoConThieu, YeuCau::trangThai, y -> y.nguoiPhanCong() == null ? "" : y.nguoiPhanCong(),
            y -> y.phanHoi() == null ? "" : y.phanHoi());
    private final Bang<PhanCong> pc = new Bang<>(new String[]{"Ngày", "Giờ", "Phòng", "Học phần", "Cán bộ coi thi", "Cách phân công",
            "Lý do đổi"}, p -> NgayChon.hien(p.ngay()), p -> NgayChon.hienGio(p.gioBatDau()) + "-" + NgayChon.hienGio(p.gioKetThuc()),
            PhanCong::phong, PhanCong::hocPhan, PhanCong::canBo, p -> p.cach() == null ? "" : p.cach(),
            p -> p.lyDo() == null ? "" : p.lyDo());
    private final JTable bangYc = new JTable(yc);

    public YeuCauCoiThiPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Lịch thi:"));
        tren.add(lich);
        tren.add(new JLabel("  Khoa:"));
        tren.add(khoa);
        tren.add(new JLabel("Số cán bộ mỗi phòng:"));
        tren.add(soCanBo);
        JPanel giua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        giua.add(Ui.nut("Gửi yêu cầu cho Khoa", this::gui));
        giua.add(Ui.nut("Tải lại", this::napYeuCau));
        giua.add(Ui.nut("Đồng ý xác nhận phân công", () -> duyet(true)));
        giua.add(Ui.nut("Yêu cầu Khoa sửa...", () -> duyet(false)));
        giua.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "phan-cong-coi-thi", pc.tatCa())));
        JPanel n = new JPanel(new BorderLayout());
        n.add(tren, BorderLayout.NORTH);
        n.add(giua, BorderLayout.SOUTH);
        bangYc.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napPhanCong(); });
        Ui.rongCot(bangYc, 70, 90, 70, 90, 80, 100, 150, 250);
        JTable bangPc = new JTable(pc);
        Ui.rongCot(bangPc, 90, 100, 70, 70, 220, 100, 200);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangYc), new JScrollPane(bangPc));
        tach.setResizeWeight(0.35);
        add(n, BorderLayout.NORTH);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Yêu cầu áp dụng cho mọi phòng đã xếp thí sinh của lịch thi. Khoa phân công rồi gửi lại; đồng ý thì hệ thống "
                + "gửi lịch coi thi tới từng cán bộ."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, KtActions.KHOA_DS, null, r -> {
            Khoa cu = (Khoa) khoa.getSelectedItem();
            khoa.removeAllItems();
            for (Khoa k : Ui.ds(r, Khoa.class)) {
                khoa.addItem(k);
                if (cu != null && cu.khoaId() == k.khoaId()) khoa.setSelectedItem(k);
            }
        }, null);
        lich.nap(this);
    }

    private void napYeuCau() {
        if (lich.chon() == null) return;
        int dong = bangYc.getSelectedRow();
        Ui.goi(this, KtActions.YEU_CAU_COI_THI_DS, Map.of("lichThiId", lich.chon().lichThiId()), r -> {
            yc.dat(Ui.ds(r, YeuCau.class));
            if (yc.getRowCount() > 0) {
                int d = Math.max(0, Math.min(dong, yc.getRowCount() - 1));
                bangYc.setRowSelectionInterval(d, d);
            } else {
                pc.dat(List.of());
            }
        }, null);
    }

    private void napPhanCong() {
        YeuCau y = yc.get(bangYc.getSelectedRow());
        if (y == null) return;
        Ui.goi(this, KtActions.PHAN_CONG_DS, Map.of("yeuCauId", y.yeuCauId()), r -> pc.dat(Ui.ds(r, PhanCong.class)), null);
    }

    private void gui() {
        Khoa k = (Khoa) khoa.getSelectedItem();
        if (lich.chon() == null || k == null) {
            Ui.loi(this, "Chọn lịch thi và khoa");
            return;
        }
        Ui.goi(this, KtActions.YEU_CAU_COI_THI_GUI, new GuiYeuCau(lich.chon().lichThiId(), k.khoaId(), (Integer) soCanBo.getValue()),
                r -> {
                    Ui.thongBao(this, r.getMessage());
                    napYeuCau();
                }, null);
    }

    private void duyet(boolean dongY) {
        YeuCau y = yc.get(bangYc.getSelectedRow());
        if (y == null) {
            Ui.loi(this, "Chọn yêu cầu ở bảng trên");
            return;
        }
        String phanHoi = null;
        if (dongY) {
            String canhBao = y.soCanBoConThieu() > 0 ? "\nKhoa báo còn thiếu " + y.soCanBoConThieu() + " cán bộ, cần bổ sung từ đơn vị khác." : "";
            if (JOptionPane.showConfirmDialog(this, "Xác nhận phân công của khoa " + y.khoa() + "?" + canhBao,
                    "Xác nhận phân công", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        } else {
            phanHoi = JOptionPane.showInputDialog(this, "Nội dung Khoa cần điều chỉnh:", "Yêu cầu sửa phân công",
                    JOptionPane.QUESTION_MESSAGE);
            if (phanHoi == null) return;
        }
        Ui.goi(this, KtActions.PHAN_CONG_DUYET, new DuyetPhanCong(y.yeuCauId(), dongY, phanHoi), r -> {
            Ui.thongBao(this, r.getMessage());
            napYeuCau();
        }, null);
    }
}