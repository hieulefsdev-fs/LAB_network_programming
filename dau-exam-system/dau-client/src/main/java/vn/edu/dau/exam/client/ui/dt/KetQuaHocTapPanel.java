package vn.edu.dau.exam.client.ui.dt;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.client.util.XlsxDoc;
import vn.edu.dau.exam.common.action.DtActions;
import vn.edu.dau.exam.common.dto.KetQuaDto.KetQuaDt;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Phòng Đào tạo - MOD-04-05: nhận điểm Phòng Khảo thí gửi, cập nhật vào kết quả học tập (công bố điểm cho sinh viên). */
public class KetQuaHocTapPanel extends JPanel implements ManHinh {
    private final Bang<KetQuaDt> model = new Bang<>(new String[]{"MSSV", "Họ tên", "Học phần", "Điểm bài thi", "Kết thúc", "Vi phạm",
            "Điểm thi (KQHT)", "Cập nhật lúc", "Trạng thái"}, KetQuaDt::mssv, KetQuaDt::hoTen, KetQuaDt::hocPhan,
            k -> Ui.diem(k.diemBai()), KetQuaDt::cachKetThuc, KetQuaDt::viPham,
            k -> k.capNhat() == null ? "" : k.diemThi() == null ? "Hủy" : Ui.diem(k.diemThi()), k -> Ui.tg(k.capNhat()),
            KetQuaDt::trangThai);

    public KetQuaHocTapPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(Ui.nut("Cập nhật kết quả học tập", this::capNhat));
        tren.add(Ui.nut("Xuất Excel .xlsx", this::xuatExcel));
        tren.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "ket-qua-hoc-tap", model.tatCa())));
        JTable bang = new JTable(model);
        Ui.rongCot(bang, 90, 160, 180, 80, 80, 170, 110, 140, 140);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Bài có biên bản chưa xử lý được giữ lại đến khi xử lý vi phạm. Điểm tổng kết tính theo quy định riêng "
                + "của trường (ngoài phạm vi hệ thống)."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, DtActions.KET_QUA_DS, null, r -> model.dat(Ui.ds(r, KetQuaDt.class)), null);
    }

    private void capNhat() {
        Ui.goi(this, DtActions.CAP_NHAT_KET_QUA, null, r -> {
            Ui.thongBao(this, "Công bố mới " + r.getData().path("soMoi").asInt() + " điểm, cập nhật lại "
                    + r.getData().path("soCapNhatLai").asInt() + ". Chờ xử lý vi phạm: " + r.getData().path("soChoXuLy").asInt());
            taiLai();
        }, null);
    }

    private void xuatExcel() {
        Path f = Ui.chonFileXuat(this, "ket-qua-hoc-tap", "xlsx");
        if (f == null) return;
        List<List<String>> ds = new ArrayList<>();
        ds.add(List.of("MSSV", "Họ tên", "Học phần", "Điểm bài thi", "Kết thúc", "Vi phạm", "Điểm thi", "Cập nhật lúc"));
        for (KetQuaDt k : model.tatCa()) {
            ds.add(List.of(k.mssv(), k.hoTen(), k.hocPhan(), Ui.diem(k.diemBai()), k.cachKetThuc(), k.viPham(),
                    k.capNhat() == null ? "" : k.diemThi() == null ? "Hủy" : Ui.diem(k.diemThi()), Ui.tg(k.capNhat())));
        }
        try {
            XlsxDoc.ghi(f, ds);
            Ui.thongBao(this, "Đã xuất ra\n" + f.toAbsolutePath());
        } catch (Exception e) {
            Ui.loi(this, "Không xuất được: " + e.getMessage());
        }
    }
}