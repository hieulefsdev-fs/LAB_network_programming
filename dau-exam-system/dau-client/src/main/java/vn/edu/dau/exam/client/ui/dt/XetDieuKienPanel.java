package vn.edu.dau.exam.client.ui.dt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.DtActions;
import vn.edu.dau.exam.common.dto.ToChucDto.DanhSach;
import vn.edu.dau.exam.common.dto.ToChucDto.SinhVienDs;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Phòng Đào tạo - MOD-04-01 xét điều kiện hàng loạt, MOD-04-02 ngoại lệ, MOD-04-03 xác nhận, in và gửi. */
public class XetDieuKienPanel extends JPanel implements ManHinh {
    private static final Color NEN_NGOAI_LE = new Color(0xFFF8E1);

    private final Bang<DanhSach> danhSach = new Bang<>(new String[]{"Lịch thi", "Học phần", "SV", "Trạng thái", "Đủ",
            "Không đủ", "Xác nhận bởi"}, DanhSach::lichThi, DanhSach::hocPhan, DanhSach::soDangKy, DanhSach::trangThai,
            DanhSach::soDu, DanhSach::soKhongDu, d -> d.nguoiXacNhan() == null ? "" : d.nguoiXacNhan());
    private final Bang<SinhVienDs> sinhVien = new Bang<>(new String[]{"MSSV", "Họ tên", "Lớp", "Học phí", "Vắng", "Điểm QT",
            "Kết quả", "Lý do không đủ", "Ngoại lệ"}, SinhVienDs::mssv, SinhVienDs::hoTen, SinhVienDs::lop,
            s -> s.daNopHocPhi() ? "Đã nộp" : "Chưa nộp", s -> s.soBuoiVang() + "/" + s.tongSoBuoi(),
            SinhVienDs::diemQuaTrinh, s -> s.ketQua() == null ? "Chưa xét" : s.ketQua(),
            s -> s.lyDo() == null ? "" : s.lyDo(), s -> s.ngoaiLe() ? "Có: " + s.ghiChu() : "");
    private final JTable bangDs = new JTable(danhSach);
    private final JTable bangSv = new JTable(sinhVien);
    private final JComboBox<String> loc = new JComboBox<>(new String[]{"Tất cả", "Đủ", "Không đủ"});
    private final JLabel tieuDe = new JLabel("Chọn một danh sách thi ở bảng trên");
    private List<SinhVienDs> tatCa = List.of();

    public XetDieuKienPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bangDs.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napSinhVien(); });
        int[] rong = {200, 200, 40, 210, 40, 70, 140};
        for (int i = 0; i < rong.length; i++) bangDs.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        int[] rong2 = {90, 150, 60, 70, 50, 60, 70, 260, 220};
        for (int i = 0; i < rong2.length; i++) bangSv.getColumnModel().getColumn(i).setPreferredWidth(rong2[i]);
        bangSv.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                SinhVienDs s = sinhVien.get(r);
                if (!sel && s != null) {
                    comp.setBackground(s.ngoaiLe() ? NEN_NGOAI_LE : "Không đủ".equals(s.ketQua()) ? Ui.NEN_LOI : t.getBackground());
                }
                return comp;
            }
        });
        loc.addActionListener(e -> locSinhVien());

        JPanel tren = new JPanel(new BorderLayout(4, 4));
        JPanel n1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n1.add(new JLabel("Danh sách thi Phòng Khảo thí gửi:"));
        n1.add(nut("Tải lại", this::taiLai));
        n1.add(nut("Xét điều kiện hàng loạt", this::xet));
        n1.add(nut("Xác nhận và gửi Phòng Khảo thí", this::xacNhan));
        n1.add(nut("Xuất .json", () -> Ui.xuatJson(this, "xet-dieu-kien", tatCa)));
        tren.add(n1, BorderLayout.NORTH);
        tren.add(new JScrollPane(bangDs), BorderLayout.CENTER);

        JPanel duoi = new JPanel(new BorderLayout(4, 4));
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(tieuDe);
        n2.add(new JLabel("  Lọc:"));
        n2.add(loc);
        n2.add(nut("Điều chỉnh ngoại lệ...", this::ngoaiLe));
        n2.add(nut("In danh sách", this::inDanhSach));
        n2.add(nut("Xuất bản in .txt", this::xuatTxt));
        duoi.add(n2, BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangSv), BorderLayout.CENTER);

        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tren, duoi);
        tach.setResizeWeight(0.35);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Không đủ điều kiện: chưa nộp học phí, vắng quá 20% số buổi, hoặc điểm quá trình dưới 4. "
                + "Nền đỏ: không đủ. Nền vàng: điều chỉnh ngoại lệ."), BorderLayout.SOUTH);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    @Override
    public void taiLai() {
        DanhSach dangChon = danhSach.get(bangDs.getSelectedRow());
        Ui.goi(this, DtActions.DANH_SACH_DS, null, r -> {
            List<DanhSach> ds = Ui.ds(r, DanhSach.class);
            danhSach.dat(ds);
            for (int i = 0; i < ds.size(); i++) {
                if (dangChon != null && ds.get(i).danhSachId().equals(dangChon.danhSachId())) bangDs.setRowSelectionInterval(i, i);
            }
            if (bangDs.getSelectedRow() < 0 && !ds.isEmpty()) bangDs.setRowSelectionInterval(0, 0);
            if (ds.isEmpty()) sinhVien.dat(List.of());
        }, null);
    }

    private DanhSach chon() {
        DanhSach d = danhSach.get(bangDs.getSelectedRow());
        if (d == null) Ui.loi(this, "Chọn danh sách thi ở bảng trên");
        return d;
    }

    private void napSinhVien() {
        DanhSach d = danhSach.get(bangDs.getSelectedRow());
        if (d == null) return;
        tieuDe.setText(d.hocPhan() + " - " + d.trangThai());
        Ui.goi(this, DtActions.SINH_VIEN, Map.of("danhSachId", d.danhSachId()), r -> {
            tatCa = Ui.ds(r, SinhVienDs.class);
            locSinhVien();
        }, null);
    }

    private void locSinhVien() {
        String l = (String) loc.getSelectedItem();
        sinhVien.dat("Tất cả".equals(l) ? tatCa : tatCa.stream().filter(s -> l.equals(s.ketQua())).toList());
    }

    /** MOD-04-01: một nút duyệt toàn bộ danh sách, không xét từng sinh viên thủ công. */
    private void xet() {
        DanhSach d = chon();
        if (d == null) return;
        Ui.goi(this, DtActions.XET, Map.of("danhSachId", d.danhSachId()), r -> {
            Ui.thongBao(this, "Đã xét " + d.hocPhan() + ": " + r.getData().path("soDu").asInt() + " đủ, "
                    + r.getData().path("soKhongDu").asInt() + " không đủ điều kiện");
            taiLai();
        }, null);
    }

    /** MOD-04-02: đổi kết quả một sinh viên, bắt buộc ghi lý do. */
    private void ngoaiLe() {
        SinhVienDs s = sinhVien.get(bangSv.getSelectedRow());
        if (s == null || s.xetId() == null) {
            Ui.loi(this, "Chọn sinh viên đã được xét ở bảng dưới");
            return;
        }
        JComboBox<String> kq = new JComboBox<>(new String[]{"Đủ", "Không đủ"});
        kq.setSelectedItem("Đủ".equals(s.ketQua()) ? "Không đủ" : "Đủ");
        JTextField ghiChu = new JTextField(s.ghiChu() == null ? "" : s.ghiChu(), 32);
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel(s.mssv() + " - " + s.hoTen() + " (hiện tại: " + s.ketQua() + ")"));
        p.add(new JLabel("Kết quả mới:"));
        p.add(kq);
        p.add(new JLabel("Lý do điều chỉnh (bắt buộc), ví dụ: đã nộp bổ sung học phí:"));
        p.add(ghiChu);
        if (JOptionPane.showConfirmDialog(this, p, "Điều chỉnh ngoại lệ", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Ui.goi(this, DtActions.NGOAI_LE, Map.of("xetId", s.xetId(), "ketQua", kq.getSelectedItem(), "ghiChu", ghiChu.getText()),
                r -> taiLai(), null);
    }

    /** MOD-04-03: xác nhận và gửi danh sách chính thức cho Phòng Khảo thí (DF-04). */
    private void xacNhan() {
        DanhSach d = chon();
        if (d == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xác nhận danh sách " + d.hocPhan() + " (" + d.soDu() + " đủ, "
                + d.soKhongDu() + " không đủ) và gửi Phòng Khảo thí?\nSau khi xác nhận không xét lại hay điều chỉnh được.",
                "Xác nhận danh sách thi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, DtActions.XAC_NHAN, Map.of("danhSachId", d.danhSachId()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }

    private void inDanhSach() {
        try {
            bangSv.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat("Danh sách xét điều kiện dự thi - "
                    + tieuDe.getText()), new java.text.MessageFormat("Trang {0}"));
        } catch (Exception e) {
            Ui.loi(this, "Không in được: " + e.getMessage());
        }
    }

    /** Bản in danh sách đủ / không đủ điều kiện dạng văn bản. */
    private void xuatTxt() {
        DanhSach d = danhSach.get(bangDs.getSelectedRow());
        if (d == null || tatCa.isEmpty()) return;
        Path f = Ui.chonFileXuat(this, "danh-sach-du-dieu-kien", "txt");
        if (f == null) return;
        StringBuilder sb = new StringBuilder("TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG - PHÒNG ĐÀO TẠO\n\n")
                .append("DANH SÁCH SINH VIÊN ĐỦ ĐIỀU KIỆN DỰ THI\n")
                .append("Học phần: ").append(d.hocPhan()).append("\nLịch thi: ").append(d.lichThi()).append("\n\n");
        int stt = 0;
        for (SinhVienDs s : tatCa) {
            if ("Đủ".equals(s.ketQua())) {
                sb.append(String.format("%3d. %-12s %-30s %s%n", ++stt, s.mssv(), s.hoTen(), s.lop()));
            }
        }
        sb.append("\nSINH VIÊN KHÔNG ĐỦ ĐIỀU KIỆN\n\n");
        stt = 0;
        for (SinhVienDs s : tatCa) {
            if ("Không đủ".equals(s.ketQua())) {
                sb.append(String.format("%3d. %-12s %-30s %s%n", ++stt, s.mssv(), s.hoTen(), s.lyDo()));
            }
        }
        sb.append("\nNgười xác nhận: ").append(d.nguoiXacNhan() == null ? "(chưa xác nhận)" : d.nguoiXacNhan()).append('\n');
        try {
            Files.writeString(f, sb.toString());
            Ui.thongBao(this, "Đã xuất ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            Ui.loi(this, "Không xuất được: " + e.getMessage());
        }
    }
}