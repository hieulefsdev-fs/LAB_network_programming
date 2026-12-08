package vn.edu.dau.exam.client.ui.gv;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.action.NhActions;
import vn.edu.dau.exam.common.dto.NhDto.Chuong;
import vn.edu.dau.exam.common.dto.NhDto.HocPhan;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** MOD-01-03: danh sách chương của học phần theo đề cương. Chỉ xóa được chương chưa có câu hỏi. */
class ChuongDialog extends JDialog {
    private final Bang<Chuong> model = new Bang<>(new String[]{"Số", "Tên chương", "Số câu hỏi"},
            Chuong::soChuong, Chuong::tenChuong, Chuong::soCauHoi);
    private final JTable bang = new JTable(model);
    private final JSpinner so = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField ten = new JTextField(30);
    private final JLabel thongBao = new JLabel(" ");
    private final HocPhan hp;
    private final Consumer<List<Chuong>> xong;
    private Integer dangSua;

    ChuongDialog(Window cha, HocPhan hp, Consumer<List<Chuong>> xong) {
        super(cha, "Chương của học phần " + hp, ModalityType.APPLICATION_MODAL);
        this.hp = hp;
        this.xong = xong;
        bang.getColumnModel().getColumn(0).setMaxWidth(50);
        bang.getColumnModel().getColumn(2).setMaxWidth(90);
        bang.getSelectionModel().addListSelectionListener(e -> chon());

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel d1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        d1.add(new JLabel("Số chương"));
        d1.add(so);
        d1.add(new JLabel("Tên chương"));
        d1.add(ten);
        JPanel d2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton moi = new JButton("Mới");
        JButton luu = new JButton("Lưu");
        JButton xoa = new JButton("Xóa");
        JButton dong = new JButton("Đóng");
        moi.addActionListener(e -> moi());
        luu.addActionListener(e -> luu());
        xoa.addActionListener(e -> xoa());
        dong.addActionListener(e -> dispose());
        d2.add(moi);
        d2.add(luu);
        d2.add(xoa);
        d2.add(dong);
        form.add(d1);
        form.add(d2);
        form.add(thongBao);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(new JScrollPane(bang), BorderLayout.CENTER);
        p.add(form, BorderLayout.SOUTH);
        setContentPane(p);
        setSize(620, 420);
        setLocationRelativeTo(cha);
        Ui.goi(this, NhActions.CHUONG_DS, Map.of("hocPhanId", hp.hocPhanId()), this::nap, this::baoLoi);
    }

    private void nap(Message res) {
        List<Chuong> ds = Ui.ds(res, Chuong.class);
        model.dat(ds);
        xong.accept(ds);
        moi();
        if (res.getMessage() != null) {
            thongBao.setForeground(Ui.XANH);
            thongBao.setText(res.getMessage());
        }
    }

    private void chon() {
        Chuong c = model.get(bang.getSelectedRow());
        if (c == null) return;
        dangSua = c.chuongId();
        so.setValue(c.soChuong());
        ten.setText(c.tenChuong());
    }

    private void moi() {
        dangSua = null;
        bang.clearSelection();
        so.setValue(model.tatCa().stream().mapToInt(Chuong::soChuong).max().orElse(0) + 1);
        ten.setText("");
        ten.requestFocusInWindow();
    }

    private void luu() {
        Chuong c = new Chuong(dangSua, hp.hocPhanId(), (Integer) so.getValue(), ten.getText().trim(), 0);
        Ui.goi(this, NhActions.CHUONG_LUU, c, this::nap, this::baoLoi);
    }

    private void xoa() {
        Chuong c = model.get(bang.getSelectedRow());
        if (c == null) {
            baoLoi("Chọn chương cần xóa");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa " + c + "?", "Xóa chương", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            Ui.goi(this, NhActions.CHUONG_XOA, Map.of("chuongId", c.chuongId()), this::nap, this::baoLoi);
        }
    }

    private void baoLoi(String s) {
        thongBao.setForeground(Ui.DO);
        thongBao.setText(s);
    }
}