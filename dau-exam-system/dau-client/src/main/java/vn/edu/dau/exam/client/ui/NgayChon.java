package vn.edu.dau.exam.client.ui;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/** Ô chọn ngày dd/MM/yyyy, ô chọn giờ HH:mm (JSpinner) và định dạng hiển thị. */
public final class NgayChon {
    public static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private NgayChon() {}

    public static JSpinner tao(LocalDate ngay) {
        JSpinner sp = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        sp.setEditor(new JSpinner.DateEditor(sp, "dd/MM/yyyy"));
        dat(sp, ngay == null ? LocalDate.now() : ngay);
        return sp;
    }

    public static void dat(JSpinner sp, LocalDate ngay) {
        sp.setValue(Date.from(ngay.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    public static LocalDate lay(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static String hien(LocalDate d) { return d == null ? "" : d.format(NGAY); }

    public static JSpinner taoGio(LocalTime gio) {
        JSpinner sp = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        sp.setEditor(new JSpinner.DateEditor(sp, "HH:mm"));
        LocalTime g = gio == null ? LocalTime.of(7, 30) : gio;
        sp.setValue(Date.from(LocalDate.now().atTime(g).atZone(ZoneId.systemDefault()).toInstant()));
        return sp;
    }

    public static LocalTime layGio(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }

    public static String hienGio(LocalTime t) { return t == null ? "" : String.format("%02d:%02d", t.getHour(), t.getMinute()); }
}