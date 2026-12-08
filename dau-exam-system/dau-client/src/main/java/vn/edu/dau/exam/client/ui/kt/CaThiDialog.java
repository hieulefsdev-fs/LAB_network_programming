package vn.edu.dau.exam.client.ui.kt;

import vn.edu.dau.exam.client.ui.NgayChon;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.KtActions;
import vn.edu.dau.exam.common.dto.KtDto.DeThi;
import vn.edu.dau.exam.common.dto.KtDto.LichThi;
import vn.edu.dau.exam.common.dto.ToChucDto.CaThi;
import vn.edu.dau.exam.common.dto.ToChucDto.CaThiLuu;
import vn.edu.dau.exam.common.dto.ToChucDto.Phong;
import vn.edu.dau.exam.common.dto.ToChucDto.PhongCa;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** MOD-02-04: tạo / sửa ca thi và chọn các phòng thi của ca (giữ Ctrl để chọn nhiều phòng). */
class CaThiDialog extends JDialog {
    private final JComboBox<DeThi> de;
    private final JSpinner ngay;
    private final JSpinner batDau;
    private final JSpinner ketThuc;
    private final JList<Phong> phong;
    private final JLabel sucChua = new JLabel(" ");
    private final JLabel thongBao = new JLabel(" ");

    CaThiDialog(Window cha, LichThi lich, List<DeThi> dsDe, List<Phong> dsPhong, CaThi cu, Consumer<Message> xong) {
        super(cha, (cu == null ? "Tạo ca thi - " : "Sửa ca thi - ") + lich.tenLichThi(), ModalityType.APPLICATION_MODAL);
        de = new JComboBox<>(dsDe.toArray(DeThi[]::new));
        de.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                DeThi d = (DeThi) v;
                return super.getListCellRendererComponent(l, d == null ? "" : d.hocPhan() + " (" + d.thoiLuongPhut() + " phút)", i, s, f);
            }
        });
        ngay = NgayChon.tao(cu == null ? lich.tuNgay() : cu.ngayThi());
        batDau = NgayChon.taoGio(cu == null ? null : cu.gioBatDau());
        ketThuc = NgayChon.taoGio(cu == null ? java.time.LocalTime.of(9, 0) : cu.gioKetThuc());
        phong = new JList<>(dsPhong.toArray(Phong[]::new));
        phong.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        phong.setVisibleRowCount(6);
        if (cu != null) {
            for (DeThi d : dsDe) if (d.deThiId() == cu.deThiId()) de.setSelectedItem(d);
            List<Integer> chon = new ArrayList<>();
            for (int i = 0; i < dsPhong.size(); i++) {
                for (PhongCa pc : cu.phong()) if (pc.phongId() == dsPhong.get(i).phongId()) chon.add(i);
            }
            phong.setSelectedIndices(chon.stream().mapToInt(Integer::intValue).toArray());
        }
        phong.addListSelectionListener(e -> hienSucChua());

        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        f.add(new JLabel("Đề thi (học phần)"));
        f.add(de);
        f.add(new JLabel("Ngày thi"));
        f.add(ngay);
        f.add(new JLabel("Giờ bắt đầu"));
        f.add(batDau);
        f.add(new JLabel("Giờ kết thúc"));
        f.add(ketThuc);
        JPanel pPhong = new JPanel(new BorderLayout(4, 4));
        pPhong.add(new JLabel("Phòng thi (giữ Ctrl để chọn nhiều phòng):"), BorderLayout.NORTH);
        JScrollPane cuon = new JScrollPane(phong);
        cuon.setPreferredSize(new Dimension(420, 130));
        pPhong.add(cuon, BorderLayout.CENTER);
        pPhong.add(sucChua, BorderLayout.SOUTH);

        JButton luu = new JButton("Lưu");
        JButton dong = new JButton("Đóng");
        dong.addActionListener(e -> dispose());
        luu.addActionListener(e -> {
            DeThi d = (DeThi) de.getSelectedItem();
            List<Integer> ids = phong.getSelectedValuesList().stream().map(Phong::phongId).toList();
            CaThiLuu ca = new CaThiLuu(cu == null ? null : cu.caThiId(), d == null ? 0 : d.deThiId(), NgayChon.lay(ngay),
                    NgayChon.layGio(batDau), NgayChon.layGio(ketThuc), ids);
            Ui.goi(this, KtActions.CA_THI_LUU, ca, res -> {
                xong.accept(res);
                dispose();
            }, s -> {
                thongBao.setForeground(Ui.DO);
                thongBao.setText("<html>" + s + "</html>");
            });
        });
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nut.add(luu);
        nut.add(dong);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(thongBao, BorderLayout.CENTER);
        duoi.add(nut, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(f, BorderLayout.NORTH);
        p.add(pPhong, BorderLayout.CENTER);
        p.add(duoi, BorderLayout.SOUTH);
        setContentPane(p);
        setSize(520, 470);
        setLocationRelativeTo(cha);
        hienSucChua();
    }

    private void hienSucChua() {
        int tong = phong.getSelectedValuesList().stream().mapToInt(Phong::sucChua).sum();
        sucChua.setText("Đã chọn " + phong.getSelectedValuesList().size() + " phòng, tổng sức chứa " + tong + " chỗ");
    }
}