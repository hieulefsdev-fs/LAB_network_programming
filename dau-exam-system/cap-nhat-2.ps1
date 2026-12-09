# Cập nhật 2: server hiện IP máy, socket phục vụ, socket từng client và nhật ký gói tin nhận / gửi.
# Chạy: powershell -ExecutionPolicy Bypass -File "đường dẫn\cap-nhat-2.ps1"
# File cũ bị ghi đè được chép sang thư mục backup-truoc-cap-nhat-<giờ> cạnh dự án.
$ErrorActionPreference = "Stop"
$root = "D:\HocTap_DAU\Ky7DAU_code\LapTrinhMang\dau-exam-system"
if (-not (Test-Path (Join-Path $root "pom.xml"))) {
    Write-Host "Không thấy $root\pom.xml - kiểm tra lại đường dẫn dự án" -ForegroundColor Red
    exit 1
}
$bk = Join-Path (Split-Path $root) ("backup-truoc-cap-nhat-" + (Get-Date -Format "yyyyMMdd-HHmmss"))
$utf8 = New-Object System.Text.UTF8Encoding($false)
$script:dem = 0
function W($rel, $text) {
    $p = Join-Path $root $rel
    if (Test-Path $p) {
        $b = Join-Path $bk $rel
        New-Item -ItemType Directory -Force -Path (Split-Path $b) | Out-Null
        Copy-Item $p $b
    }
    New-Item -ItemType Directory -Force -Path (Split-Path $p) | Out-Null
    [IO.File]::WriteAllText($p, $text.Replace("`r`n", "`n"), $utf8)
    $script:dem++
}
W "dau-client\src\main\java\vn\edu\dau\exam\client\net\TcpClient.java" @'
package vn.edu.dau.exam.client.net;

import vn.edu.dau.exam.client.log.ClientLog;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.common.protocol.MessageType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Kết nối TCP tới server. Mỗi thông điệp là 1 dòng JSON.
 * Luồng "tcp-reader" đọc liên tục: RESPONSE được ghép với request theo id, EVENT chuyển cho listener.
 */
public final class TcpClient {
    public static final int TIMEOUT_GIAY = 10;
    private static final TcpClient INSTANCE = new TcpClient();

    private final Map<String, CompletableFuture<Message>> choPhanHoi = new ConcurrentHashMap<>();
    private final List<Consumer<Message>> suKien = new CopyOnWriteArrayList<>();
    private final AtomicLong dem = new AtomicLong();
    private final Object khoaGhi = new Object();
    private volatile Socket socket;
    private volatile BufferedWriter out;
    private volatile Runnable khiMatKetNoi;
    private String host;
    private int port;

    private TcpClient() {}

    public static TcpClient get() { return INSTANCE; }

    public synchronized void ketNoi(String host, int port) throws IOException {
        dong();
        Socket s = new Socket();
        s.connect(new InetSocketAddress(host, port), 5000);
        s.setTcpNoDelay(true);
        s.setKeepAlive(true);
        this.host = host;
        this.port = port;
        out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
        socket = s;
        Thread t = new Thread(() -> docLienTuc(s, in), "tcp-reader");
        t.setDaemon(true);
        t.start();
        ClientLog.get().info("Đã kết nối tới " + diaChi());
    }

    public boolean daKetNoi(String host, int port) {
        return daKetNoi() && host.equals(this.host) && port == this.port;
    }

    public boolean daKetNoi() {
        Socket s = socket;
        return s != null && !s.isClosed();
    }

    public String diaChi() { return host + ":" + port; }

    /** Đầu socket phía client (IP:cổng do hệ điều hành cấp), để đối chiếu với tab Server. */
    public String socketCucBo() {
        Socket s = socket;
        return s == null ? "-" : s.getLocalAddress().getHostAddress() + ":" + s.getLocalPort();
    }

    /** Gửi request và chờ response (tối đa 10 giây). Không gọi trên luồng giao diện. */
    public Message gui(String action, Object data) throws IOException {
        if (!daKetNoi()) throw new IOException("Chưa kết nối tới server");
        String id = "c-" + dem.incrementAndGet();
        Message req = Message.request(id, action, data);
        String line = Json.toLine(req);
        CompletableFuture<Message> f = new CompletableFuture<>();
        choPhanHoi.put(id, f);
        long t0 = System.nanoTime();
        try {
            synchronized (khoaGhi) {
                out.write(line);
                out.write('\n');
                out.flush();
            }
            ClientLog.get().gui(req, line);
            Message res = f.get(TIMEOUT_GIAY, TimeUnit.SECONDS);
            ClientLog.get().nhan(res, (System.nanoTime() - t0) / 1_000_000);
            return res;
        } catch (TimeoutException e) {
            ClientLog.get().loi(action, id, "E_TIMEOUT", "Server không phản hồi sau " + TIMEOUT_GIAY + " giây");
            throw new IOException("Server không phản hồi sau " + TIMEOUT_GIAY + " giây");
        } catch (ExecutionException e) {
            throw new IOException("Mất kết nối tới server");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Đã hủy yêu cầu");
        } finally {
            choPhanHoi.remove(id);
        }
    }

    private void docLienTuc(Socket s, BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) xuLy(line);
        } catch (IOException ignored) {
            // socket bị đóng
        }
        choPhanHoi.values().forEach(f -> f.completeExceptionally(new IOException("Mất kết nối")));
        if (s != socket) {                           // do mình chủ động đóng (đăng xuất / kết nối lại)
            ClientLog.get().info("Đã ngắt kết nối " + s.getRemoteSocketAddress());
            return;
        }
        socket = null;
        ClientLog.get().loi(null, null, "E_CONN", "Mất kết nối tới server " + diaChi());
        Runnable r = khiMatKetNoi;
        if (r != null) r.run();
    }

    private void xuLy(String line) {
        Message m;
        try {
            m = Json.fromLine(line);
        } catch (Exception e) {
            ClientLog.get().loi(null, null, "E_JSON", "Server gửi dữ liệu không phải JSON: "
                    + (line.length() > 200 ? line.substring(0, 200) : line));
            return;
        }
        if (m.getType() == MessageType.EVENT) {
            ClientLog.get().suKien(m);
            suKien.forEach(l -> l.accept(m));
            return;
        }
        CompletableFuture<Message> f = m.getId() == null ? null : choPhanHoi.get(m.getId());
        if (f != null) f.complete(m);
        else ClientLog.get().loi(m.getAction(), m.getId(), m.getErrorCode(), "Phản hồi không khớp request: " + m.getMessage());
    }

    public void dong() {
        Socket s = socket;
        socket = null;
        if (s == null) return;
        try { s.close(); } catch (IOException ignored) { }
    }

    public void setKhiMatKetNoi(Runnable r) { khiMatKetNoi = r; }

    public void langSuKien(Consumer<Message> l) { suKien.add(l); }

    public void boLangSuKien(Consumer<Message> l) { suKien.remove(l); }
}
'@
W "dau-client\src\main\java\vn\edu\dau\exam\client\ui\MainFrame.java" @'
package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.client.net.TcpClient;
import vn.edu.dau.exam.common.AppInfo;
import vn.edu.dau.exam.common.action.AuthActions;
import vn.edu.dau.exam.common.action.SysActions;
import vn.edu.dau.exam.common.action.TbActions;
import vn.edu.dau.exam.common.dto.TbDto;
import vn.edu.dau.exam.common.dto.auth.DangNhapResponse;
import vn.edu.dau.exam.common.protocol.Message;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Cửa sổ chính sau khi đăng nhập: menu chức năng theo vai trò, thanh trạng thái kết nối. */
public class MainFrame extends JFrame {
    private static final String TRANG_CHU = "Trang chủ";

    private final DangNhapResponse tk;
    private final CardLayout the = new CardLayout();
    private final JPanel noiDung = new JPanel(the);
    private final JLabel ketNoi = new JLabel();
    private final JLabel ping = new JLabel(" ");
    private final Timer hen = new Timer(15_000, e -> kiemTraPing());
    private final Map<String, JPanel> manHinh = new HashMap<>();
    private final Consumer<Message> ngheSuKien = m -> SwingUtilities.invokeLater(() -> suKien(m));
    private final ThongBaoPanel thongBao = new ThongBaoPanel(n -> capNhatChuaDoc(n), this::chonMenu);
    private JList<String> menu;
    private int chuaDoc;
    private boolean dangDong;

    public MainFrame(DangNhapResponse tk) {
        super(AppInfo.TEN_HE_THONG + " - " + ten(tk) + " (" + ChucNang.tenVaiTro(tk.vaiTro()) + ")");
        this.tk = tk;
        setJMenuBar(taoMenu());

        DefaultListModel<String> ds = new DefaultListModel<>();
        ds.addElement(TRANG_CHU);
        noiDung.add(trangChu(), TRANG_CHU);
        for (String cn : ChucNang.theoVaiTro(tk.vaiTro())) ds.addElement(cn);
        ds.addElement(ChucNang.THONG_BAO);
        manHinh.put(ChucNang.THONG_BAO, thongBao);
        noiDung.add(thongBao, ChucNang.THONG_BAO);
        menu = new JList<>(ds);
        menu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menu.setFixedCellHeight(32);
        menu.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
                if (ChucNang.THONG_BAO.equals(v) && chuaDoc > 0) v = v + " (" + chuaDoc + " mới)";
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, sel, f);
                c.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
                return c;
            }
        });
        menu.setSelectedIndex(0);
        menu.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menu.getSelectedValue() != null) moManHinh(menu.getSelectedValue());
        });
        JScrollPane trai = new JScrollPane(menu);
        trai.setPreferredSize(new Dimension(220, 0));

        JPanel thanh = new JPanel(new GridLayout(1, 3));
        thanh.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        thanh.add(ketNoi);
        thanh.add(new JLabel(tk.tenDangNhap() + " - " + ChucNang.tenVaiTro(tk.vaiTro()), SwingConstants.CENTER));
        ping.setHorizontalAlignment(SwingConstants.RIGHT);
        thanh.add(ping);

        JPanel goc = new JPanel(new BorderLayout());
        goc.add(trai, BorderLayout.WEST);
        goc.add(noiDung, BorderLayout.CENTER);
        goc.add(thanh, BorderLayout.SOUTH);
        setContentPane(goc);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { thoat(); }
        });
        TcpClient.get().setKhiMatKetNoi(() -> SwingUtilities.invokeLater(this::matKetNoi));
        TcpClient.get().langSuKien(ngheSuKien);
        daKetNoi(true);
        hen.start();
        kiemTraPing();
        thongBao.taiLai();
    }

    /** Tạo màn hình lần đầu khi chọn, những lần sau chỉ tải lại dữ liệu. */
    private void moManHinh(String ten) {
        if (!TRANG_CHU.equals(ten) && !manHinh.containsKey(ten)) {
            JPanel p = ChucNang.manHinh(ten);
            if (p == null) p = dangXayDung(ten);
            manHinh.put(ten, p);
            noiDung.add(p, ten);
        }
        the.show(noiDung, ten);
        if (manHinh.get(ten) instanceof ManHinh m) m.taiLai();
    }

    /** EVENT do server đẩy về (không phải trả lời cho request nào). */
    private void suKien(Message m) {
        if (dangDong) return;
        if (TbActions.EVENT_THONG_BAO.equals(m.getEvent())) {
            TbDto tb = m.dataAs(TbDto.class);
            capNhatChuaDoc(chuaDoc + 1);
            Ui.toast(tb.tieuDe(), tb.noiDung());
            if (thongBao.isShowing()) thongBao.taiLai();
            return;
        }
        if (AuthActions.EVENT_BUOC_DANG_XUAT.equals(m.getEvent())) {
            dangDong = true;
            hen.stop();
            JOptionPane.showMessageDialog(this, m.getData().path("lyDo").asText("Phiên đăng nhập đã kết thúc")
                    + ".\nLiên hệ Admin nếu cần hỗ trợ.", "Bị đăng xuất", JOptionPane.WARNING_MESSAGE);
            veDangNhap();
            return;
        }
        // Các EVENT khác (phát mã, kết thúc bài, giám sát) chuyển cho màn hình đã mở
        for (JPanel p : manHinh.values()) {
            if (p instanceof NgheSuKien n) n.suKien(m);
        }
    }

    void chonMenu(String ten) {
        menu.setSelectedValue(ten, true);
    }

    private void capNhatChuaDoc(int n) {
        chuaDoc = n;
        if (menu != null) menu.repaint();
    }

    private static String ten(DangNhapResponse tk) {
        return tk.hoTen() == null ? tk.tenDangNhap() : tk.hoTen();
    }

    private JMenuBar taoMenu() {
        JMenu ht = new JMenu("Hệ thống");
        JMenuItem nk = new JMenuItem("Nhật ký client");
        nk.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        nk.addActionListener(e -> ClientLogDialog.mo(this));
        JMenuItem dx = new JMenuItem("Đăng xuất");
        dx.addActionListener(e -> dangXuat());
        JMenuItem th = new JMenuItem("Thoát");
        th.addActionListener(e -> thoat());
        ht.add(nk);
        ht.addSeparator();
        ht.add(dx);
        ht.add(th);
        JMenuBar mb = new JMenuBar();
        mb.add(ht);
        return mb;
    }

    private JPanel trangChu() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel chao = new JLabel("Xin chào " + ten(tk));
        chao.setFont(chao.getFont().deriveFont(Font.BOLD, 20f));
        p.add(chao);
        p.add(new JLabel("Tài khoản: " + tk.tenDangNhap() + " (mã " + tk.maTaiKhoan() + ")"));
        p.add(new JLabel("Vai trò: " + ChucNang.tenVaiTro(tk.vaiTro())));
        p.add(new JLabel("Đăng nhập lúc (giờ server): " + tk.gioServer().replace('T', ' ').substring(0, Math.min(19, tk.gioServer().length()))));
        p.add(new JLabel("Chọn chức năng ở menu bên trái."));
        JPanel bao = new JPanel(new BorderLayout());
        bao.add(p, BorderLayout.NORTH);
        return bao;
    }

    private JPanel dangXayDung(String ten) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel t = new JLabel(ten);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 18f));
        p.add(t, BorderLayout.NORTH);
        JLabel s = new JLabel("Chức năng đang được xây dựng.", SwingConstants.CENTER);
        s.setForeground(Ui.XAM);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    private void daKetNoi(boolean ok) {
        ketNoi.setForeground(ok ? Ui.XANH : Ui.DO);
        ketNoi.setText(ok ? "● Socket " + TcpClient.get().socketCucBo() + " → server " + TcpClient.get().diaChi()
                : "● Mất kết nối " + TcpClient.get().diaChi());
    }

    private void kiemTraPing() {
        long t0 = System.currentTimeMillis();
        Ui.goi(null, SysActions.PING, null,
                res -> ping.setText("Ping " + (System.currentTimeMillis() - t0) + " ms"),
                loi -> ping.setText("Ping lỗi: " + loi));
    }

    private void matKetNoi() {
        if (dangDong) return;
        hen.stop();
        daKetNoi(false);
        JOptionPane.showMessageDialog(this, "Mất kết nối tới server " + TcpClient.get().diaChi()
                + ".\nVui lòng đăng nhập lại.", "Mất kết nối", JOptionPane.WARNING_MESSAGE);
        veDangNhap();
    }

    private void dangXuat() {
        Ui.goi(this, AuthActions.DANG_XUAT, null, res -> veDangNhap(), loi -> veDangNhap());
    }

    private void veDangNhap() {
        dong();
        new LoginFrame().setVisible(true);
    }

    private void thoat() {
        if (JOptionPane.showConfirmDialog(this, "Đăng xuất và thoát chương trình?", "Thoát",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (!TcpClient.get().daKetNoi()) System.exit(0);
        Ui.goi(this, AuthActions.DANG_XUAT, null, res -> System.exit(0), loi -> System.exit(0));
    }

    private void dong() {
        dangDong = true;
        hen.stop();
        TcpClient.get().setKhiMatKetNoi(null);
        TcpClient.get().boLangSuKien(ngheSuKien);
        TcpClient.get().dong();
        dispose();
    }
}
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\core\ClientHandler.java" @'
package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.log.LogService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Luồng phục vụ 1 client: đọc từng dòng JSON, gọi dispatcher, gửi RESPONSE. */
public class ClientHandler implements Runnable {
    private final ClientSession s;

    public ClientHandler(ClientSession s) { this.s = s; }

    @Override
    public void run() {
        LogService log = LogService.get();
        log.log("INFO", s.getIp(), null, null, null, null, null, null, "Client kết nối " + s.getDiaChi(), null);
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getSocket().getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                s.tangSoYeuCau();
                GoiTin.get().nhan(s, line);
                Message res;
                if (line.length() > Json.MAX_CHARS) {
                    res = Message.error(null, null, ErrorCode.E_JSON, "Thông điệp quá lớn");
                    log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, "ERROR", "E_JSON", null, "Thông điệp quá lớn", null);
                } else {
                    Message req;
                    try {
                        req = Json.fromLine(line);
                    } catch (IOException e) {
                        req = null;
                    }
                    if (req == null) {
                        res = Message.error(null, null, ErrorCode.E_JSON, "Không đọc được JSON");
                        log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, "ERROR", "E_JSON", null,
                                "Không đọc được JSON", line.length() > 300 ? line.substring(0, 300) + "..." : line);
                    } else {
                        res = RequestDispatcher.get().dispatch(s, req);
                    }
                }
                s.send(res);
                ConnectionManager.get().thayDoi();
            }
            log.log("INFO", s.getIp(), s.getTenDangNhap(), null, null, null, null, null, "Client ngắt kết nối " + s.getDiaChi(), null);
        } catch (IOException e) {
            log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, null, null, null,
                    "Mất kết nối bất thường " + s.getDiaChi() + ": " + e.getMessage(), null);
        } finally {
            vn.edu.dau.exam.server.mod07_quantri.service.AuthService.ketThucPhien(s.getMaPhien());
            s.close();
            ConnectionManager.get().remove(s);
        }
    }
}
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\core\ClientSession.java" @'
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
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\core\GoiTin.java" @'
package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.server.log.LogService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Nhật ký gói tin đi qua socket: mỗi gói là 1 dòng chuỗi JSON (UTF-8, kết thúc bằng '\n').
 * File (ảnh minh họa, dữ liệu Excel) cũng đi trong gói dưới dạng chuỗi Base64 / danh sách dòng.
 * Dùng cho tab Server để thể hiện: nhận gói từ client -> xử lý -> gửi kết quả về.
 */
public final class GoiTin {
    /** chieu: NHẬN (client -> server) hoặc GỬI (server -> client). */
    public record Dong(LocalDateTime luc, String chieu, String socketClient, String loai, String ten, int soByte,
                       String noiDung) {}

    private static final int TOI_DA = 500;
    private static final Pattern LOAI = Pattern.compile("\"type\"\\s*:\\s*\"(\\w+)\"");
    private static final Pattern TEN = Pattern.compile("\"(?:action|event)\"\\s*:\\s*\"(\\w+)\"");
    private static final GoiTin INSTANCE = new GoiTin();

    private final ArrayDeque<Dong> ganDay = new ArrayDeque<>();
    private final List<Consumer<Dong>> listeners = new CopyOnWriteArrayList<>();
    private final AtomicLong goiNhan = new AtomicLong(), byteNhan = new AtomicLong();
    private final AtomicLong goiGui = new AtomicLong(), byteGui = new AtomicLong();

    private GoiTin() {}

    public static GoiTin get() { return INSTANCE; }

    public void addListener(Consumer<Dong> l) { listeners.add(l); }

    public void nhan(ClientSession s, String dong) { ghi(s, "NHẬN", dong, goiNhan, byteNhan); }

    public void gui(ClientSession s, String dong) { ghi(s, "GỬI", dong, goiGui, byteGui); }

    private void ghi(ClientSession s, String chieu, String dong, AtomicLong dem, AtomicLong tongByte) {
        int n = dong.getBytes(StandardCharsets.UTF_8).length + 1;          // + ký tự xuống dòng
        dem.incrementAndGet();
        tongByte.addAndGet(n);
        String loai = tim(LOAI, dong), ten = tim(TEN, dong);
        String nd = LogService.che(dong);
        if (nd.length() > 400) nd = nd.substring(0, 400) + "... (" + n + " byte)";
        Dong d = new Dong(LocalDateTime.now(), chieu, s.getDiaChi(), loai, ten, n, nd);
        synchronized (ganDay) {
            ganDay.addLast(d);
            if (ganDay.size() > TOI_DA) ganDay.removeFirst();
        }
        for (Consumer<Dong> l : listeners) {
            try { l.accept(d); } catch (RuntimeException ignored) { }
        }
    }

    private static String tim(Pattern p, String s) {
        Matcher m = p.matcher(s.length() > 300 ? s.substring(0, 300) : s);
        return m.find() ? m.group(1) : "";
    }

    public List<Dong> ganDay() {
        synchronized (ganDay) {
            return new ArrayList<>(ganDay);
        }
    }

    public String thongKe() {
        return "Đã nhận " + goiNhan.get() + " gói (" + byteNhan.get() + " byte), đã gửi " + goiGui.get() + " gói ("
                + byteGui.get() + " byte)";
    }
}
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\core\TcpServer.java" @'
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
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\gui\ServerTab.java" @'
package vn.edu.dau.exam.server.gui;

import vn.edu.dau.exam.server.core.ClientSession;
import vn.edu.dau.exam.server.core.ConnectionManager;
import vn.edu.dau.exam.server.core.GoiTin;
import vn.edu.dau.exam.server.core.TcpServer;
import vn.edu.dau.exam.server.log.LogRecord;
import vn.edu.dau.exam.server.log.LogService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tab Server: IP của máy server, socket đang lắng nghe, bật / tắt server, client đang kết nối (mỗi client một socket),
 * gói tin nhận / gửi qua socket và thống kê yêu cầu theo action.
 */
class ServerTab extends JPanel {
    private static final int SO_GOI_HIEN = 300;
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final TcpServer server;
    private final JTextField txtPort;
    private final JButton btnStart = new JButton("Khởi động");
    private final JButton btnStop = new JButton("Dừng");
    private final JLabel lblTrangThai = new JLabel();
    private final JLabel lblSoClient = new JLabel();
    private final JLabel lblIp = new JLabel();
    private final JLabel lblSocket = new JLabel();
    private final JLabel lblGoiTin = new JLabel(" ");
    private final DefaultTableModel mdClient = new DefaultTableModel(
            new String[]{"ID", "Socket client (IP:cổng)", "Socket server (IP:cổng)", "Tài khoản", "Vai trò", "Kết nối lúc",
                    "Số gói nhận"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel mdThongKe = new DefaultTableModel(
            new String[]{"Action", "Số yêu cầu", "Số lỗi"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel mdGoi = new DefaultTableModel(
            new String[]{"Thời điểm", "Chiều", "Socket client", "Loại", "Action / Event", "Byte", "Nội dung gói (chuỗi JSON)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblClient = new JTable(mdClient);

    ServerTab(TcpServer server, int port, String thongTinCsdl) {
        super(new BorderLayout(8, 8));
        this.server = server;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtPort = new JTextField(String.valueOf(port), 6);
        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        dong1.add(new JLabel("Cổng TCP:"));
        dong1.add(txtPort);
        dong1.add(btnStart);
        dong1.add(btnStop);
        lblTrangThai.setFont(lblTrangThai.getFont().deriveFont(Font.BOLD));
        dong1.add(lblTrangThai);
        dong1.add(lblSoClient);
        dong1.add(new JLabel("   CSDL: " + thongTinCsdl));
        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        lblIp.setFont(lblIp.getFont().deriveFont(Font.BOLD));
        lblSocket.setFont(lblSocket.getFont().deriveFont(Font.BOLD));
        dong2.add(lblIp);
        dong2.add(lblSocket);
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);
        add(top, BorderLayout.NORTH);

        JPanel pnClient = new JPanel(new BorderLayout(4, 4));
        pnClient.setBorder(BorderFactory.createTitledBorder("Client đang kết nối (mỗi client một socket, một luồng phục vụ)"));
        tblClient.setAutoCreateRowSorter(true);
        Ui.doRongCot(tblClient, 35, 150, 150, 90, 90, 110, 80);
        pnClient.add(new JScrollPane(tblClient), BorderLayout.CENTER);
        JButton btnNgat = new JButton("Ngắt client đã chọn");
        JPanel pnNgat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnNgat.add(btnNgat);
        pnClient.add(pnNgat, BorderLayout.SOUTH);

        JPanel pnTk = new JPanel(new BorderLayout());
        pnTk.setBorder(BorderFactory.createTitledBorder("Thống kê yêu cầu theo action"));
        JTable tblTk = new JTable(mdThongKe);
        tblTk.setAutoCreateRowSorter(true);
        pnTk.add(new JScrollPane(tblTk), BorderLayout.CENTER);

        JPanel pnGoi = new JPanel(new BorderLayout(4, 4));
        pnGoi.setBorder(BorderFactory.createTitledBorder("Gói tin qua socket: NHẬN = client gửi yêu cầu, GỬI = server trả kết quả / đẩy sự kiện"));
        JTable tblGoi = new JTable(mdGoi);
        Ui.doRongCot(tblGoi, 95, 55, 140, 80, 160, 55, 700);
        tblGoi.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                if (!sel) {
                    Object chieu = t.getModel().getValueAt(t.convertRowIndexToModel(r), 1);
                    comp.setForeground("NHẬN".equals(chieu) ? new Color(0x1565C0) : new Color(0x2E7D32));
                }
                return comp;
            }
        });
        pnGoi.add(lblGoiTin, BorderLayout.NORTH);
        pnGoi.add(new JScrollPane(tblGoi), BorderLayout.CENTER);

        JSplitPane tren = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnClient, pnTk);
        tren.setResizeWeight(0.7);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tren, pnGoi);
        split.setResizeWeight(0.45);
        add(split, BorderLayout.CENTER);

        btnStart.addActionListener(e -> khoiDong());
        btnStop.addActionListener(e -> {
            server.stop();
            capNhat();
        });
        btnNgat.addActionListener(e -> ngatClient());

        for (GoiTin.Dong d : GoiTin.get().ganDay()) themGoi(d);
        GoiTin.get().addListener(d -> SwingUtilities.invokeLater(() -> themGoi(d)));
        ConnectionManager.get().addListener(() -> SwingUtilities.invokeLater(this::capNhat));
        new Timer(2000, e -> capNhat()).start();
        capNhat();
    }

    private void themGoi(GoiTin.Dong d) {
        mdGoi.insertRow(0, new Object[]{d.luc().format(GIO), d.chieu(), d.socketClient(), d.loai(), d.ten(), d.soByte(), d.noiDung()});
        if (mdGoi.getRowCount() > SO_GOI_HIEN) mdGoi.removeRow(mdGoi.getRowCount() - 1);
        lblGoiTin.setText(GoiTin.get().thongKe());
    }

    void khoiDong() {
        try {
            int p = Integer.parseInt(txtPort.getText().trim());
            server.start(p);
        } catch (NumberFormatException ex) {
            Ui.loi(this, "Cổng phải là số");
        } catch (Exception ex) {
            LogService.get().error("Không mở được cổng " + txtPort.getText(), ex);
            Ui.loi(this, "Không mở được cổng " + txtPort.getText() + ": " + ex.getMessage());
        }
        capNhat();
    }

    private void ngatClient() {
        int row = tblClient.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) mdClient.getValueAt(tblClient.convertRowIndexToModel(row), 0);
        for (ClientSession s : ConnectionManager.get().all()) {
            if (s.getId() == id) {
                LogService.get().log("WARN", s.getIp(), s.getTenDangNhap(), null, null, null, null, null,
                        "Quản trị server ngắt kết nối " + s.getDiaChi(), null);
                s.close();
            }
        }
    }

    private void capNhat() {
        boolean chay = server.isRunning();
        lblTrangThai.setText(chay ? "● Đang chạy" : "● Đã dừng");
        lblTrangThai.setForeground(chay ? Ui.XANH : Ui.DO);
        btnStart.setEnabled(!chay);
        btnStop.setEnabled(chay);
        txtPort.setEnabled(!chay);
        lblIp.setText("IP máy server: " + String.join(", ", TcpServer.ipMay()));
        lblSocket.setText(chay ? "   Socket phục vụ (ServerSocket): " + server.diaChiLangNghe() + " - client kết nối tới <IP máy server>:"
                + server.getPort() : "   Socket phục vụ: chưa mở");

        List<ClientSession> ds = ConnectionManager.get().all();
        lblSoClient.setText("   Số client: " + ds.size());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM");
        mdClient.setRowCount(0);
        for (ClientSession s : ds) {
            mdClient.addRow(new Object[]{s.getId(), s.getDiaChi(), s.getDiaChiServer(), s.getTenDangNhap(), s.getVaiTro(),
                    s.getKetNoiLuc().format(f), s.getSoYeuCau()});
        }

        Map<String, int[]> tk = new TreeMap<>();
        for (LogRecord r : LogService.get().ganDay()) {
            if (r.action() == null) continue;
            int[] v = tk.computeIfAbsent(r.action(), k -> new int[2]);
            v[0]++;
            if ("ERROR".equals(r.trangThai())) v[1]++;
        }
        mdThongKe.setRowCount(0);
        tk.forEach((a, v) -> mdThongKe.addRow(new Object[]{a, v[0], v[1]}));
    }
}
'@

Write-Host ""
Write-Host "Đã ghi $script:dem file vào $root" -ForegroundColor Green
if (Test-Path $bk) { Write-Host "Bản cũ của các file bị ghi đè nằm ở $bk" -ForegroundColor Yellow }
Write-Host "Tiếp theo: đóng server + client đang chạy, rồi chạy: mvn -B -q clean package" -ForegroundColor Cyan
