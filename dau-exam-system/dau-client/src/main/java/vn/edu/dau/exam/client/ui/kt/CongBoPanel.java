package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.LamBaiDialog;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.action.NhActions;
import vn.edu.dau.exam.common.dto.KetQuaDto.BaiLamKq;
import vn.edu.dau.exam.common.dto.KetQuaDto.CaKetQua;
import vn.edu.dau.exam.common.dto.KetQuaDto.DonPhucKhao;
import vn.edu.dau.exam.common.dto.KetQuaDto.XemBai;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyPhucKhao;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;

/** Phòng Khảo thí - MOD-02-07 công bố lịch thi, MOD-02-08 gửi điểm và biên bản về Phòng Đào tạo, xử lý đơn phúc khảo. */
public class CongBoPanel extends JPanel implements ManHinh {
    private final ChonLich lich = new ChonLich(this::napCa);
    private final JLabel trangThai = new JLabel(" ");
    private final Bang<CaKetQua> ca = new Bang<>(new String[]{"Học phần", "Ngày", "Giờ", "Thí sinh", "Đã kết thúc", "Đang làm",
            "Biên bản", "Đã gửi Đào tạo lúc"}, CaKetQua::hocPhan, c -> NgayChon.hien(c.ngay()),
            c -> NgayChon.hienGio(c.gioBatDau()) + "-" + NgayChon.hienGio(c.gioKetThuc()), CaKetQua::soThiSinh,
            CaKetQua::soDaKetThuc, CaKetQua::soDangLam, CaKetQua::soBienBan, c -> Ui.tg(c.thoiDiemGuiDiem()));
    private final Bang<BaiLamKq> bai = new Bang<>(new String[]{"SBD", "MSSV", "Họ tên", "Phòng", "Kết thúc", "Điểm", "Vi phạm",
            "Gửi điểm lúc"}, BaiLamKq::soBaoDanh, BaiLamKq::mssv, BaiLamKq::hoTen, BaiLamKq::phong, BaiLamKq::cachKetThuc,
            b -> Ui.diem(b.diem()), b -> b.viPham() == null ? "" : b.viPham(), b -> Ui.tg(b.guiDiem()));
    private final Bang<DonPhucKhao> don = new Bang<>(new String[]{"MSSV", "Họ tên", "Học phần", "Điểm", "Lý do", "Gửi lúc",
            "Trạng thái", "Trả lời"}, DonPhucKhao::mssv, DonPhucKhao::hoTen, DonPhucKhao::hocPhan, d -> Ui.diem(d.diem()),
            DonPhucKhao::lyDo, d -> Ui.tg(d.thoiDiemGui()), DonPhucKhao::trangThai, d -> d.phanHoi() == null ? "" : d.phanHoi());
    private final JTable bangCa = new JTable(ca);
    private final JTable bangDon = new JTable(don);

    public CongBoPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(new JLabel("Lịch thi:"));
        tren.add(lich);
        tren.add(Ui.nut("Công bố lịch thi", this::congBo));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(trangThai);

        JPanel tab1 = new JPanel(new BorderLayout(4, 4));
        JPanel n1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n1.add(Ui.nut("Gửi điểm và biên bản về Phòng Đào tạo", this::guiDiem));
        n1.add(Ui.nut("Xuất bảng điểm .json", () -> Ui.xuatJson(this, "bang-diem", bai.tatCa())));
        tab1.add(n1, BorderLayout.NORTH);
        bangCa.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) napBai(); });
        Ui.rongCot(bangCa, 200, 90, 100, 70, 90, 80, 70, 150);
        JTable bangBai = new JTable(bai);
        Ui.rongCot(bangBai, 60, 100, 180, 70, 90, 60, 220, 150);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bangCa), new JScrollPane(bangBai));
        tach.setResizeWeight(0.35);
        tab1.add(tach, BorderLayout.CENTER);

        JPanel tab2 = new JPanel(new BorderLayout(4, 4));
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(Ui.nut("Tải lại", this::napDon));
        n2.add(Ui.nut("Xem bài làm", this::xemBai));
        n2.add(Ui.nut("Trả lời đơn...", this::traLoi));
        tab2.add(n2, BorderLayout.NORTH);
        Ui.rongCot(bangDon, 90, 150, 170, 50, 220, 140, 80, 260);
        tab2.add(new JScrollPane(bangDon), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ca thi và điểm", tab1);
        tabs.addTab("Đơn phúc khảo", tab2);
        add(tren, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(new JLabel("Công bố khi mọi phòng đã xếp thí sinh có cán bộ coi thi được xác nhận. Gửi điểm khi mọi bài làm của ca "
                + "đã kết thúc."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        lich.nap(this);
        napDon();
    }

    private void napCa() {
        if (lich.chon() == null) return;
        int dong = bangCa.getSelectedRow();
        Ui.goi(this, KtActions.CA_KET_QUA_DS, Map.of("lichThiId", lich.chon().lichThiId()), r -> {
            ca.dat(Ui.ds(r, CaKetQua.class));
            boolean daCongBo = ca.getRowCount() > 0 && ca.get(0).daCongBo();
            trangThai.setForeground(daCongBo ? Ui.XANH : Ui.XAM);
            trangThai.setText(daCongBo ? "● Đã công bố" : "● Chưa công bố");
            if (ca.getRowCount() > 0) {
                int d = Math.max(0, Math.min(dong, ca.getRowCount() - 1));
                bangCa.setRowSelectionInterval(d, d);
            } else {
                bai.dat(List.of());
            }
        }, null);
    }

    private void napBai() {
        CaKetQua c = ca.get(bangCa.getSelectedRow());
        if (c == null) return;
        Ui.goi(this, KtActions.BAI_LAM_DS, Map.of("caThiId", c.caThiId()), r -> bai.dat(Ui.ds(r, BaiLamKq.class)), null);
    }

    private void napDon() {
        Ui.goi(this, KtActions.PHUC_KHAO_DS, null, r -> don.dat(Ui.ds(r, DonPhucKhao.class)), null);
    }

    private void congBo() {
        if (lich.chon() == null) return;
        if (JOptionPane.showConfirmDialog(this, "Công bố " + lich.chon().tenLichThi() + " cho sinh viên?\nSau khi công bố không "
                + "xếp lại phòng hay sửa lịch thi được.", "Công bố lịch thi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.CONG_BO, Map.of("lichThiId", lich.chon().lichThiId()), r -> {
            Ui.thongBao(this, r.getMessage() + ": " + r.getData().path("soPhong").asInt() + " phòng, thông báo tới "
                    + r.getData().path("soSinhVien").asInt() + " sinh viên");
            napCa();
        }, null);
    }

    private void guiDiem() {
        CaKetQua c = ca.get(bangCa.getSelectedRow());
        if (c == null) {
            Ui.loi(this, "Chọn ca thi");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Gửi điểm và biên bản của ca " + c.hocPhan() + " " + NgayChon.hien(c.ngay())
                + " về Phòng Đào tạo?", "Gửi điểm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, KtActions.GUI_DIEM, Map.of("caThiId", c.caThiId()), r -> {
            Ui.thongBao(this, "Đã gửi " + r.getData().path("soBaiLam").asInt() + " bài làm, " + r.getData().path("soBienBan").asInt()
                    + " biên bản (" + r.getData().path("soVang").asInt() + " thí sinh vắng)");
            napCa();
        }, null);
    }

    private void xemBai() {
        DonPhucKhao d = don.get(bangDon.getSelectedRow());
        if (d == null) {
            Ui.loi(this, "Chọn đơn phúc khảo");
            return;
        }
        Ui.goi(this, KtActions.PHUC_KHAO_XEM_BAI, Map.of("baiLamId", d.baiLamId()), r -> {
            XemBai x = r.dataAs(XemBai.class);
            LamBaiDialog.xem(this, "Bài làm " + x.mssv() + " - " + x.hocPhan(), x.mssv() + " - " + x.hoTen() + " | " + x.hocPhan()
                    + " | Điểm " + Ui.diem(x.diem()), x.cau(), NhActions.ANH);
        }, null);
    }

    private void traLoi() {
        DonPhucKhao d = don.get(bangDon.getSelectedRow());
        if (d == null) {
            Ui.loi(this, "Chọn đơn phúc khảo");
            return;
        }
        JTextArea t = new JTextArea(4, 40);
        t.setLineWrap(true);
        JCheckBox chamLai = new JCheckBox("Chấm lại tự động và cập nhật điểm nếu thay đổi", true);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JLabel("<html>" + d.mssv() + " - " + d.hoTen() + "<br>Lý do: " + d.lyDo() + "<br>Nội dung trả lời:</html>"),
                BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(chamLai, BorderLayout.SOUTH);
        if (JOptionPane.showConfirmDialog(this, p, "Trả lời đơn phúc khảo", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Ui.goi(this, KtActions.PHUC_KHAO_XU_LY, new XuLyPhucKhao(d.donId(), t.getText(), chamLai.isSelected()), r -> {
            Ui.thongBao(this, "Đã trả lời: " + r.getData().asText());
            napDon();
        }, null);
    }
}