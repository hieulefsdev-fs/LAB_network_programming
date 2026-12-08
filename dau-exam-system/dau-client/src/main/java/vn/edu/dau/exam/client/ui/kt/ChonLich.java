package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;

import javax.swing.JComboBox;
import java.awt.Component;

/** Ô chọn lịch thi dùng chung cho các màn hình Phòng Khảo thí. */
final class ChonLich extends JComboBox<LichThi> {
    private final Runnable khiDoi;
    private boolean dangNap;

    ChonLich(Runnable khiDoi) {
        this.khiDoi = khiDoi;
        addActionListener(e -> { if (!dangNap) khiDoi.run(); });
    }

    LichThi chon() { return (LichThi) getSelectedItem(); }

    /** Tải lại danh sách lịch thi, giữ lựa chọn cũ rồi gọi khiDoi. */
    void nap(Component cha) {
        LichThi cu = chon();
        Ui.goi(cha, KtActions.LICH_THI_DS, null, r -> {
            dangNap = true;
            removeAllItems();
            for (LichThi l : Ui.ds(r, LichThi.class)) {
                addItem(l);
                if (cu != null && l.lichThiId().equals(cu.lichThiId())) setSelectedItem(l);
            }
            dangNap = false;
            khiDoi.run();
        }, null);
    }
}