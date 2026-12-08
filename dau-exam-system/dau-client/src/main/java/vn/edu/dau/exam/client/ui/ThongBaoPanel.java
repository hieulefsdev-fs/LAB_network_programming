package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.common.action.TbActions;
import vn.edu.dau.exam.common.dto.TbDto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Thông báo của tài khoản: nhận từ các đối tượng khác (bảng 3.10). Nháy đúp để mở màn hình liên quan. */
public class ThongBaoPanel extends JPanel implements ManHinh {
    private final Bang<TbDto> model = new Bang<>(new String[]{"Thời gian", "Tiêu đề", "Nội dung", "Trạng thái"},
            t -> t.thoiDiem().replace('T', ' ').substring(0, 16), TbDto::tieuDe, TbDto::noiDung,
            t -> t.daDoc() ? "Đã đọc" : "Mới");
    private final IntConsumer soChuaDoc;

    public ThongBaoPanel(IntConsumer soChuaDoc, Consumer<String> moMuc) {
        super(new BorderLayout(6, 6));
        this.soChuaDoc = soChuaDoc;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTable bang = new JTable(model);
        int[] rong = {130, 220, 560, 80};
        for (int i = 0; i < rong.length; i++) bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                comp.setFont(comp.getFont().deriveFont(model.get(r).daDoc() ? Font.PLAIN : Font.BOLD));
                return comp;
            }
        });
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                TbDto t = model.get(bang.getSelectedRow());
                if (e.getClickCount() == 2 && t != null && ChucNang.mucCuaThongBao(t.tieuDe()) != null) {
                    moMuc.accept(ChucNang.mucCuaThongBao(t.tieuDe()));
                }
            }
        });
        JButton taiLai = new JButton("Tải lại");
        JButton daDoc = new JButton("Đánh dấu tất cả đã đọc");
        JButton xuat = new JButton("Xuất .json");
        taiLai.addActionListener(e -> taiLai());
        daDoc.addActionListener(e -> Ui.goi(this, TbActions.DA_DOC, null, res -> taiLai(), null));
        xuat.addActionListener(e -> Ui.xuatJson(this, "thong-bao", model.tatCa()));
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nut.add(taiLai);
        nut.add(daDoc);
        nut.add(xuat);
        add(nut, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
    }

    @Override
    public void taiLai() {
        Ui.goi(this, TbActions.DS, null, res -> {
            model.dat(Ui.ds(res, TbDto.class));
            soChuaDoc.accept((int) model.tatCa().stream().filter(t -> !t.daDoc()).count());
        }, null);
    }
}