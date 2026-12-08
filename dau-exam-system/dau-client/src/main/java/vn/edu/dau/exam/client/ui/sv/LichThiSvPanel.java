package vn.edu.dau.exam.client.ui.sv;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.ThiDto.LichThiSv;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

/** Sinh viên - MOD-05-01: lịch thi đã công bố (ngày, giờ, phòng, số báo danh) hoặc lý do không được thi. */
public class LichThiSvPanel extends JPanel implements ManHinh {
    private final Bang<LichThiSv> model = new Bang<>(new String[]{"Học phần", "Kỳ thi", "Ngày thi", "Giờ", "Phòng", "SBD",
            "Điều kiện", "Ghi chú"}, LichThiSv::hocPhan, LichThiSv::lichThi, l -> NgayChon.hien(l.ngayThi()),
            l -> l.gioBatDau() == null ? "" : NgayChon.hienGio(l.gioBatDau()) + "-" + NgayChon.hienGio(l.gioKetThuc()),
            l -> l.phong() == null ? "" : l.phong(), l -> l.soBaoDanh() == null ? "" : l.soBaoDanh(),
            l -> l.duDieuKien() ? "Đủ điều kiện" : "Không đủ điều kiện",
            l -> l.duDieuKien() ? (l.trangThaiBai() == null ? "Thời lượng " + l.thoiLuongPhut() + " phút" : l.trangThaiBai())
                    : (l.lyDo() == null ? "" : l.lyDo()) + ". Liên hệ Phòng Đào tạo");
    private final JLabel ghiChu = new JLabel(" ");

    public LichThiSvPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "lich-thi", model.tatCa())));
        tren.add(ghiChu);
        JTable bang = new JTable(model);
        Ui.rongCot(bang, 180, 170, 90, 100, 110, 50, 120, 330);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                LichThiSv l = model.get(r);
                if (!sel && l != null) comp.setBackground(l.duDieuKien() ? t.getBackground() : Ui.NEN_LOI);
                return comp;
            }
        });
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Đến phòng thi đúng ca, đăng nhập rồi mở mục \"Vào thi\" và chờ cán bộ coi thi phát mã."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, ThiActions.LICH_THI, null, r -> {
            model.dat(Ui.ds(r, LichThiSv.class));
            ghiChu.setText(model.getRowCount() == 0 ? "Chưa có lịch thi nào được công bố." : " ");
        }, null);
    }
}