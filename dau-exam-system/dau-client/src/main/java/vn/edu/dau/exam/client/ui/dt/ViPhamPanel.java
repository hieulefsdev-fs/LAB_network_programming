package vn.edu.dau.exam.client.ui.dt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.DtActions;
import vn.edu.dau.exam.common.dto.KetQuaDto;
import vn.edu.dau.exam.common.dto.KetQuaDto.BienBan;
import vn.edu.dau.exam.common.dto.KetQuaDto.XuLyViPham;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Phòng Đào tạo - MOD-04-04: xử lý biên bản vi phạm theo quy chế (mỗi biên bản xử lý một lần). */
public class ViPhamPanel extends JPanel implements ManHinh {
    private final Bang<BienBan> model = new Bang<>(new String[]{"MSSV", "Họ tên", "Học phần", "Phòng / ngày", "Cán bộ lập",
            "Nội dung vi phạm", "SV ký lúc", "Điểm bài", "Hình thức xử lý", "Xử lý lúc"}, BienBan::mssv, BienBan::hoTen,
            BienBan::hocPhan, BienBan::phong, BienBan::canBo, BienBan::noiDung, b -> Ui.tg(b.thoiDiemKy()), b -> Ui.diem(b.diem()),
            b -> b.hinhThuc() == null ? "Chưa xử lý" : b.hinhThuc(), b -> Ui.tg(b.thoiDiemXuLy()));
    private final JTable bang = new JTable(model);

    public ViPhamPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Xử lý vi phạm...", this::xuLy));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "bien-ban-vi-pham", model.tatCa())));
        Ui.rongCot(bang, 90, 150, 170, 140, 130, 250, 120, 60, 100, 120);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Hủy kết quả: điểm thi bị hủy. Điểm 0: điểm thi = 0. Kỷ luật: giữ điểm, xem xét kỷ luật. "
                + "Kết quả học tập được cập nhật ngay theo hình thức xử lý."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, DtActions.BIEN_BAN_DS, null, r -> model.dat(Ui.ds(r, BienBan.class)), null);
    }

    private void xuLy() {
        BienBan b = model.get(bang.getSelectedRow());
        if (b == null) {
            Ui.loi(this, "Chọn biên bản");
            return;
        }
        if (b.hinhThuc() != null) {
            Ui.loi(this, "Biên bản đã xử lý: " + b.hinhThuc());
            return;
        }
        JComboBox<String> ht = new JComboBox<>(KetQuaDto.HINH_THUC.toArray(new String[0]));
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel(b.mssv() + " - " + b.hoTen() + " | " + b.hocPhan()));
        p.add(new JLabel("Vi phạm: " + b.noiDung()));
        p.add(new JLabel("Hình thức xử lý theo quy chế:"));
        p.add(ht);
        if (JOptionPane.showConfirmDialog(this, p, "Xử lý vi phạm", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Ui.goi(this, DtActions.XU_LY_VI_PHAM, new XuLyViPham(b.bienBanId(), (String) ht.getSelectedItem()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }
}