package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.ToChucDto.DanhSach;
import vn.edu.dau.exam.common.dto.ToChucDto.SinhVienDs;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;

/** Phòng Khảo thí - MOD-02-05: gửi danh sách sinh viên đăng ký sang Phòng Đào tạo, theo dõi kết quả xét. */
public class DanhSachPanel extends JPanel implements ManHinh {
    private final JComboBox<LichThi> lich = new JComboBox<>();
    private final Bang<DanhSach> model = new Bang<>(new String[]{"Học phần", "SV đăng ký", "Trạng thái", "Đủ", "Không đủ",
            "Xác nhận bởi"}, DanhSach::hocPhan, DanhSach::soDangKy, DanhSach::trangThai, DanhSach::soDu,
            DanhSach::soKhongDu, d -> d.nguoiXacNhan() == null ? "" : d.nguoiXacNhan());
    private final JTable bang = new JTable(model);
    private boolean dangNap;

    public DanhSachPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Lịch thi:"));
        tren.add(lich);
        tren.add(nut("Gửi Phòng Đào tạo", this::gui));
        tren.add(nut("Xem sinh viên", this::xemSinhVien));
        tren.add(nut("Xuất .json", () -> Ui.xuatJson(this, "danh-sach-thi", model.tatCa())));
        lich.addActionListener(e -> { if (!dangNap) nap(); });
        int[] rong = {220, 80, 230, 50, 70, 160};
        for (int i = 0; i < rong.length; i++) bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) xemSinhVien(); }
        });
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Mỗi học phần có đề thi trong lịch thi là một danh sách thi. Phòng Đào tạo xét điều kiện rồi gửi lại "
                + "danh sách chính thức."), BorderLayout.SOUTH);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override
    public void taiLai() {
        LichThi dangChon = (LichThi) lich.getSelectedItem();
        Ui.goi(this, KtActions.LICH_THI_DS, null, r -> {
            dangNap = true;
            lich.removeAllItems();
            for (LichThi l : Ui.ds(r, LichThi.class)) {
                lich.addItem(l);
                if (dangChon != null && l.lichThiId().equals(dangChon.lichThiId())) lich.setSelectedItem(l);
            }
            dangNap = false;
            nap();
        }, null);
    }

    private void nap() {
        LichThi l = (LichThi) lich.getSelectedItem();
        if (l == null) return;
        Ui.goi(this, KtActions.DANH_SACH_DS, Map.of("lichThiId", l.lichThiId()), r -> model.dat(Ui.ds(r, DanhSach.class)), null);
    }

    private void gui() {
        DanhSach d = model.get(bang.getSelectedRow());
        if (d == null) {
            Ui.loi(this, "Chọn học phần trong bảng");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Gửi danh sách " + d.soDangKy() + " sinh viên học phần " + d.hocPhan()
                + " sang Phòng Đào tạo để xét điều kiện dự thi?", "Gửi danh sách thi", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.DANH_SACH_GUI, Map.of("lichThiId", d.lichThiId(), "hocPhanId", d.hocPhanId()), r -> {
            Ui.thongBao(this, r.getMessage());
            nap();
        }, null);
    }

    private void xemSinhVien() {
        DanhSach d = model.get(bang.getSelectedRow());
        if (d == null) return;
        Ui.goi(this, KtActions.DANH_SACH_SV, Map.of("lichThiId", d.lichThiId(), "hocPhanId", d.hocPhanId()), r -> {
            Bang<SinhVienDs> m = new Bang<>(new String[]{"MSSV", "Họ tên", "Lớp", "Học phí", "Vắng", "Điểm QT", "Kết quả xét",
                    "Lý do"}, SinhVienDs::mssv, SinhVienDs::hoTen, SinhVienDs::lop,
                    s -> s.daNopHocPhi() ? "Đã nộp" : "Chưa nộp", s -> s.soBuoiVang() + "/" + s.tongSoBuoi(),
                    SinhVienDs::diemQuaTrinh, s -> s.ketQua() == null ? "Chưa xét" : s.ketQua(),
                    s -> s.lyDo() == null ? "" : s.lyDo());
            m.dat(Ui.ds(r, SinhVienDs.class));
            JTable t = new JTable(m);
            JPanel p = new JPanel(new BorderLayout());
            p.add(new JScrollPane(t), BorderLayout.CENTER);
            JPanel n = new JPanel(new FlowLayout(FlowLayout.LEFT));
            n.add(nut("Xuất .json", () -> Ui.xuatJson(p, "sinh-vien-du-thi", m.tatCa())));
            p.add(n, BorderLayout.SOUTH);
            JDialog dl = new JDialog(SwingUtilities.getWindowAncestor(this), "Sinh viên - " + d.hocPhan() + " ("
                    + m.getRowCount() + ")", Dialog.ModalityType.MODELESS);
            dl.add(p);
            dl.setSize(900, 420);
            dl.setLocationRelativeTo(this);
            dl.setVisible(true);
        }, null);
    }
}