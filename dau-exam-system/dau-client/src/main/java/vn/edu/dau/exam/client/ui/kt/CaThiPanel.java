package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.ToChucDto.CaThi;
import vn.edu.dau.exam.common.dto.ToChucDto.Phong;
import vn.edu.dau.exam.common.dto.ToChucDto.PhongCa;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Phòng Khảo thí - MOD-02-04: ca thi và phòng thi của từng đề thi trong lịch thi. */
public class CaThiPanel extends JPanel implements ManHinh {
    private final JComboBox<LichThi> lich = new JComboBox<>();
    private final Bang<CaThi> model = new Bang<>(new String[]{"Học phần", "Ngày thi", "Giờ", "Phòng thi", "Sức chứa",
            "Cần chỗ", "Thí sinh đã xếp"}, CaThi::hocPhan, c -> NgayChon.hien(c.ngayThi()),
            c -> NgayChon.hienGio(c.gioBatDau()) + " - " + NgayChon.hienGio(c.gioKetThuc()),
            c -> c.phong().stream().map(PhongCa::tenPhong).collect(Collectors.joining(", ")),
            c -> c.phong().stream().mapToInt(PhongCa::sucChua).sum(), CaThi::canCho,
            c -> c.phong().stream().mapToInt(PhongCa::soThiSinh).sum());
    private final JTable bang = new JTable(model);
    private List<Phong> dsPhong = List.of();
    private boolean dangNap;

    public CaThiPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Lịch thi:"));
        tren.add(lich);
        tren.add(nut("Tạo ca thi", () -> mo(null)));
        tren.add(nut("Sửa", () -> mo(model.get(bang.getSelectedRow()))));
        tren.add(nut("Xóa", this::xoa));
        tren.add(nut("Xuất .json", () -> Ui.xuatJson(this, "ca-thi", model.tatCa())));
        lich.addActionListener(e -> { if (!dangNap) napCa(); });
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Mỗi phòng chỉ dùng cho một ca trong cùng khung giờ. Tổng sức chứa các ca của một học phần phải đủ "
                + "cho số sinh viên cần chỗ."), BorderLayout.SOUTH);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override
    public void taiLai() {
        Ui.goi(this, KtActions.PHONG_DS, null, r -> dsPhong = Ui.ds(r, Phong.class), null);
        LichThi dangChon = (LichThi) lich.getSelectedItem();
        Ui.goi(this, KtActions.LICH_THI_DS, null, r -> {
            dangNap = true;
            lich.removeAllItems();
            for (LichThi l : Ui.ds(r, LichThi.class)) {
                lich.addItem(l);
                if (dangChon != null && l.lichThiId().equals(dangChon.lichThiId())) lich.setSelectedItem(l);
            }
            dangNap = false;
            napCa();
        }, null);
    }

    private void napCa() {
        LichThi l = (LichThi) lich.getSelectedItem();
        if (l == null) return;
        Ui.goi(this, KtActions.CA_THI_DS, Map.of("lichThiId", l.lichThiId()), r -> model.dat(Ui.ds(r, CaThi.class)), null);
    }

    private void mo(CaThi cu) {
        LichThi l = (LichThi) lich.getSelectedItem();
        if (l == null) {
            Ui.loi(this, "Chưa có lịch thi. Tạo lịch thi ở mục Lịch thi và đề thi");
            return;
        }
        Ui.goi(this, KtActions.DE_THI_DS, Map.of("lichThiId", l.lichThiId()), r -> {
            List<DeThi> dsDe = Ui.ds(r, DeThi.class);
            if (dsDe.isEmpty()) {
                Ui.loi(this, "Lịch thi chưa có đề thi nào");
                return;
            }
            new CaThiDialog(SwingUtilities.getWindowAncestor(this), l, dsDe, dsPhong, cu,
                    res -> model.dat(Ui.ds(res, CaThi.class))).setVisible(true);
        }, null);
    }

    private void xoa() {
        CaThi c = model.get(bang.getSelectedRow());
        if (c == null || JOptionPane.showConfirmDialog(this, "Xóa ca thi " + c.hocPhan() + " ngày " + NgayChon.hien(c.ngayThi())
                + "?", "Xóa ca thi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.CA_THI_XOA, Map.of("caThiId", c.caThiId()), r -> model.dat(Ui.ds(r, CaThi.class)), null);
    }
}