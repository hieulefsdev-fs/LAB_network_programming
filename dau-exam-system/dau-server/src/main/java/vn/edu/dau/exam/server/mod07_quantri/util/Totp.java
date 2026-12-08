package vn.edu.dau.exam.server.mod07_quantri.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

/** Mã xác thực 2 lớp TOTP (RFC 6238: HMAC-SHA1, 30 giây, 6 chữ số) dùng với Google / Microsoft Authenticator. */
public final class Totp {
    private static final String BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Totp() {}

    /** Khóa bí mật 160 bit dạng Base32. */
    public static String taoKhoa() {
        byte[] b = new byte[20];
        RANDOM.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        int buffer = 0, bits = 0;
        for (byte x : b) {
            buffer = (buffer << 8) | (x & 0xff);
            bits += 8;
            while (bits >= 5) {
                sb.append(BASE32.charAt((buffer >> (bits - 5)) & 31));
                bits -= 5;
            }
        }
        if (bits > 0) sb.append(BASE32.charAt((buffer << (5 - bits)) & 31));
        return sb.toString();
    }

    private static byte[] giaiMa(String s) {
        String k = s.replace("=", "").replace(" ", "").toUpperCase();
        ByteBuffer out = ByteBuffer.allocate(k.length() * 5 / 8);
        int buffer = 0, bits = 0;
        for (char ch : k.toCharArray()) {
            int v = BASE32.indexOf(ch);
            if (v < 0) throw new IllegalArgumentException("Khóa Base32 không hợp lệ");
            buffer = (buffer << 5) | v;
            bits += 5;
            if (bits >= 8) {
                out.put((byte) (buffer >> (bits - 8)));
                bits -= 8;
            }
        }
        return out.array();
    }

    public static String ma(String khoa, long buoc) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(giaiMa(khoa), "HmacSHA1"));
            byte[] h = mac.doFinal(ByteBuffer.allocate(8).putLong(buoc).array());
            int o = h[h.length - 1] & 0xf;
            int bin = ((h[o] & 0x7f) << 24) | ((h[o + 1] & 0xff) << 16) | ((h[o + 2] & 0xff) << 8) | (h[o + 3] & 0xff);
            return String.format("%06d", bin % 1_000_000);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Chấp nhận lệch ±1 bước (30 giây) do đồng hồ điện thoại. */
    public static boolean dung(String khoa, String ma) {
        if (khoa == null || ma == null || !ma.trim().matches("\\d{6}")) return false;
        long buoc = System.currentTimeMillis() / 30_000;
        for (long d = -1; d <= 1; d++) {
            if (ma(khoa, buoc + d).equals(ma.trim())) return true;
        }
        return false;
    }

    public static String uri(String tenDangNhap, String khoa) {
        return "otpauth://totp/DAU%20Exam:" + tenDangNhap + "?secret=" + khoa + "&issuer=DAU%20Exam&digits=6&period=30";
    }
}