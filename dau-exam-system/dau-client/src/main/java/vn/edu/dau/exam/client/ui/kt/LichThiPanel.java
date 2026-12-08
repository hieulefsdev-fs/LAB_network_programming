package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;

/** Phòng Khảo thí - MOD-02-02 lịch thi và MOD-02-03 đề thi của từng học phần. */
public class LichThiPanel extends JPanel implements ManHinh {
    private final Bang<LichThi> lich = new Bang<>(new String[]{"Tên lịch thi", "Loại", "Học kỳ", "Từ ngày", "Đến ngày",
            "Số đề", "Người tạo"}, LichThi::tenLichThi, LichThi::loai, LichThi::hocKy, l -> NgayChon.hien(l.tuNgay()),
            l -> NgayChon.hien(l.denNgay()), LichThi::soDeThi, LichThi::nguoiTao);
    private final Bang<DeThi> de = new Bang<>(new String[]{"Học phần", "Số câu", "Thời lượng (phút)", "Nhận biết %",
            "Thông hiểu %", "Vận dụng %", "Cách tạo đề", "Số ca thi"}, DeThi::hocPhan, DeThi::soCau, DeThi::thoiLuongPhut,
            DeThi::tiLeNhanBiet, DeThi::tiLeThongHieu, DeThi::tiLeVanDung, DeThi::cachTaoDe, DeThi::soCaThi);
    private final JTable bangLich = new JTable(lich);
    private final JTable bangDe = new JTable(de);
    private final JLabel tieuDeDe = new JLabel("Chọn một lịch thi để xem đề thi");
    private List<HocKy> dsHocKy = List.of();
    private List<HocPhan> dsHocPhan = List.of();

    public LichThiPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bangLich.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napDe(); });

        JPanel tren = new JPanel(new BorderLayout(4, 4));
        JPanel n1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n1.add(new JLabel("Lịch thi:"));
        n1.add(nut("Tạo lịch thi", () -> moLich(null)));
        n1.add(nut("Sửa", () -> moLich(lich.get(bangLich.getSelectedRow()))));
        n1.add(nut("Xóa", this::xoaLich));
        n1.add(nut("Xuất .json", () -> Ui.xuatJson(this, "lich-thi", lich.tatCa())));
        tren.add(n1, BorderLayout.NORTH);
        tren.add(new JScrollPane(bangLich), BorderLayout.CENTER);

        JPanel duoi = new JPanel(new BorderLayout(4, 4));
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(tieuDeDe);
        n2.add(nut("Tạo đề thi", () -> moDe(null)));
        n2.add(nut("Sửa", () -> moDe(de.get(bangDe.getSelectedRow()))));
        n2.add(nut("Xóa", this::xoaDe));
        n2.add(nut("Xuất .json", () -> Ui.xuatJson(this, "de-thi", de.tatCa())));
        duoi.add(n2, BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangDe), BorderLayout.CENTER);

        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tren, duoi);
        tach.setResizeWeight(0.5);
        add(tach, BorderLayout.CENTER);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override
    public void taiLai() {
        Ui.goi(this, KtActions.HOC_KY_DS, null, r -> dsHocKy = Ui.ds(r, HocKy.class), null);
        Ui.goi(this, KtActions.HOC_PHAN_DS, null, r -> dsHocPhan = Ui.ds(r, HocPhan.class), null);
        Ui.goi(this, KtActions.LICH_THI_DS, null, r -> datLich(Ui.ds(r, LichThi.class)), null);
    }

    private void datLich(List<LichThi> ds) {
        LichThi dangChon = lich.get(bangLich.getSelectedRow());
        lich.dat(ds);
        for (int i = 0; i < ds.size(); i++) {
            if (dangChon != null && ds.get(i).lichThiId().equals(dangChon.lichThiId())) bangLich.setRowSelectionInterval(i, i);
        }
        if (bangLich.getSelectedRow() < 0) de.dat(List.of());
    }

    private void napDe() {
        LichThi l = lich.get(bangLich.getSelectedRow());
        if (l == null) return;
        tieuDeDe.setText("Đề thi của \"" + l.tenLichThi() + "\":");
        Ui.goi(this, KtActions.DE_THI_DS, Map.of("lichThiId", l.lichThiId()), r -> de.dat(Ui.ds(r, DeThi.class)), null);
    }

    private void moLich(LichThi cu) {
        if (dsHocKy.isEmpty()) {
            Ui.loi(this, "Chưa có học kỳ nào");
            return;
        }
        new LichThiDialog(SwingUtilities.getWindowAncestor(this), dsHocKy, cu,
                r -> datLich(Ui.ds(r, LichThi.class))).setVisible(true);
    }

    private void xoaLich() {
        LichThi l = lich.get(bangLich.getSelectedRow());
        if (l == null || JOptionPane.showConfirmDialog(this, "Xóa lịch thi \"" + l.tenLichThi() + "\"?", "Xóa lịch thi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.LICH_THI_XOA, Map.of("lichThiId", l.lichThiId()), r -> datLich(Ui.ds(r, LichThi.class)), null);
    }

    private void moDe(DeThi cu) {
        LichThi l = lich.get(bangLich.getSelectedRow());
        if (l == null) {
            Ui.loi(this, "Chọn lịch thi trước");
            return;
        }
        new DeThiDialog(SwingUtilities.getWindowAncestor(this), l, dsHocPhan, cu, r -> {
            de.dat(Ui.ds(r, DeThi.class));
            taiLai();
        }).setVisible(true);
    }

    private void xoaDe() {
        DeThi d = de.get(bangDe.getSelectedRow());
        if (d == null || JOptionPane.showConfirmDialog(this, "Xóa đề thi học phần " + d.hocPhan() + "?", "Xóa đề thi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.DE_THI_XOA, Map.of("deThiId", d.deThiId()), r -> {
            de.dat(Ui.ds(r, DeThi.class));
            taiLai();
        }, null);
    }
}