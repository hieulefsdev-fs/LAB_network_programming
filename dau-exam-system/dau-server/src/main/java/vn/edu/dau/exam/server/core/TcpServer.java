package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.server.log.LogService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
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
        LogService.get().info("Server đang lắng nghe cổng TCP " + port);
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

    public boolean isRunning() { return serverSocket != null && !serverSocket.isClosed(); }
    public int getPort() { return port; }
}