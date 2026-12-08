package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.function.Consumer;

/** MOD-02-02: tạo / sửa lịch thi (học kỳ, tên, loại, khoảng thời gian thi). */
class LichThiDialog extends JDialog {
    private final JComboBox<HocKy> hocKy;
    private final JTextField ten = new JTextField(30);
    private final JComboBox<String> loai = new JComboBox<>(KtDto.LOAI_LICH.toArray(String[]::new));
    private final JSpinner tuNgay;
    private final JSpinner denNgay;
    private final JLabel thongBao = new JLabel(" ");

    LichThiDialog(Window cha, List<HocKy> dsHocKy, LichThi cu, Consumer<Message> xong) {
        super(cha, cu == null ? "Tạo lịch thi" : "Sửa lịch thi", ModalityType.APPLICATION_MODAL);
        hocKy = new JComboBox<>(dsHocKy.toArray(HocKy[]::new));
        tuNgay = NgayChon.tao(cu == null ? null : cu.tuNgay());
        denNgay = NgayChon.tao(cu == null ? null : cu.denNgay());
        if (cu != null) {
            for (HocKy h : dsHocKy) if (h.hocKyId() == cu.hocKyId()) hocKy.setSelectedItem(h);
            ten.setText(cu.tenLichThi());
            loai.setSelectedItem(cu.loai());
        } else {
            loai.setSelectedItem("Cuối kỳ");
        }

        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        f.add(new JLabel("Học kỳ"));
        f.add(hocKy);
        f.add(new JLabel("Tên lịch thi"));
        f.add(ten);
        f.add(new JLabel("Loại"));
        f.add(loai);
        f.add(new JLabel("Từ ngày"));
        f.add(tuNgay);
        f.add(new JLabel("Đến ngày"));
        f.add(denNgay);

        JButton luu = new JButton("Lưu");
        JButton dong = new JButton("Đóng");
        dong.addActionListener(e -> dispose());
        luu.addActionListener(e -> {
            HocKy hk = (HocKy) hocKy.getSelectedItem();
            LichThi l = new LichThi(cu == null ? null : cu.lichThiId(), hk == null ? 0 : hk.hocKyId(), null,
                    ten.getText(), (String) loai.getSelectedItem(), NgayChon.lay(tuNgay), NgayChon.lay(denNgay), null, 0);
            Ui.goi(this, KtActions.LICH_THI_LUU, l, res -> {
                xong.accept(res);
                dispose();
            }, s -> {
                thongBao.setForeground(Ui.DO);
                thongBao.setText(s);
            });
        });
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nut.add(luu);
        nut.add(dong);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(thongBao, BorderLayout.CENTER);
        duoi.add(nut, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(f, BorderLayout.CENTER);
        p.add(duoi, BorderLayout.SOUTH);
        setContentPane(p);
        pack();
        setLocationRelativeTo(cha);
    }
}