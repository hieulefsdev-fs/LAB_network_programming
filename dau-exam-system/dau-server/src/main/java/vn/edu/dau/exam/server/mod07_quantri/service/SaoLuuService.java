package vn.edu.dau.exam.server.mod07_quantri.service;

import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import vn.edu.dau.exam.common.dto.AdDto.PhucHoi;
import vn.edu.dau.exam.common.dto.AdDto.SaoLuu;
import vn.edu.dau.exam.common.dto.AdDto.YeuCauPhucHoi;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.log.LogService;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * MOD-07-05 sao lưu (tự động hằng đêm + Admin bấm), kiểm tra Hợp lệ / Lỗi; MOD-07-06 phục hồi.
 * Mỗi bản sao lưu là 1 file .zip: mỗi bảng 1 file COPY (định dạng text của PostgreSQL) và manifest.txt
 * ghi số dòng + SHA-256 từng bảng để kiểm tra.
 */
public class SaoLuuService {
    public static final Path THU_MUC = Path.of("backups");
    /** Không ghi đè khi phục hồi: nhật ký chỉ ghi thêm, lịch sử sao lưu / phục hồi phải giữ lại. */
    private static final Set<String> GIU_NGUYEN = Set.of("nhat_ky", "ban_sao_luu", "phuc_hoi");

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    private static List<String> bang(Connection c) throws SQLException {
        return Sql.ds(c, "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' "
                + "AND table_type = 'BASE TABLE' AND table_name <> 'flyway_schema_history' ORDER BY table_name", rs -> rs.getString(1));
    }

    /** Đếm số dòng và băm SHA-256 phần dữ liệu đi qua. */
    private static final class Dem extends FilterOutputStream {
        final MessageDigest md;
        long dong;

        Dem(OutputStream out) {
            super(out);
            try {
                md = MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public void write(int b) throws IOException {
            out.write(b);
            md.update((byte) b);
            if (b == '\n') dong++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
            md.update(b, off, len);
            for (int i = off; i < off + len; i++) if (b[i] == '\n') dong++;
        }

        @Override
        public void close() {
            // không đóng ZipOutputStream bên dưới
        }
    }

    public synchronized SaoLuu tao(Integer maAdmin) throws SQLException, IOException {
        Files.createDirectories(THU_MUC);
        String ten = "dau-backup-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".zip";
        Path f = THU_MUC.resolve(ten);
        try (Connection c = Database.ketNoi()) {
            Integer qtv = maAdmin == null ? null : QuanTriService.quanTriVien(c, maAdmin);
            CopyManager cm = c.unwrap(PGConnection.class).getCopyAPI();
            StringBuilder manifest = new StringBuilder("# DAU exam backup " + LocalDateTime.now() + "\n");
            c.setAutoCommit(false);
            try (Statement st = c.createStatement()) {
                st.execute("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY");   // ảnh chụp nhất quán
            }
            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(f))) {
                for (String b : bang(c)) {
                    zip.putNextEntry(new ZipEntry(b + ".copy"));
                    Dem d = new Dem(zip);
                    cm.copyOut("COPY " + b + " TO STDOUT", d);
                    zip.closeEntry();
                    manifest.append(b).append('\t').append(d.dong).append('\t').append(HexFormat.of().formatHex(d.md.digest())).append('\n');
                }
                zip.putNextEntry(new ZipEntry("manifest.txt"));
                zip.write(manifest.toString().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            } catch (IOException | SQLException e) {
                c.rollback();
                Files.deleteIfExists(f);
                throw e;
            }
            c.commit();
            c.setAutoCommit(true);
            long size = Files.size(f);
            int id = Sql.so(c, "INSERT INTO ban_sao_luu (ma_quan_tri_vien, ten_file, dung_luong) VALUES (?, ?, ?) RETURNING ma_ban_sao_luu",
                    qtv, ten, size);
            if (maAdmin != null) QuanTriService.nhatKy(c, maAdmin, "Sao lưu dữ liệu", null, ten);
            LogService.get().info("Đã sao lưu CSDL ra " + f.toAbsolutePath() + " (" + size + " byte)");
            return new SaoLuu(id, ten, size, LocalDateTime.now().withNano(0).toString(), null, null);
        }
    }

    /** Tác vụ định kỳ hằng đêm (không gắn Admin). */
    public void tuDong() {
        try {
            tao(null);
        } catch (Exception e) {
            LogService.get().error("Sao lưu tự động thất bại", e);
        }
    }

    public List<SaoLuu> ds() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT b.ma_ban_sao_luu, b.ten_file, COALESCE(b.dung_luong, 0), b.thoi_diem_sao_luu, "
                    + "COALESCE(q.ho_va_ten, 'Tự động'), b.ket_qua_kiem_tra FROM ban_sao_luu b "
                    + "LEFT JOIN quan_tri_vien q ON q.ma_quan_tri_vien = b.ma_quan_tri_vien ORDER BY b.ma_ban_sao_luu DESC",
                    rs -> new SaoLuu(rs.getInt(1), rs.getString(2), rs.getLong(3), Sql.tg(rs.getTimestamp(4)), rs.getString(5),
                            rs.getString(6)));
        }
    }

    public List<PhucHoi> dsPhucHoi() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT p.ma_phuc_hoi, p.ma_ban_sao_luu, b.ten_file, p.su_co, p.thoi_diem_phuc_hoi, q.ho_va_ten, p.ket_qua "
                    + "FROM phuc_hoi p JOIN ban_sao_luu b ON b.ma_ban_sao_luu = p.ma_ban_sao_luu "
                    + "JOIN quan_tri_vien q ON q.ma_quan_tri_vien = p.ma_quan_tri_vien ORDER BY p.ma_phuc_hoi DESC",
                    rs -> new PhucHoi(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), Sql.tg(rs.getTimestamp(5)),
                            rs.getString(6), rs.getString(7)));
        }
    }

    private static Path file(Connection c, int id) throws SQLException {
        String ten = Sql.chuoi(c, "SELECT ten_file FROM ban_sao_luu WHERE ma_ban_sao_luu = ?", id);
        if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy bản sao lưu");
        if (!ten.matches("[A-Za-z0-9._-]+")) throw nghiepVu("Tên file sao lưu không hợp lệ");
        return THU_MUC.resolve(ten);
    }

    /** Đọc manifest và đối chiếu số dòng, SHA-256 của từng bảng; trả về null nếu hợp lệ, ngược lại lý do lỗi. */
    private static String doiChieu(Path f, List<String> bangHienTai, Map<String, Long> soDong) {
        if (!Files.exists(f)) return "Không còn file " + f.getFileName();
        try (ZipFile z = new ZipFile(f.toFile())) {
            ZipEntry m = z.getEntry("manifest.txt");
            if (m == null) return "Thiếu manifest.txt";
            Map<String, String[]> ds = new LinkedHashMap<>();
            for (String l : new String(z.getInputStream(m).readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (l.isBlank() || l.startsWith("#")) continue;
                String[] p = l.split("\t");
                ds.put(p[0], p);
            }
            for (String b : bangHienTai) if (!ds.containsKey(b)) return "Bản sao lưu thiếu bảng " + b;
            for (String[] p : ds.values()) {
                ZipEntry e = z.getEntry(p[0] + ".copy");
                if (e == null) return "Thiếu dữ liệu bảng " + p[0];
                Dem d = new Dem(OutputStream.nullOutputStream());
                try (InputStream in = z.getInputStream(e)) {
                    in.transferTo(d);
                }
                if (d.dong != Long.parseLong(p[1])) return "Bảng " + p[0] + " sai số dòng";
                if (!HexFormat.of().formatHex(d.md.digest()).equals(p[2])) return "Bảng " + p[0] + " sai mã băm SHA-256";
                if (soDong != null) soDong.put(p[0], d.dong);
            }
            return null;
        } catch (Exception e) {
            return "File hỏng: " + e.getMessage();
        }
    }

    /** Admin kiểm tra bản sao lưu, ghi kết quả Hợp lệ / Lỗi. */
    public String kiemTra(int maAdmin, int id) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Path f = file(c, id);
            String loi = doiChieu(f, bang(c), null);
            Sql.capNhat(c, "UPDATE ban_sao_luu SET ket_qua_kiem_tra = ? WHERE ma_ban_sao_luu = ?", loi == null ? "Hợp lệ" : "Lỗi", id);
            QuanTriService.nhatKy(c, maAdmin, "Kiểm tra sao lưu", null, f.getFileName() + ": " + (loi == null ? "Hợp lệ" : loi));
            return loi == null ? "Hợp lệ: đủ " + bang(c).size() + " bảng, số dòng và mã băm khớp" : "Lỗi: " + loi;
        }
    }

    /**
     * MOD-07-06: chỉ dùng bản đã kiểm tra Hợp lệ. Trong một giao dịch: tắt kiểm tra khóa ngoại tạm thời
     * (session_replication_role = replica, cần quyền superuser), xóa và nạp lại từng bảng, đặt lại sequence.
     * Ghi bảng phuc_hoi (sự cố, thời điểm, kết quả) và nhật ký.
     */
    public synchronized String phucHoi(int maAdmin, YeuCauPhucHoi y) throws SQLException {
        if (y.suCo() == null || y.suCo().isBlank()) throw new AppException(ErrorCode.E_VALIDATION, "Mô tả sự cố cần phục hồi");
        Path f;
        int qtv;
        Map<String, Long> soDong = new LinkedHashMap<>();
        try (Connection c = Database.ketNoi()) {
            qtv = QuanTriService.quanTriVien(c, maAdmin);
            if (Sql.so(c, "SELECT 1 FROM ban_sao_luu WHERE ma_ban_sao_luu = ? AND ket_qua_kiem_tra = 'Hợp lệ'", y.banSaoLuuId()) == null) {
                throw nghiepVu("Chỉ phục hồi từ bản sao lưu đã kiểm tra Hợp lệ");
            }
            f = file(c, y.banSaoLuuId());
            String loi = doiChieu(f, bang(c), soDong);
            if (loi != null) throw nghiepVu("Bản sao lưu không còn hợp lệ: " + loi);
        }
        String ketQua;
        try (Connection c = Database.ketNoi(); ZipFile z = new ZipFile(f.toFile())) {
            c.setAutoCommit(false);
            try {
                CopyManager cm = c.unwrap(PGConnection.class).getCopyAPI();
                try (Statement st = c.createStatement()) {
                    st.execute("SET LOCAL session_replication_role = replica");
                }
                int n = 0;
                long dong = 0;
                for (Map.Entry<String, Long> e : soDong.entrySet()) {
                    String b = e.getKey();
                    if (GIU_NGUYEN.contains(b) || !b.matches("[a-z_0-9]+")) continue;
                    try (Statement st = c.createStatement()) {
                        st.executeUpdate("DELETE FROM " + b);
                    }
                    try (InputStream in = z.getInputStream(z.getEntry(b + ".copy"))) {
                        dong += cm.copyIn("COPY " + b + " FROM STDIN", in);
                    }
                    n++;
                }
                List<String[]> seq = Sql.ds(c, "SELECT table_name, column_name FROM information_schema.columns WHERE table_schema = 'public' "
                        + "AND column_default LIKE 'nextval%'", rs -> new String[]{rs.getString(1), rs.getString(2)});
                for (String[] s : seq) {
                    if (GIU_NGUYEN.contains(s[0])) continue;
                    try (Statement st = c.createStatement()) {
                        st.execute("SELECT setval(pg_get_serial_sequence('" + s[0] + "', '" + s[1] + "'), COALESCE((SELECT MAX(" + s[1]
                                + ") FROM " + s[0] + "), 0) + 1, false)");
                    }
                }
                c.commit();
                ketQua = "Thành công: nạp lại " + n + " bảng, " + dong + " dòng";
            } catch (SQLException | IOException e) {
                c.rollback();
                ketQua = "Lỗi: " + e.getMessage();
            }
        } catch (IOException e) {
            ketQua = "Lỗi: " + e.getMessage();
        }
        try (Connection c = Database.ketNoi()) {
            Sql.capNhat(c, "INSERT INTO phuc_hoi (ma_ban_sao_luu, ma_quan_tri_vien, su_co, ket_qua) VALUES (?, ?, ?, ?)",
                    y.banSaoLuuId(), qtv, y.suCo().trim(), ketQua.length() > 255 ? ketQua.substring(0, 255) : ketQua);
            QuanTriService.nhatKy(c, maAdmin, "Phục hồi dữ liệu", null, f.getFileName() + ": " + ketQua);
        }
        LogService.get().info("Phục hồi từ " + f.getFileName() + ": " + ketQua);
        if (ketQua.startsWith("Lỗi")) throw new AppException(ErrorCode.E_BUSINESS, "Phục hồi thất bại, dữ liệu giữ nguyên. " + ketQua);
        return ketQua;
    }
}