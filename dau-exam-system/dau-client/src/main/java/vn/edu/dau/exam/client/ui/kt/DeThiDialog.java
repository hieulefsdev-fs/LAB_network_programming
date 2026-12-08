package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.KhoCau;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** MOD-02-03: cấu trúc đề thi của một học phần trong lịch thi. Đề cụ thể sinh khi thí sinh vào thi. */
class DeThiDialog extends JDialog {
    private final JComboBox<HocPhan> hocPhan;
    private final JSpinner soCau = new JSpinner(new SpinnerNumberModel(30, 1, 200, 1));
    private final JSpinner thoiLuong = new JSpinner(new SpinnerNumberModel(45, 5, 300, 5));
    private final JSpinner nb = new JSpinner(new SpinnerNumberModel(40, 0, 100, 5));
    private final JSpinner th = new JSpinner(new SpinnerNumberModel(40, 0, 100, 5));
    private final JSpinner vd = new JSpinner(new SpinnerNumberModel(20, 0, 100, 5));
    private final JComboBox<String> cach = new JComboBox<>(KtDto.CACH_TAO_DE.toArray(String[]::new));
    private final JLabel phanBo = new JLabel(" ");
    private final JLabel thongBao = new JLabel(" ");
    private KhoCau kho;

    DeThiDialog(Window cha, LichThi lich, List<HocPhan> dsHocPhan, DeThi cu, Consumer<Message> xong) {
        super(cha, (cu == null ? "Tạo đề thi - " : "Sửa đề thi - ") + lich.tenLichThi(), ModalityType.APPLICATION_MODAL);
        hocPhan = new JComboBox<>(dsHocPhan.toArray(HocPhan[]::new));
        if (cu != null) {
            for (HocPhan h : dsHocPhan) if (h.hocPhanId() == cu.hocPhanId()) hocPhan.setSelectedItem(h);
            soCau.setValue(cu.soCau());
            thoiLuong.setValue(cu.thoiLuongPhut());
            nb.setValue(cu.tiLeNhanBiet());
            th.setValue(cu.tiLeThongHieu());
            vd.setValue(cu.tiLeVanDung());
            cach.setSelectedItem(cu.cachTaoDe());
        }
        cach.setToolTipText("Random: mỗi thí sinh một đề ngẫu nhiên (ưu tiên). GV duyệt: một đề chung cho cả phòng (phương án phụ)");

        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        f.add(new JLabel("Học phần"));
        f.add(hocPhan);
        f.add(new JLabel("Số câu"));
        f.add(soCau);
        f.add(new JLabel("Thời lượng (phút)"));
        f.add(thoiLuong);
        f.add(new JLabel("Tỉ lệ Nhận biết (%)"));
        f.add(nb);
        f.add(new JLabel("Tỉ lệ Thông hiểu (%)"));
        f.add(th);
        f.add(new JLabel("Tỉ lệ Vận dụng (%)"));
        f.add(vd);
        f.add(new JLabel("Cách tạo đề"));
        f.add(cach);

        hocPhan.addActionListener(e -> napKho());
        for (JSpinner s : new JSpinner[]{soCau, nb, th, vd}) s.addChangeListener(e -> hienPhanBo());

        JButton luu = new JButton("Lưu");
        JButton dong = new JButton("Đóng");
        dong.addActionListener(e -> dispose());
        luu.addActionListener(e -> {
            HocPhan h = (HocPhan) hocPhan.getSelectedItem();
            DeThi d = new DeThi(cu == null ? null : cu.deThiId(), lich.lichThiId(), h == null ? 0 : h.hocPhanId(), null,
                    (String) cach.getSelectedItem(), so(soCau), so(thoiLuong), so(nb), so(th), so(vd), 0);
            Ui.goi(this, KtActions.DE_THI_LUU, d, res -> {
                xong.accept(res);
                dispose();
            }, s -> {
                thongBao.setForeground(Ui.DO);
                thongBao.setText("<html>" + s + "</html>");
            });
        });
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nut.add(luu);
        nut.add(dong);
        JPanel duoi = new JPanel(new GridLayout(0, 1, 4, 4));
        duoi.add(phanBo);
        duoi.add(thongBao);
        duoi.add(nut);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(f, BorderLayout.CENTER);
        p.add(duoi, BorderLayout.SOUTH);
        setContentPane(p);
        setSize(560, 430);
        setLocationRelativeTo(cha);
        napKho();
    }

    private static int so(JSpinner s) { return (Integer) s.getValue(); }

    private void napKho() {
        HocPhan h = (HocPhan) hocPhan.getSelectedItem();
        if (h == null) return;
        Ui.goi(this, KtActions.KHO_CAU, Map.of("hocPhanId", h.hocPhanId()), res -> {
            kho = res.dataAs(KhoCau.class);
            hienPhanBo();
        }, null);
    }

    /** Hiện số câu cần cho từng mức độ so với kho câu đã gửi của học phần. */
    private void hienPhanBo() {
        int tong = so(nb) + so(th) + so(vd);
        if (tong != 100) {
            phanBo.setForeground(Ui.DO);
            phanBo.setText("Tổng tỉ lệ đang là " + tong + "%, phải bằng 100%");
            return;
        }
        int[] can = KtDto.phanBo(so(soCau), so(nb), so(th), so(vd));
        if (kho == null) {
            phanBo.setText("Cần: NB " + can[0] + " / TH " + can[1] + " / VD " + can[2]);
            return;
        }
        boolean du = can[0] <= kho.nhanBiet() && can[1] <= kho.thongHieu() && can[2] <= kho.vanDung();
        phanBo.setForeground(du ? Ui.XANH : Ui.DO);
        phanBo.setText("Cần: NB " + can[0] + " / TH " + can[1] + " / VD " + can[2] + "   -   Kho đã gửi: NB "
                + kho.nhanBiet() + " / TH " + kho.thongHieu() + " / VD " + kho.vanDung() + (du ? "   (đủ)" : "   (KHÔNG ĐỦ)"));
    }
}