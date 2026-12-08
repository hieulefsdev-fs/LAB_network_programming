package vn.edu.dau.exam.client.ui.coithi;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.CoiThiDto.LichCoi;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Cán bộ coi thi - lịch coi thi sau khi Phòng Khảo thí xác nhận phân công (MOD-03-04, DF-07). */
public class LichCoiPanel extends JPanel implements ManHinh {
    private final Bang<LichCoi> model = new Bang<>(new String[]{"Ngày", "Giờ", "Phòng", "Tòa nhà", "Học phần", "Lịch thi",
            "Coi thi cùng", "Trạng thái"}, l -> NgayChon.hien(l.ngay()),
            l -> NgayChon.hienGio(l.gioBatDau()) + "-" + NgayChon.hienGio(l.gioKetThuc()), LichCoi::phong, LichCoi::toaNha,
            LichCoi::hocPhan, LichCoi::lichThi, LichCoi::canBoCung, LichCoi::trangThai);

    public LichCoiPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "lich-coi-thi", model.tatCa())));
        JTable bang = new JTable(model);
        Ui.rongCot(bang, 90, 100, 60, 70, 200, 200, 180, 90);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Đến giờ thi, mở mục \"Phát mã và giám sát\" để phát mã vào thi cho phòng của mình."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, ThiActions.LICH_COI_THI, null, r -> model.dat(Ui.ds(r, LichCoi.class)), null);
    }
}