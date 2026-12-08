package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.log.LogRecord;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Dữ liệu bảng log (dùng cho tab Log và tab Quản lý lỗi). */
class LogTableModel extends AbstractTableModel {
    static final String[] COT = {"Thời gian", "Mức", "IP", "Tài khoản", "Action", "Request", "KQ", "Mã lỗi", "ms", "Nội dung"};
    private final List<LogRecord> ds = new ArrayList<>();
    private final List<String> trangThai = new ArrayList<>();   // chỉ tab Quản lý lỗi dùng
    private final boolean coTrangThai;
    private final int toiDa;

    LogTableModel(boolean coTrangThai, int toiDa) {
        this.coTrangThai = coTrangThai;
        this.toiDa = toiDa;
    }

    void them(LogRecord r) {
        ds.add(r);
        trangThai.add("Mới");
        if (ds.size() > toiDa) {
            ds.remove(0);
            trangThai.remove(0);
            fireTableRowsDeleted(0, 0);
        }
        fireTableRowsInserted(ds.size() - 1, ds.size() - 1);
    }

    void xoaHet() {
        ds.clear();
        trangThai.clear();
        fireTableDataChanged();
    }

    LogRecord get(int row) { return ds.get(row); }
    List<LogRecord> tatCa() { return new ArrayList<>(ds); }
    String getTrangThai(int row) { return trangThai.get(row); }

    void setTrangThai(int row, String tt) {
        trangThai.set(row, tt);
        fireTableRowsUpdated(row, row);
    }

    @Override public int getRowCount() { return ds.size(); }
    @Override public int getColumnCount() { return COT.length + (coTrangThai ? 1 : 0); }

    @Override public String getColumnName(int c) {
        return c < COT.length ? COT[c] : "Trạng thái";
    }

    @Override public Class<?> getColumnClass(int c) { return c == 8 ? Long.class : String.class; }

    @Override public Object getValueAt(int row, int c) {
        LogRecord r = ds.get(row);
        return switch (c) {
            case 0 -> r.thoiGian().format(LogRecord.FMT);
            case 1 -> r.mucDo();
            case 2 -> r.ip();
            case 3 -> r.taiKhoan();
            case 4 -> r.action();
            case 5 -> r.requestId();
            case 6 -> r.trangThai();
            case 7 -> r.maLoi();
            case 8 -> r.thoiGianXuLyMs();
            case 9 -> r.noiDung();
            default -> trangThai.get(row);
        };
    }
}