package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/** Một client đang kết nối. Phiên đăng nhập (tài khoản, vai trò) gắn với kết nối này. */
public class ClientSession {
    private static final AtomicInteger DEM = new AtomicInteger();

    private final int id = DEM.incrementAndGet();
    private final Socket socket;
    private final BufferedWriter out;
    private final LocalDateTime ketNoiLuc = LocalDateTime.now();
    private final AtomicInteger soYeuCau = new AtomicInteger();

    private volatile Integer maTaiKhoan;
    private volatile String tenDangNhap;
    private volatile String vaiTro;
    private volatile Integer maPhien;

    public ClientSession(Socket socket) throws IOException {
        this.socket = socket;
        this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    /** Gửi 1 thông điệp (1 dòng JSON). Đồng bộ để RESPONSE và EVENT không chen nhau. */
    public synchronized void send(Message m) throws IOException {
        String dong = Json.toLine(m);
        GoiTin.get().gui(this, dong);
        out.write(dong);
        out.write('\n');
        out.flush();
    }

    public void dangNhap(int maTaiKhoan, String tenDangNhap, String vaiTro, int maPhien) {
        this.maTaiKhoan = maTaiKhoan;
        this.tenDangNhap = tenDangNhap;
        this.vaiTro = vaiTro;
        this.maPhien = maPhien;
    }

    public void dangXuat() {
        maTaiKhoan = null;
        tenDangNhap = null;
        vaiTro = null;
        maPhien = null;
    }

    public boolean daDangNhap() { return maTaiKhoan != null; }

    public void close() {
        try { socket.close(); } catch (IOException ignored) { }
    }

    public int getId() { return id; }
    public Socket getSocket() { return socket; }
    public String getDiaChi() { return socket.getInetAddress().getHostAddress() + ":" + socket.getPort(); }
    public String getIp() { return socket.getInetAddress().getHostAddress(); }
    /** Đầu socket phía server của kết nối này (IP:cổng). */
    public String getDiaChiServer() { return socket.getLocalAddress().getHostAddress() + ":" + socket.getLocalPort(); }
    public LocalDateTime getKetNoiLuc() { return ketNoiLuc; }
    public int tangSoYeuCau() { return soYeuCau.incrementAndGet(); }
    public int getSoYeuCau() { return soYeuCau.get(); }
    public Integer getMaTaiKhoan() { return maTaiKhoan; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getVaiTro() { return vaiTro; }
    public Integer getMaPhien() { return maPhien; }
}