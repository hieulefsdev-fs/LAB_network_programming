package vn.edu.dau.exam.client.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Model bảng dùng chung: mỗi cột là một hàm lấy giá trị từ đối tượng của dòng. */
public class Bang<T> extends AbstractTableModel {
    private final String[] cot;
    private final List<Function<T, Object>> lay;
    private List<T> ds = new ArrayList<>();

    @SafeVarargs
    public Bang(String[] cot, Function<T, Object>... lay) {
        this.cot = cot;
        this.lay = List.of(lay);
    }

    public void dat(List<T> ds) {
        this.ds = new ArrayList<>(ds);
        fireTableDataChanged();
    }

    public T get(int dong) { return dong < 0 || dong >= ds.size() ? null : ds.get(dong); }
    public List<T> tatCa() { return List.copyOf(ds); }

    @Override public int getRowCount() { return ds.size(); }
    @Override public int getColumnCount() { return cot.length; }
    @Override public String getColumnName(int c) { return cot[c]; }
    @Override public Object getValueAt(int r, int c) { return lay.get(c).apply(ds.get(r)); }
}