package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.NganHangGv;
import vn.edu.dau.exam.common.dto.KtDto.NganHangTk;
import vn.edu.dau.exam.common.dto.KtDto.YeuCauBoSung;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.stream.Collectors;

/** Phòng Khảo thí - MOD-02-01: tiếp nhận ngân hàng câu hỏi, yêu cầu giảng viên bổ sung. */
public class TiepNhanPanel extends JPanel implements ManHinh {
    private final Bang<NganHangTk> hocPhan = new Bang<>(new String[]{"Học phần", "Tên học phần", "Số GV",
            "Câu đã gửi", "Nhận biết", "Thông hiểu", "Vận dụng", "GV đang soạn", "Gửi lần cuối"},
            NganHangTk::kyHieu, NganHangTk::ten, NganHangTk::soGiangVien, NganHangTk::soCauDaGui, NganHangTk::nhanBiet,
            NganHangTk::thongHieu, NganHangTk::vanDung, NganHangTk::soCauNhap, t -> gio(t.lanGuiCuoi()));
    private final Bang<NganHangGv> giangVien = new Bang<>(new String[]{"Giảng viên", "Trạng thái", "Câu đã gửi",
            "Câu nháp", "Chỉ tiêu năm nay", "Thời điểm gửi"},
            NganHangGv::giangVien, NganHangGv::trangThai, NganHangGv::soCauDaGui, NganHangGv::soCauNhap,
            NganHangGv::chiTieu, g -> gio(g.thoiDiemGui()));
    private final JTable bangHp = new JTable(hocPhan);
    private final JTable bangGv = new JTable(giangVien);
    private final JLabel tieuDeGv = new JLabel("Chọn một học phần để xem ngân hàng của từng giảng viên");

    public TiepNhanPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bangHp.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napGiangVien(); });
        bangHp.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) xemCauHoi(); }
        });

        JPanel tren = new JPanel(new BorderLayout(4, 4));
        tren.add(new JLabel("Câu hỏi giảng viên đã gửi theo học phần (nháy đúp để xem câu hỏi):"), BorderLayout.NORTH);
        tren.add(new JScrollPane(bangHp), BorderLayout.CENTER);
        JPanel duoi = new JPanel(new BorderLayout(4, 4));
        duoi.add(tieuDeGv, BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangGv), BorderLayout.CENTER);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tren, duoi);
        tach.setResizeWeight(0.55);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nut.add(nut("Tải lại", this::taiLai));
        nut.add(nut("Xem câu hỏi đã gửi", this::xemCauHoi));
        nut.add(nut("Yêu cầu giảng viên bổ sung...", this::yeuCauBoSung));
        nut.add(nut("Xuất .json", () -> Ui.xuatJson(this, "tiep-nhan-ngan-hang", hocPhan.tatCa())));
        add(tach, BorderLayout.CENTER);
        add(nut, BorderLayout.SOUTH);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    static String gio(String iso) { return iso == null ? "" : iso.replace('T', ' ').substring(0, Math.min(16, iso.length())); }

    @Override
    public void taiLai() {
        Ui.goi(this, KtActions.NGAN_HANG_TK, null, res -> {
            hocPhan.dat(Ui.ds(res, NganHangTk.class));
            giangVien.dat(java.util.List.of());
        }, null);
    }

    private void napGiangVien() {
        NganHangTk h = hocPhan.get(bangHp.getSelectedRow());
        if (h == null) return;
        tieuDeGv.setText("Ngân hàng của từng giảng viên - " + h.kyHieu() + " " + h.ten() + ":");
        Ui.goi(this, KtActions.NGAN_HANG_GV, Map.of("hocPhanId", h.hocPhanId()),
                res -> giangVien.dat(Ui.ds(res, NganHangGv.class)), null);
    }

    /** Phòng Khảo thí chỉ xem câu hỏi đã gửi (đã khóa), không sửa. */
    private void xemCauHoi() {
        NganHangTk h = hocPhan.get(bangHp.getSelectedRow());
        if (h == null) {
            Ui.loi(this, "Chọn học phần trong bảng trên");
            return;
        }
        Ui.goi(this, KtActions.CAU_HOI_DS, Map.of("hocPhanId", h.hocPhanId()), res -> {
            Bang<CauHoi> m = new Bang<>(new String[]{"Mã", "Chương", "Mức độ", "Loại", "Nội dung", "Đáp án", "Năm"},
                    CauHoi::cauHoiId, CauHoi::soChuong, CauHoi::mucDo, CauHoi::loaiCauHoi, CauHoi::noiDung,
                    TiepNhanPanel::dapAn, CauHoi::namBoSung);
            m.dat(Ui.ds(res, CauHoi.class));
            JTable t = new JTable(m);
            int[] rong = {45, 55, 80, 95, 520, 70, 50};
            for (int i = 0; i < rong.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
            t.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) chiTiet(m.get(t.getSelectedRow())); }
            });
            JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Câu hỏi đã gửi - " + h.kyHieu()
                    + " (" + m.getRowCount() + " câu, chỉ xem)", Dialog.ModalityType.MODELESS);
            d.add(new JScrollPane(t));
            d.setSize(1000, 560);
            d.setLocationRelativeTo(this);
            d.setVisible(true);
        }, null);
    }

    private static String dapAn(CauHoi q) {
        if ("Điền khuyết".equals(q.loaiCauHoi()) && !q.phuongAn().isEmpty()) return q.phuongAn().get(0).noiDung();
        return q.phuongAn().stream().filter(PhuongAn::laDapAnDung).map(PhuongAn::kyHieu).collect(Collectors.joining(","));
    }

    private void chiTiet(CauHoi q) {
        if (q == null) return;
        StringBuilder sb = new StringBuilder(q.noiDung()).append("\n\n");
        for (PhuongAn p : q.phuongAn()) {
            sb.append(p.laDapAnDung() ? "[x] " : "[ ] ").append(p.kyHieu()).append(". ").append(p.noiDung()).append('\n');
        }
        JTextArea ta = new JTextArea(sb.toString(), 10, 60);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Câu " + q.cauHoiId() + " - " + q.mucDo(),
                JOptionPane.PLAIN_MESSAGE);
    }

    /** MOD-02-01 bước 3: ngân hàng chưa đủ thì gửi yêu cầu bổ sung cho giảng viên (DF-02). */
    private void yeuCauBoSung() {
        NganHangGv g = giangVien.get(bangGv.getSelectedRow());
        if (g == null) {
            Ui.loi(this, "Chọn giảng viên trong bảng dưới");
            return;
        }
        JSpinner soCau = new JSpinner(new SpinnerNumberModel(10, 1, 500, 1));
        JTextField ghiChu = new JTextField("Thiếu câu mức Vận dụng", 30);
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel("Gửi yêu cầu bổ sung tới giảng viên " + g.giangVien()));
        p.add(new JLabel("Số câu cần bổ sung:"));
        p.add(soCau);
        p.add(new JLabel("Ghi chú:"));
        p.add(ghiChu);
        if (JOptionPane.showConfirmDialog(this, p, "Yêu cầu bổ sung câu hỏi", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        Ui.goi(this, KtActions.YEU_CAU_BO_SUNG, new YeuCauBoSung(g.nganHangId(), (Integer) soCau.getValue(), ghiChu.getText()),
                res -> Ui.thongBao(this, res.getMessage()), null);
    }
}