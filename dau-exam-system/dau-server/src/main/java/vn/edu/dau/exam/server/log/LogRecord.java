package vn.edu.dau.exam.server.log;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Một bản ghi log (mục 6 tài liệu thiết kế). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LogRecord(
        LocalDateTime thoiGian,
        String mucDo,          // INFO, WARN, ERROR
        String nguon,          // SERVER hoặc CLIENT
        String ip,
        String taiKhoan,
        String action,
        String requestId,
        String trangThai,      // OK / ERROR
        String maLoi,
        Long thoiGianXuLyMs,
        String noiDung,
        String chiTiet) {

    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public boolean laLoi() { return "WARN".equals(mucDo) || "ERROR".equals(mucDo); }

    /** Dạng 1 dòng cho file .log và màn hình. */
    public String toLogLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(thoiGian.format(FMT)).append(' ').append(String.format("%-5s", mucDo));
        sb.append(" [").append(ip == null ? "-" : ip).append(' ').append(taiKhoan == null ? "-" : taiKhoan).append(']');
        if (action != null) sb.append(' ').append(action);
        if (requestId != null) sb.append(' ').append(requestId);
        if (trangThai != null) sb.append(' ').append(trangThai);
        if (maLoi != null) sb.append(' ').append(maLoi);
        if (thoiGianXuLyMs != null) sb.append(' ').append(thoiGianXuLyMs).append("ms");
        if (noiDung != null) sb.append(" - ").append(noiDung);
        return sb.toString();
    }
}