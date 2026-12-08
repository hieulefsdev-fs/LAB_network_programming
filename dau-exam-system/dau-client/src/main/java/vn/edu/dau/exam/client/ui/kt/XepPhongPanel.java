package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.ThiSinh;
import vn.edu.dau.exam.common.dto.ToChucDto.DanhSach;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Phòng Khảo thí - MOD-02-06: xếp thí sinh đủ điều kiện vào phòng thi, đánh số báo danh, in danh sách phòng. */
public class XepPhongPanel extends JPanel implements ManHinh {
    private final ChonLich lich = new ChonLich(this::napDanhSach);
    private final Bang<DanhSach> ds = new Bang<>(new String[]{"Học phần", "Trạng thái danh sách", "Đủ điều kiện", "Không đủ"},
            DanhSach::hocPhan, DanhSach::trangThai, DanhSach::soDu, DanhSach::soKhongDu);
    private final Bang<ThiSinh> ts = new Bang<>(new String[]{"SBD", "MSSV", "Họ tên", "Lớp", "Phòng", "Ca thi"},
            ThiSinh::soBaoDanh, ThiSinh::mssv, ThiSinh::hoTen, ThiSinh::lop, ThiSinh::phong, ThiSinh::ca);
    private final JTable bangDs = new JTable(ds);
    private final JTable bangTs = new JTable(ts);
    private final JLabel tieuDe = new JLabel(" ");

    public XepPhongPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Lịch thi:"));
        tren.add(lich);
        tren.add(Ui.nut("Xếp thí sinh vào phòng", this::xep));
        tren.add(Ui.nut("Hủy xếp phòng", this::huy));
        bangDs.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napThiSinh(); });
        Ui.rongCot(bangDs, 260, 260, 90, 90);
        Ui.rongCot(bangTs, 60, 100, 200, 70, 80, 180);
        JPanel duoi = new JPanel(new BorderLayout());
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(tieuDe);
        n2.add(Ui.nut("Xuất danh sách phòng .txt", this::xuatTxt));
        n2.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "thi-sinh", ts.tatCa())));
        duoi.add(n2, BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangTs), BorderLayout.CENTER);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangDs), duoi);
        tach.setResizeWeight(0.3);
        add(tren, BorderLayout.NORTH);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Chỉ sinh viên Đủ điều kiện trong danh sách chính thức của Phòng Đào tạo được xếp, chia lần lượt theo "
                + "sức chứa từng phòng của các ca thi."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() { lich.nap(this); }

    private void napDanhSach() {
        if (lich.chon() == null) return;
        int dong = bangDs.getSelectedRow();
        Ui.goi(this, KtActions.DANH_SACH_DS, Map.of("lichThiId", lich.chon().lichThiId()), r -> {
            ds.dat(Ui.ds(r, DanhSach.class));
            if (ds.getRowCount() > 0) bangDs.setRowSelectionInterval(Math.max(0, Math.min(dong, ds.getRowCount() - 1)),
                    Math.max(0, Math.min(dong, ds.getRowCount() - 1)));
            else ts.dat(List.of());
        }, null);
    }

    private void napThiSinh() {
        DanhSach d = ds.get(bangDs.getSelectedRow());
        if (d == null) return;
        Ui.goi(this, KtActions.THI_SINH_DS, Map.of("lichThiId", d.lichThiId(), "hocPhanId", d.hocPhanId()), r -> {
            ts.dat(Ui.ds(r, ThiSinh.class));
            tieuDe.setText(d.hocPhan() + ": " + ts.getRowCount() + " thí sinh đã xếp phòng");
        }, null);
    }

    private DanhSach chon() {
        DanhSach d = ds.get(bangDs.getSelectedRow());
        if (d == null) Ui.loi(this, "Chọn học phần ở bảng trên");
        return d;
    }

    private void xep() {
        DanhSach d = chon();
        if (d == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xếp " + d.soDu() + " thí sinh đủ điều kiện của " + d.hocPhan()
                + " vào các phòng thi?\nKết quả xếp cũ (nếu có) sẽ được thay.", "Xếp phòng thi", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.XEP_PHONG, Map.of("lichThiId", d.lichThiId(), "hocPhanId", d.hocPhanId()), r -> {
            Ui.thongBao(this, "Đã xếp " + r.getData().path("soThiSinh").asInt() + " thí sinh vào "
                    + r.getData().path("soPhong").asInt() + " phòng" + (r.getData().path("soPhongTrong").asInt() > 0
                    ? " (" + r.getData().path("soPhongTrong").asInt() + " phòng để trống)" : ""));
            napThiSinh();
        }, null);
    }

    private void huy() {
        DanhSach d = chon();
        if (d == null) return;
        if (JOptionPane.showConfirmDialog(this, "Hủy kết quả xếp phòng của " + d.hocPhan() + "?", "Hủy xếp phòng",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.XEP_PHONG_HUY, Map.of("lichThiId", d.lichThiId(), "hocPhanId", d.hocPhanId()), r -> napThiSinh(), null);
    }

    /** Danh sách thí sinh từng phòng để dán ở cửa phòng thi. */
    private void xuatTxt() {
        DanhSach d = ds.get(bangDs.getSelectedRow());
        if (d == null || ts.getRowCount() == 0) return;
        Path f = Ui.chonFileXuat(this, "danh-sach-phong-thi", "txt");
        if (f == null) return;
        StringBuilder sb = new StringBuilder();
        String phong = null;
        for (ThiSinh t : ts.tatCa()) {
            if (!t.phong().equals(phong)) {
                phong = t.phong();
                sb.append(sb.isEmpty() ? "" : "\n\n").append("TRƯỜNG ĐẠI HỌC KIẾN TRÚC ĐÀ NẴNG - PHÒNG KHẢO THÍ\n")
                        .append("DANH SÁCH THÍ SINH - ").append(lich.chon().tenLichThi()).append('\n')
                        .append("Học phần: ").append(d.hocPhan()).append("\nPhòng: ").append(phong).append("   Ca: ").append(t.ca()).append("\n\n");
            }
            sb.append(String.format("%-6s %-12s %-30s %-8s Ký tên: ..........%n", t.soBaoDanh(), t.mssv(), t.hoTen(), t.lop()));
        }
        try {
            Files.writeString(f, sb.toString());
            Ui.thongBao(this, "Đã xuất ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            Ui.loi(this, "Không xuất được: " + e.getMessage());
        }
    }
}