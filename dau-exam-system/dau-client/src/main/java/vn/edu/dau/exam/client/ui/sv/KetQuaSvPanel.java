package vn.edu.dau.exam.client.ui.sv;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.ThiDto.GuiPhucKhao;
import vn.edu.dau.exam.common.dto.ThiDto.KetQuaSv;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Sinh viên - MOD-05-07: xem điểm đã công bố (không xem lại bài làm), gửi đơn phúc khảo. */
public class KetQuaSvPanel extends JPanel implements ManHinh {
    private final Bang<KetQuaSv> model = new Bang<>(new String[]{"Học phần", "Kỳ thi", "Điểm thi", "Ghi chú", "Công bố lúc",
            "Phúc khảo", "Trả lời phúc khảo"}, KetQuaSv::hocPhan, KetQuaSv::lichThi,
            k -> k.diemThi() == null ? "Hủy kết quả" : Ui.diem(k.diemThi()), KetQuaSv::ghiChu, k -> Ui.tg(k.capNhat()),
            k -> k.phucKhao() == null ? "" : k.phucKhao(), k -> k.phanHoi() == null ? "" : k.phanHoi());
    private final JTable bang = new JTable(model);

    public KetQuaSvPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Gửi đơn phúc khảo...", this::phucKhao));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "ket-qua-thi", model.tatCa())));
        Ui.rongCot(bang, 190, 170, 70, 170, 140, 80, 330);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Chỉ hiện điểm đã được Phòng Đào tạo công bố. Muốn xem lại bài làm phải gửi đơn phúc khảo."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, ThiActions.KET_QUA, null, r -> model.dat(Ui.ds(r, KetQuaSv.class)), null);
    }

    private void phucKhao() {
        KetQuaSv k = model.get(bang.getSelectedRow());
        if (k == null) {
            Ui.loi(this, "Chọn học phần muốn phúc khảo");
            return;
        }
        JTextArea lyDo = new JTextArea(5, 40);
        lyDo.setLineWrap(true);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JLabel("Đơn phúc khảo " + k.hocPhan() + " (điểm " + (k.diemThi() == null ? "hủy" : Ui.diem(k.diemThi()))
                + "). Lý do:"), BorderLayout.NORTH);
        p.add(new JScrollPane(lyDo), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, p, "Gửi đơn phúc khảo", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Ui.goi(this, ThiActions.PHUC_KHAO, new GuiPhucKhao(k.baiLamId(), lyDo.getText()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }
}