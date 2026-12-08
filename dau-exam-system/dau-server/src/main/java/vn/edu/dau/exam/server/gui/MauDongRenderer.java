package vn.edu.dau.exam.server.gui;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/** Tô màu dòng theo mức log: WARN nền cam nhạt, ERROR nền đỏ nhạt. */
class MauDongRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
        Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
        if (!sel) {
            Object muc = t.getModel().getValueAt(t.convertRowIndexToModel(row), 1);
            c.setBackground("ERROR".equals(muc) ? Ui.NEN_ERROR : "WARN".equals(muc) ? Ui.NEN_WARN : t.getBackground());
            c.setForeground("ERROR".equals(muc) ? Ui.DO : t.getForeground());
        }
        return c;
    }
}