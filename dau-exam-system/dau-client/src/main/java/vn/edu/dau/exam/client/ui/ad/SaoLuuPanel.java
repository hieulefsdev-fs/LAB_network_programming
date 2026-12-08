package vn.edu.dau.exam.client.ui.ad;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.AdActions;
import vn.edu.dau.exam.common.dto.AdDto.PhucHoi;
import vn.edu.dau.exam.common.dto.AdDto.SaoLuu;
import vn.edu.dau.exam.common.dto.AdDto.YeuCauPhucHoi;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

/** Admin - MOD-07-05 sao lưu (tự động 02:00 hằng đêm + sao lưu ngay), kiểm tra Hợp lệ / Lỗi; MOD-07-06 phục hồi. */
public class SaoLuuPanel extends JPanel implements ManHinh {
    private final Bang<SaoLuu> saoLuu = new Bang<>(new String[]{"Mã", "File", "Dung lượng", "Thời điểm", "Người tạo", "Kiểm tra"},
            SaoLuu::id, SaoLuu::tenFile, s -> String.format("%,d KB", Math.max(1, s.dungLuong() / 1024)), s -> Ui.tg(s.thoiDiem()),
            s -> s.nguoi() == null ? "" : s.nguoi(), s -> s.ketQua() == null ? "Chưa kiểm tra" : s.ketQua());
    private final Bang<PhucHoi> phucHoi = new Bang<>(new String[]{"Thời điểm", "Bản sao lưu", "Sự cố", "Người thực hiện", "Kết quả"},
            p -> Ui.tg(p.thoiDiem()), PhucHoi::tenFile, PhucHoi::suCo, PhucHoi::nguoi, PhucHoi::ketQua);
    private final JTable bang = new JTable(saoLuu);

    public SaoLuuPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Sao lưu ngay", this::saoLuuNgay));
        tren.add(Ui.nut("Kiểm tra bản đã chọn", this::kiemTra));
        tren.add(Ui.nut("Phục hồi từ bản đã chọn...", this::phucHoi));
        Ui.rongCot(bang, 50, 280, 100, 150, 160, 110);
        JTable bangPh = new JTable(phucHoi);
        Ui.rongCot(bangPh, 150, 260, 260, 150, 300);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(new JLabel("Lịch sử phục hồi:"), BorderLayout.NORTH);
        duoi.add(new JScrollPane(bangPh), BorderLayout.CENTER);
        JSplitPane tach = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(bang), duoi);
        tach.setResizeWeight(0.6);
        add(tren, BorderLayout.NORTH);
        add(tach, BorderLayout.CENTER);
        add(new JLabel("Server tự sao lưu lúc 02:00 hằng đêm vào thư mục backups. Chỉ phục hồi từ bản đã kiểm tra Hợp lệ; "
                + "nhật ký hệ thống không bị ghi đè."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, AdActions.SAO_LUU_DS, null, r -> saoLuu.dat(Ui.ds(r, SaoLuu.class)), null);
        Ui.goi(this, AdActions.PHUC_HOI_DS, null, r -> phucHoi.dat(Ui.ds(r, PhucHoi.class)), null);
    }

    private void saoLuuNgay() {
        Ui.goi(this, AdActions.SAO_LUU_TAO, null, r -> {
            Ui.thongBao(this, "Đã sao lưu: " + r.getData().path("tenFile").asText());
            taiLai();
        }, null);
    }

    private SaoLuu chon() {
        SaoLuu s = saoLuu.get(bang.getSelectedRow());
        if (s == null) Ui.loi(this, "Chọn bản sao lưu");
        return s;
    }

    private void kiemTra() {
        SaoLuu s = chon();
        if (s == null) return;
        Ui.goi(this, AdActions.SAO_LUU_KIEM_TRA, Map.of("id", s.id()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }

    private void phucHoi() {
        SaoLuu s = chon();
        if (s == null) return;
        JTextArea suCo = new JTextArea(3, 40);
        suCo.setLineWrap(true);
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.add(new JLabel("<html>Phục hồi dữ liệu về thời điểm <b>" + Ui.tg(s.thoiDiem()) + "</b>.<br>Dữ liệu phát sinh sau thời điểm "
                + "này sẽ mất. Mô tả sự cố:</html>"), BorderLayout.NORTH);
        p.add(new JScrollPane(suCo), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, p, "Phục hồi dữ liệu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.OK_OPTION) return;
        Ui.goi(this, AdActions.PHUC_HOI, new YeuCauPhucHoi(s.id(), suCo.getText()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }
}