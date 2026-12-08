package vn.edu.dau.exam.client.ui.gv;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.client.util.XlsxDoc;
import vn.edu.dau.exam.common.action.NhActions;
import vn.edu.dau.exam.common.dto.NhDto.CauHoi;
import vn.edu.dau.exam.common.dto.NhDto.ChiTieu;
import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;
import vn.edu.dau.exam.common.dto.NhDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.NhDto.ImportYeuCau;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;
import vn.edu.dau.exam.common.dto.NhDto.PhuongAn;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Màn hình Giảng viên - MOD-01 Ngân hàng câu hỏi. */
public class NganHangPanel extends JPanel implements ManHinh {
    private final JComboBox<HocPhan> hocPhan = new JComboBox<>();
    private final JComboBox<String> loc = new JComboBox<>(new String[]{"Tất cả", "Nháp", "Đã gửi", "Ẩn"});
    private final JLabel chiTieu = new JLabel(" ");
    private final Bang<CauHoi> model = new Bang<>(
            new String[]{"Mã", "Chương", "Mức độ", "Loại", "Nội dung", "Đáp án", "Năm", "Trạng thái"},
            CauHoi::cauHoiId, CauHoi::soChuong, CauHoi::mucDo, CauHoi::loaiCauHoi, CauHoi::noiDung,
            NganHangPanel::dapAn, CauHoi::namBoSung, CauHoi::trangThai);
    private final JTable bang = new JTable(model);
    private ChiTieu ct;
    private List<Chuong> dsChuong = List.of();
    private boolean dangNap;

    public NganHangPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel tren = new JPanel();
        tren.setLayout(new BoxLayout(tren, BoxLayout.Y_AXIS));
        JPanel d1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        d1.add(new JLabel("Học phần được phân công:"));
        d1.add(hocPhan);
        d1.add(nut("Chương...", this::chuong));
        d1.add(nut("Gửi Phòng Khảo thí", this::gui));
        d1.add(nut("Xuất .json", () -> Ui.xuatJson(this, "cau-hoi", model.tatCa())));
        JPanel d2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        d2.add(chiTieu);
        tren.add(d1);
        tren.add(d2);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(nut("Thêm câu", this::them));
        duoi.add(nut("Sửa / xem", this::sua));
        duoi.add(nut("Xóa", () -> xoa(false)));
        duoi.add(nut("Ẩn câu lỗi thời", () -> xoa(true)));
        duoi.add(new JLabel("   Lọc:"));
        duoi.add(loc);
        duoi.add(nut("Import Excel", this::importExcel));
        duoi.add(nut("File Excel mẫu", this::fileMau));

        int[] rong = {45, 55, 80, 95, 480, 70, 50, 75};
        for (int i = 0; i < rong.length; i++) bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) sua(); }
        });
        hocPhan.addActionListener(e -> { if (!dangNap) chonHocPhan(); });
        loc.addActionListener(e -> napCau());

        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
    }

    private static JButton nut(String ten, Runnable r) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> r.run());
        return b;
    }

    private static String dapAn(CauHoi q) {
        if ("Điền khuyết".equals(q.loaiCauHoi()) && !q.phuongAn().isEmpty()) return q.phuongAn().get(0).noiDung();
        return q.phuongAn().stream().filter(PhuongAn::laDapAnDung).map(PhuongAn::kyHieu).collect(Collectors.joining(","));
    }

    /** MOD-01-01: lấy học phần được phân công trong học kỳ hiện tại. */
    @Override
    public void taiLai() {
        HocPhan dangChon = (HocPhan) hocPhan.getSelectedItem();
        Ui.goi(this, NhActions.DS_HOC_PHAN, null, res -> {
            dangNap = true;
            hocPhan.removeAllItems();
            for (HocPhan h : Ui.ds(res, HocPhan.class)) {
                hocPhan.addItem(h);
                if (dangChon != null && h.hocPhanId() == dangChon.hocPhanId()) hocPhan.setSelectedItem(h);
            }
            dangNap = false;
            chonHocPhan();
        }, loi -> {
            chiTieu.setForeground(Ui.DO);
            chiTieu.setText(loi);
        });
    }

    /** MOD-01-02: chọn học phần -> server tính chỉ tiêu, rồi nạp chương và câu hỏi. */
    private void chonHocPhan() {
        HocPhan h = (HocPhan) hocPhan.getSelectedItem();
        if (h == null) return;
        Ui.goi(this, NhActions.CHI_TIEU, Map.of("hocPhanId", h.hocPhanId()), res -> {
            hienChiTieu(res.dataAs(ChiTieu.class));
            Ui.goi(this, NhActions.CHUONG_DS, Map.of("hocPhanId", h.hocPhanId()), r2 -> {
                dsChuong = Ui.ds(r2, Chuong.class);
                napCau();
            }, null);
        }, null);
    }

    private void hienChiTieu(ChiTieu c) {
        ct = c;
        String s = c.laHocPhanMoi() ? "Học phần mới: chỉ tiêu tối thiểu " + c.chiTieu() + " câu"
                : "Học phần cũ (" + c.soCauCu() + " câu cũ): chỉ tiêu bổ sung 10% = " + c.chiTieu() + " câu";
        s += "   |   Câu mới năm nay: " + c.soCauMoi() + " (nháp " + c.soCauNhap() + ")";
        s += c.soCauConThieu() > 0 ? "   |   Còn thiếu " + c.soCauConThieu() + " câu" : "   |   Đã đạt chỉ tiêu";
        s += "   |   Ngân hàng: " + c.trangThai();
        chiTieu.setForeground(c.soCauConThieu() > 0 ? Ui.DO : Ui.XANH);
        chiTieu.setText(s);
    }

    private void napCau() {
        if (ct == null) return;
        Map<String, Object> d = new HashMap<>();
        d.put("nganHangId", ct.nganHangId());
        if (loc.getSelectedIndex() > 0) d.put("trangThai", loc.getSelectedItem());
        Ui.goi(this, NhActions.CAU_HOI_DS, d, res -> model.dat(Ui.ds(res, CauHoi.class)), null);
    }

    private void daThayDoi(ChiTieu c) {
        hienChiTieu(c);
        napCau();
    }

    private void chuong() {
        HocPhan h = (HocPhan) hocPhan.getSelectedItem();
        if (h == null) return;
        new ChuongDialog(SwingUtilities.getWindowAncestor(this), h, ds -> dsChuong = ds).setVisible(true);
        napCau();
    }

    private void them() {
        if (ct == null) return;
        if (dsChuong.isEmpty()) {
            Ui.loi(this, "Học phần chưa có chương. Bấm \"Chương...\" để tạo danh sách chương theo đề cương");
            return;
        }
        new CauHoiDialog(SwingUtilities.getWindowAncestor(this), ct.nganHangId(), dsChuong, null, false, this::daThayDoi)
                .setVisible(true);
    }

    private void sua() {
        CauHoi q = model.get(bang.getSelectedRow());
        if (q == null) return;
        new CauHoiDialog(SwingUtilities.getWindowAncestor(this), ct.nganHangId(), dsChuong, q,
                !"Nháp".equals(q.trangThai()), this::daThayDoi).setVisible(true);
    }

    private void xoa(boolean chiAn) {
        CauHoi q = model.get(bang.getSelectedRow());
        if (q == null) {
            Ui.loi(this, "Chọn câu hỏi trong bảng");
            return;
        }
        String hoi = chiAn ? "Ẩn câu " + q.cauHoiId() + "? Câu ẩn không còn được dùng để sinh đề thi và đề ôn tập."
                : "Xóa hẳn câu nháp " + q.cauHoiId() + "?";
        if (JOptionPane.showConfirmDialog(this, hoi, chiAn ? "Ẩn câu hỏi" : "Xóa câu hỏi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, chiAn ? NhActions.CAU_HOI_AN : NhActions.CAU_HOI_XOA, Map.of("cauHoiId", q.cauHoiId()),
                res -> daThayDoi(res.dataAs(ChiTieu.class)), null);
    }

    /** MOD-01-07: chỉ gửi được khi đạt chỉ tiêu; câu đã gửi bị khóa (RB-03). */
    private void gui() {
        if (ct == null) return;
        if (JOptionPane.showConfirmDialog(this, "Gửi " + ct.soCauNhap() + " câu nháp cho Phòng Khảo thí?\n"
                + "Sau khi gửi, câu hỏi bị khóa và không sửa được.", "Gửi Phòng Khảo thí",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, NhActions.GUI, Map.of("nganHangId", ct.nganHangId()), res -> {
            Ui.thongBao(this, "Đã gửi " + res.getData().path("soCauDaGui").asInt() + " câu hỏi cho Phòng Khảo thí");
            chonHocPhan();
        }, null);
    }

    /** MOD-01-05: đọc file Excel ở client, gửi các dòng lên server; server báo dòng nào lỗi. */
    private void importExcel() {
        if (ct == null) return;
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Excel (.xlsx)", "xlsx"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        ImportCauHoi.KetQua doc;
        try {
            doc = ImportCauHoi.doc(XlsxDoc.doc(fc.getSelectedFile().toPath()));
        } catch (Exception e) {
            Ui.loi(this, e.getMessage());
            return;
        }
        if (doc.ds().isEmpty()) {
            hienKetQua(0, doc.loi());
            return;
        }
        Ui.goi(this, NhActions.CAU_HOI_IMPORT, new ImportYeuCau(ct.nganHangId(), doc.ds()), res -> {
            ImportKetQua kq = res.dataAs(ImportKetQua.class);
            List<LoiDong> loi = new ArrayList<>(doc.loi());
            loi.addAll(kq.loi());
            loi.sort((a, b) -> Integer.compare(a.dong(), b.dong()));
            daThayDoi(kq.chiTieu());
            hienKetQua(kq.soThanhCong(), loi);
        }, null);
    }

    private void hienKetQua(int ok, List<LoiDong> loi) {
        StringBuilder sb = new StringBuilder("Nhập thành công " + ok + " câu (trạng thái Nháp).\n");
        if (!loi.isEmpty()) sb.append("\n").append(loi.size()).append(" dòng lỗi, không được lưu:\n");
        for (LoiDong l : loi) sb.append("  Dòng ").append(l.dong()).append(": ").append(l.lyDo()).append('\n');
        JTextArea ta = new JTextArea(sb.toString(), Math.min(20, loi.size() + 4), 70);
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Kết quả import", JOptionPane.INFORMATION_MESSAGE);
    }

    private void fileMau() {
        Path f = Ui.chonFileXuat(this, "mau-import-cau-hoi", "xlsx");
        if (f == null) return;
        try {
            XlsxDoc.ghi(f, ImportCauHoi.fileMau());
            Ui.thongBao(this, "Đã lưu file mẫu:\n" + f.toAbsolutePath()
                    + "\n\nCột Đáp án đúng: A / B / C / D (nhiều đáp án: A,C), Đúng / Sai, hoặc chữ cần điền.");
        } catch (Exception e) {
            Ui.loi(this, "Không lưu được: " + e.getMessage());
        }
    }
}