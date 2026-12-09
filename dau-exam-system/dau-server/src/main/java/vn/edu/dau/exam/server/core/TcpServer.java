package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.server.log.LogService;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Mở cổng TCP, nhận kết nối, mỗi client chạy trên một luồng (virtual thread). */
public class TcpServer {
    private volatile ServerSocket serverSocket;
    private volatile ExecutorService pool;
    private volatile int port;

    public synchronized void start(int port) throws IOException {
        if (isRunning()) return;
        this.port = port;
        serverSocket = new ServerSocket(port);
        pool = Executors.newVirtualThreadPerTaskExecutor();
        Thread t = new Thread(this::acceptLoop, "tcp-accept");
        t.start();
        LogService.get().info("Server đang lắng nghe cổng TCP " + port + " - ServerSocket " + diaChiLangNghe()
                + " - IP máy server: " + String.join(", ", ipMay()));
    }

    private void acceptLoop() {
        ServerSocket ss = serverSocket;
        while (ss != null && !ss.isClosed()) {
            try {
                Socket socket = ss.accept();
                socket.setTcpNoDelay(true);
                ClientSession s = new ClientSession(socket);
                ConnectionManager.get().add(s);
                pool.submit(new ClientHandler(s));
            } catch (SocketException e) {
                break; // serverSocket đã đóng khi dừng server
            } catch (IOException e) {
                LogService.get().error("Lỗi khi nhận kết nối", e);
            }
        }
    }

    public synchronized void stop() {
        if (!isRunning()) return;
        try { serverSocket.close(); } catch (IOException ignored) { }
        serverSocket = null;
        ConnectionManager.get().dongTatCa();
        pool.shutdownNow();
        LogService.get().info("Server đã dừng (cổng " + port + ")");
    }

    /** Socket lắng nghe: 0.0.0.0:cổng nghĩa là nhận kết nối trên mọi card mạng của máy. */
    public String diaChiLangNghe() {
        ServerSocket ss = serverSocket;
        return ss == null ? "-" : ss.getInetAddress().getHostAddress() + ":" + ss.getLocalPort();
    }

    /** Các địa chỉ IPv4 của máy server (client trong mạng LAN dùng các IP này để kết nối). */
    public static List<String> ipMay() {
        List<String> ds = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address) ds.add(a.getHostAddress());
                }
            }
        } catch (IOException ignored) {
            // không đọc được card mạng
        }
        ds.add("127.0.0.1");
        return ds;
    }

    public boolean isRunning() { return serverSocket != null && !serverSocket.isClosed(); }
    public int getPort() { return port; }
}