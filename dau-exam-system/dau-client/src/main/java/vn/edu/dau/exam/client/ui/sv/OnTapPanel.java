package vn.edu.dau.exam.client.ui.sv;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.LamBaiDialog;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.KetQuaDto.XemBai;
import vn.edu.dau.exam.common.dto.ThiDto.CauThi;
import vn.edu.dau.exam.common.dto.ThiDto.DeOn;
import vn.edu.dau.exam.common.dto.ThiDto.HocPhanOn;
import vn.edu.dau.exam.common.dto.ThiDto.LuotOn;
import vn.edu.dau.exam.common.dto.ThiDto.NopOn;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

/** Sinh viên - MOD-06: tạo đề ôn tập 60 câu, làm, chấm ngay và xem đáp án đúng (không tính vào điểm thi). */
public class OnTapPanel extends JPanel implements ManHinh {
    private final JComboBox<HocPhanOn> hocPhan = new JComboBox<>();
    private final Bang<LuotOn> model = new Bang<>(new String[]{"Học phần", "Số câu", "Số câu đúng", "Bắt đầu", "Nộp lúc"},
            LuotOn::hocPhan, LuotOn::soCau, l -> l.ketThuc() == null ? "Chưa nộp" : l.soCauDung() + "/" + l.soCau(),
            l -> Ui.tg(l.batDau()), l -> Ui.tg(l.ketThuc()));
    private final JTable bang = new JTable(model);

    public OnTapPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Học phần:"));
        tren.add(hocPhan);
        tren.add(Ui.nut("Tạo đề ôn tập", this::tao));
        tren.add(Ui.nut("Xem lại / làm tiếp", this::xem));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        Ui.rongCot(bang, 250, 70, 100, 150, 150);
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) xem(); }
        });
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Đề ôn gồm tối đa 60 câu ngẫu nhiên từ ngân hàng của mọi giảng viên dạy học phần (thiếu thì lấy hết). "
                + "Kết quả không tính vào điểm thi."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, ThiActions.ON_HOC_PHAN, null, r -> {
            HocPhanOn cu = (HocPhanOn) hocPhan.getSelectedItem();
            hocPhan.removeAllItems();
            for (HocPhanOn h : Ui.ds(r, HocPhanOn.class)) {
                hocPhan.addItem(h);
                if (cu != null && cu.hocPhanId() == h.hocPhanId()) hocPhan.setSelectedItem(h);
            }
        }, null);
        Ui.goi(this, ThiActions.ON_LICH_SU, null, r -> model.dat(Ui.ds(r, LuotOn.class)), null);
    }

    private void tao() {
        HocPhanOn h = (HocPhanOn) hocPhan.getSelectedItem();
        if (h == null) return;
        Ui.goi(this, ThiActions.ON_TAO, Map.of("hocPhanId", h.hocPhanId()), r -> {
            DeOn d = r.dataAs(DeOn.class);
            lam(d.luotId(), d.hocPhan(), d.cau());
            taiLai();
        }, null);
    }

    private void lam(int luotId, String hp, List<CauThi> cau) {
        LamBaiDialog dl = new LamBaiDialog(SwingUtilities.getWindowAncestor(this), "Ôn tập " + hp,
                "Ôn tập " + hp + "  |  " + cau.size() + " câu", cau, LamBaiDialog.CheDo.ON_TAP, ThiActions.ANH);
        dl.setKhiNop(() -> Ui.goi(dl, ThiActions.ON_NOP, new NopOn(luotId, dl.dapAn()), r -> {
            dl.dispose();
            hienKetQua(r.dataAs(XemBai.class));
            taiLai();
        }, null));
        dl.setVisible(true);
    }

    private void hienKetQua(XemBai x) {
        LamBaiDialog.xem(this, "Kết quả ôn tập " + x.hocPhan(), x.hocPhan() + "  |  Đúng " + x.soCauDung() + "/" + x.cau().size()
                + " câu  |  Điểm tham khảo " + Ui.diem(x.diem()), x.cau(), ThiActions.ANH);
    }

    private void xem() {
        LuotOn l = model.get(bang.getSelectedRow());
        if (l == null) {
            Ui.loi(this, "Chọn lượt ôn tập");
            return;
        }
        Ui.goi(this, ThiActions.ON_XEM, Map.of("luotId", l.luotId()), r -> {
            XemBai x = r.dataAs(XemBai.class);
            if (x.diem() == null) lam(l.luotId(), x.hocPhan(), x.cau());
            else hienKetQua(x);
        }, null);
    }
}