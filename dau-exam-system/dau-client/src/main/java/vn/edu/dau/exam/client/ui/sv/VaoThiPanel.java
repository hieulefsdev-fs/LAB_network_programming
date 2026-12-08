package vn.edu.dau.exam.client.ui.sv;

import vn.edu.dau.exam.client.net.TcpClient;
import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.LamBaiDialog;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.NgheSuKien;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.ThiActions;
import vn.edu.dau.exam.common.dto.ThiDto.BaiThi;
import vn.edu.dau.exam.common.dto.ThiDto.KetThuc;
import vn.edu.dau.exam.common.dto.ThiDto.LichThiSv;
import vn.edu.dau.exam.common.dto.ThiDto.LuuDapAn;
import vn.edu.dau.exam.common.dto.ThiDto.PhongMo;
import vn.edu.dau.exam.common.dto.ThiDto.VaoThi;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Sinh viên - MOD-05-02, 05-03, 05-04, 05-05: chờ phát mã, nhập mã vào thi, làm bài (tự lưu từng câu theo thứ tự),
 * nộp bài; hết giờ / bị dừng thì server báo về qua EVENT.
 */
public class VaoThiPanel extends JPanel implements ManHinh, NgheSuKien {
    private final Bang<LichThiSv> model = new Bang<>(new String[]{"Học phần", "Ngày thi", "Giờ", "Phòng", "SBD", "Mã vào thi",
            "Bài làm"}, LichThiSv::hocPhan, l -> NgayChon.hien(l.ngayThi()),
            l -> NgayChon.hienGio(l.gioBatDau()) + "-" + NgayChon.hienGio(l.gioKetThuc()), LichThiSv::phong, LichThiSv::soBaoDanh,
            l -> l.daPhatMa() ? "Đã phát" : "Chờ phát mã", l -> l.trangThaiBai() == null ? "Chưa vào thi" : l.trangThaiBai());
    private final JTable bang = new JTable(model);
    private final JTextField ma = new JTextField(10);
    private final JButton nutVao = new JButton("Vào thi");
    private final JLabel tinNhan = new JLabel(" ");
    /** Lưu đáp án và nộp bài đi qua một hàng đợi để server nhận đúng thứ tự thao tác. */
    private final ExecutorService hangDoi = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "luu-dap-an");
        t.setDaemon(true);
        return t;
    });
    private LamBaiDialog dangLam;
    private int baiLamId;

    public VaoThiPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tren.add(Ui.nut("Tải lại", this::taiLai));
        tren.add(new JLabel("   Mã vào thi:"));
        ma.setFont(ma.getFont().deriveFont(Font.BOLD, 18f));
        tren.add(ma);
        nutVao.addActionListener(e -> vaoThi());
        ma.addActionListener(e -> vaoThi());
        tren.add(nutVao);
        tinNhan.setFont(tinNhan.getFont().deriveFont(Font.BOLD, 14f));
        JTable b = bang;
        Ui.rongCot(b, 220, 90, 100, 110, 60, 100, 160);
        JPanel giua = new JPanel(new BorderLayout(4, 4));
        giua.add(tinNhan, BorderLayout.NORTH);
        giua.add(new JScrollPane(b), BorderLayout.CENTER);
        add(tren, BorderLayout.NORTH);
        add(giua, BorderLayout.CENTER);
        add(new JLabel("Chọn môn thi, chờ cán bộ coi thi phát mã rồi nhập mã. Đáp án được lưu lên server ngay khi chọn; "
                + "mất kết nối thì đăng nhập lại và nhập mã để làm tiếp."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        int dong = bang.getSelectedRow();
        Ui.goi(this, ThiActions.LICH_THI, null, r -> {
            model.dat(Ui.ds(r, LichThiSv.class).stream().filter(l -> l.thiSinhId() != null).toList());
            if (model.getRowCount() > 0) {
                int d = Math.max(0, Math.min(dong, model.getRowCount() - 1));
                bang.setRowSelectionInterval(d, d);
            }
            if (model.getRowCount() == 0) bao("Bạn chưa có môn thi nào (lịch thi chưa công bố hoặc không đủ điều kiện).", false);
        }, null);
    }

    private void bao(String s, boolean loi) {
        tinNhan.setForeground(loi ? Ui.DO : Ui.XANH);
        tinNhan.setText(s);
    }

    @Override
    public void suKien(Message m) {
        if (ThiActions.EVENT_PHONG_MO.equals(m.getEvent())) {
            PhongMo p = m.dataAs(PhongMo.class);
            bao("Phòng " + p.phong() + " (" + p.hocPhan() + ") đã được phát mã. Nhập mã cán bộ coi thi đọc để vào thi.", false);
            Ui.toast("Phòng thi đã mở", "Phòng " + p.phong() + ": nhập mã vào thi");
            taiLai();
            ma.requestFocusInWindow();
        } else if (ThiActions.EVENT_KET_THUC.equals(m.getEvent())) {
            KetThuc k = m.dataAs(KetThuc.class);
            if (dangLam != null && k.baiLamId() == baiLamId && dangLam.isDisplayable()) dangLam.ketThuc(k.thongBao());
            else Ui.thongBao(this, k.thongBao());
            bao(k.thongBao(), "Bị dừng".equals(k.cachKetThuc()));
            taiLai();
        }
    }

    private void vaoThi() {
        LichThiSv l = model.get(bang.getSelectedRow());
        if (l == null) {
            Ui.loi(this, "Chọn môn thi");
            return;
        }
        if (dangLam != null && dangLam.isDisplayable()) {
            dangLam.toFront();
            return;
        }
        nutVao.setEnabled(false);
        Ui.goi(this, ThiActions.VAO_THI, new VaoThi(l.thiSinhId(), ma.getText().trim()), r -> {
            nutVao.setEnabled(true);
            ma.setText("");
            moBai(r.dataAs(BaiThi.class));
            taiLai();
        }, loi -> {
            nutVao.setEnabled(true);
            bao(loi, true);
            ma.selectAll();
            ma.requestFocusInWindow();
        });
    }

    /** Gửi một request qua hàng đợi tuần tự, xử lý kết quả trên luồng giao diện. */
    private void guiTuanTu(String action, Object data, Consumer<Message> ok, Consumer<String> loi) {
        hangDoi.submit(() -> {
            try {
                Message res = TcpClient.get().gui(action, data);
                SwingUtilities.invokeLater(() -> {
                    if (res.isOk()) ok.accept(res);
                    else loi.accept(res.getMessage() + " [" + res.getErrorCode() + "]");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> loi.accept(e.getMessage()));
            }
        });
    }

    private void moBai(BaiThi b) {
        baiLamId = b.baiLamId();
        LamBaiDialog dl = new LamBaiDialog(SwingUtilities.getWindowAncestor(this), "Bài thi " + b.hocPhan(),
                b.hocPhan() + "  |  SBD " + b.soBaoDanh() + "  |  " + b.hoTen(), b.cau(), LamBaiDialog.CheDo.THI, ThiActions.ANH);
        DateTimeFormatter gio = DateTimeFormatter.ofPattern("HH:mm:ss");
        dl.setKhiChon((thuTu, dapAn) -> guiTuanTu(ThiActions.LUU_DAP_AN, new LuuDapAn(b.baiLamId(), thuTu, dapAn),
                r -> dl.baoTrangThai("Đã lưu câu " + thuTu + " lúc " + LocalTime.now().format(gio), false),
                loi -> {
                    if (loi.contains("[E_TIMEOUT]") || loi.contains("đã kết thúc")) dl.ketThuc(loi.replaceAll(" \\[E_\\w+]$", ""));
                    else dl.baoTrangThai("Chưa lưu được câu " + thuTu + ": " + loi + " - chọn lại để thử lại", true);
                }));
        Runnable nop = () -> guiTuanTu(ThiActions.NOP_BAI, Map.of("baiLamId", b.baiLamId()),
                r -> {
                    dl.ketThuc(r.getData().path("thongBao").asText());
                    taiLai();
                }, loi -> dl.baoTrangThai("Chưa nộp được: " + loi, true));
        dl.setKhiNop(nop);
        dl.demNguoc(b.hanNop(), b.gioServer(), nop);
        dangLam = dl;
        dl.setVisible(true);
    }
}