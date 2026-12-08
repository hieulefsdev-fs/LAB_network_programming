package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.server.log.LogService;
import vn.edu.dau.exam.server.mod05_thi.service.ThiService;
import vn.edu.dau.exam.server.mod07_quantri.service.SaoLuuService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Tác vụ định kỳ: tự nộp bài hết giờ (MOD-05-05, mỗi 30 giây) và sao lưu hằng đêm lúc 02:00 (MOD-07-05). */
public final class TacVuDinhKy {
    public static final LocalTime GIO_SAO_LUU = LocalTime.of(2, 0);
    private final ScheduledExecutorService ex = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "tac-vu-dinh-ky");
        t.setDaemon(true);
        return t;
    });

    public void batDau(ThiService thi, SaoLuuService saoLuu) {
        ex.scheduleWithFixedDelay(() -> {
            try {
                thi.tuNopHetGio();
            } catch (Exception e) {
                LogService.get().error("Tác vụ tự nộp bài lỗi", e);
            }
        }, 10, 30, TimeUnit.SECONDS);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lan1 = now.toLocalDate().atTime(GIO_SAO_LUU);
        if (!lan1.isAfter(now)) lan1 = lan1.plusDays(1);
        ex.scheduleAtFixedRate(saoLuu::tuDong, Duration.between(now, lan1).toSeconds(), TimeUnit.DAYS.toSeconds(1), TimeUnit.SECONDS);
        LogService.get().info("Tác vụ định kỳ: tự nộp bài hết giờ mỗi 30 giây, sao lưu tự động lúc " + GIO_SAO_LUU + " hằng ngày");
    }

    public void dung() {
        ex.shutdownNow();
    }
}