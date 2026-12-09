# Cập nhật 3: Admin thêm từng tài khoản lẻ (nút "Thêm tài khoản..."), ngoài import Excel.
# Chạy: powershell -ExecutionPolicy Bypass -File "đường dẫn\cap-nhat-3.ps1"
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
W "dau-client\src\main\java\vn\edu\dau\exam\client\ui\ad\TaiKhoanPanel.java" @'
package vn.edu.dau.exam.client.ui.ad;

import vn.edu.dau.exam.client.ui.Bang;
import vn.edu.dau.exam.client.ui.ChucNang;
import vn.edu.dau.exam.client.ui.ManHinh;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.client.util.XlsxDoc;
import vn.edu.dau.exam.common.action.AdActions;
import vn.edu.dau.exam.common.dto.AdDto;
import vn.edu.dau.exam.common.dto.AdDto.DatLaiMatKhau;
import vn.edu.dau.exam.common.dto.AdDto.DotImport;
import vn.edu.dau.exam.common.dto.AdDto.HaiLop;
import vn.edu.dau.exam.common.dto.AdDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.AdDto.ImportTk;
import vn.edu.dau.exam.common.dto.AdDto.ImportYeuCau;
import vn.edu.dau.exam.common.dto.AdDto.MatKhauCap;
import vn.edu.dau.exam.common.dto.AdDto.TaiKhoan;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Admin - MOD-07-02 import tài khoản từ Excel, MOD-07-03 khóa / mở khóa / đặt lại mật khẩu, xác thực 2 lớp. */
public class TaiKhoanPanel extends JPanel implements ManHinh {
    static final List<String> TIEU_DE = List.of("Tên đăng nhập", "Mật khẩu (trống = tự sinh)", "Email", "Vai trò", "Mã số",
            "Họ và tên", "Lớp (SV) / Ký hiệu khoa (Khoa, Coi thi)", "Chức vụ / Học hàm");

    private final JTextField tuKhoa = new JTextField(16);
    private final JComboBox<String> vaiTro = new JComboBox<>();
    private final Bang<TaiKhoan> model = new Bang<>(new String[]{"Tên đăng nhập", "Vai trò", "Họ tên", "Mã số", "Email", "Trạng thái",
            "Khóa tạm đến", "2 lớp", "Sai", "Kết nối"}, TaiKhoan::tenDangNhap, t -> ChucNang.tenVaiTro(t.vaiTro()),
            t -> t.hoTen() == null ? "" : t.hoTen(), t -> t.maSo() == null ? "" : t.maSo(), t -> t.email() == null ? "" : t.email(),
            TaiKhoan::trangThai, t -> Ui.tg(t.khoaTamDen()), t -> t.bat2Lop() ? "Bật" : "", TaiKhoan::soLanSai,
            t -> t.online() ? "Online" : "");
    private final JTable bang = new JTable(model);

    public TaiKhoanPanel() {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        vaiTro.addItem("Tất cả vai trò");
        for (String v : AdDto.VAI_TRO) vaiTro.addItem(ChucNang.tenVaiTro(v));
        JPanel n1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n1.add(new JLabel("Tìm:"));
        n1.add(tuKhoa);
        n1.add(vaiTro);
        n1.add(Ui.nut("Tìm", this::taiLai));
        tuKhoa.addActionListener(e -> taiLai());
        n1.add(Ui.nut("Thêm tài khoản...", this::them));
        n1.add(Ui.nut("Import từ Excel...", this::importExcel));
        n1.add(Ui.nut("Tải file mẫu", this::fileMau));
        n1.add(Ui.nut("Lịch sử import", this::lichSu));
        JPanel n2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        n2.add(Ui.nut("Khóa", () -> khoa(true)));
        n2.add(Ui.nut("Mở khóa", () -> khoa(false)));
        n2.add(Ui.nut("Đặt lại mật khẩu...", this::datLai));
        n2.add(Ui.nut("Tắt xác thực 2 lớp", this::tat2Lop));
        n2.add(Ui.nut("Xác thực 2 lớp của tôi...", this::bat2Lop));
        n2.add(Ui.nut("Xuất .json", () -> Ui.xuatJson(this, "tai-khoan", model.tatCa())));
        JPanel tren = new JPanel(new BorderLayout());
        tren.add(n1, BorderLayout.NORTH);
        tren.add(n2, BorderLayout.SOUTH);
        Ui.rongCot(bang, 110, 130, 170, 90, 170, 80, 130, 50, 40, 60);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(new JLabel("Không xóa tài khoản: khóa khi cần dừng sử dụng. Mọi thao tác của Admin đều được ghi nhật ký."), BorderLayout.SOUTH);
    }

    @Override
    public void taiLai() {
        int i = vaiTro.getSelectedIndex();
        Map<String, Object> d = new HashMap<>();
        d.put("tuKhoa", tuKhoa.getText());
        d.put("vaiTro", i <= 0 ? null : AdDto.VAI_TRO.get(i - 1));
        Ui.goi(this, AdActions.TAI_KHOAN_DS, d, r -> model.dat(Ui.ds(r, TaiKhoan.class)), null);
    }

    private TaiKhoan chon() {
        TaiKhoan t = model.get(bang.getSelectedRow());
        if (t == null) Ui.loi(this, "Chọn tài khoản");
        return t;
    }

    /** Thêm một tài khoản lẻ; cùng quy tắc kiểm tra với import Excel. */
    private void them() {
        JTextField ten = new JTextField(18), mk = new JTextField(18), email = new JTextField(18), maSo = new JTextField(18),
                hoTen = new JTextField(18), lopKhoa = new JTextField(18), chucVu = new JTextField(18);
        JComboBox<String> vt = new JComboBox<>();
        for (String v : AdDto.VAI_TRO) vt.addItem(ChucNang.tenVaiTro(v));
        vt.setSelectedItem(ChucNang.tenVaiTro("SINH_VIEN"));
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Tên đăng nhập (*)"));
        p.add(ten);
        p.add(new JLabel("Mật khẩu (trống = tự sinh)"));
        p.add(mk);
        p.add(new JLabel("Vai trò (*)"));
        p.add(vt);
        p.add(new JLabel("Mã số (*)"));
        p.add(maSo);
        p.add(new JLabel("Họ và tên (*)"));
        p.add(hoTen);
        p.add(new JLabel("Email"));
        p.add(email);
        p.add(new JLabel("Lớp (SV) / Ký hiệu khoa (Khoa, Coi thi)"));
        p.add(lopKhoa);
        p.add(new JLabel("Chức vụ / Học hàm"));
        p.add(chucVu);
        if (JOptionPane.showConfirmDialog(this, p, "Thêm tài khoản", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String vaiTro = AdDto.VAI_TRO.get(vt.getSelectedIndex());
        Ui.goi(this, AdActions.THEM_TAI_KHOAN, new ImportTk(0, ten.getText(), mk.getText(), email.getText(), vaiTro, maSo.getText(),
                hoTen.getText(), lopKhoa.getText(), chucVu.getText()), r -> {
            String cap = r.getData() == null ? "" : r.getData().path("matKhau").asText("");
            if (cap.isEmpty()) {
                Ui.thongBao(this, r.getMessage());
            } else {
                JTextField f = new JTextField(cap, 20);
                f.setEditable(false);
                JOptionPane.showMessageDialog(this, new Object[]{r.getMessage() + ". Mật khẩu được sinh:", f,
                        "Gửi cho người dùng qua kênh an toàn."}, "Đã thêm tài khoản", JOptionPane.INFORMATION_MESSAGE);
            }
            tuKhoa.setText(ten.getText().trim());
            this.vaiTro.setSelectedIndex(0);
            taiLai();
        }, null);
    }

    private void khoa(boolean khoa) {
        TaiKhoan t = chon();
        if (t == null) return;
        if (khoa && JOptionPane.showConfirmDialog(this, "Khóa tài khoản " + t.tenDangNhap() + "? Phiên đang mở sẽ bị đóng.",
                "Khóa tài khoản", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Ui.goi(this, AdActions.KHOA_TAI_KHOAN, Map.of("maTaiKhoan", t.maTaiKhoan(), "khoa", khoa), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }

    private void datLai() {
        TaiKhoan t = chon();
        if (t == null) return;
        String mk = JOptionPane.showInputDialog(this, "Mật khẩu mới cho " + t.tenDangNhap() + " (để trống = sinh ngẫu nhiên):",
                "Đặt lại mật khẩu", JOptionPane.QUESTION_MESSAGE);
        if (mk == null) return;
        Ui.goi(this, AdActions.DAT_LAI_MAT_KHAU, new DatLaiMatKhau(t.maTaiKhoan(), mk), r -> {
            JTextField f = new JTextField(r.getData().path("matKhau").asText(), 20);
            f.setEditable(false);
            JOptionPane.showMessageDialog(this, new Object[]{"Mật khẩu mới của " + t.tenDangNhap() + ":", f,
                    "Gửi cho người dùng qua kênh an toàn."}, "Đã đặt lại mật khẩu", JOptionPane.INFORMATION_MESSAGE);
            taiLai();
        }, null);
    }

    private void tat2Lop() {
        TaiKhoan t = chon();
        if (t == null) return;
        Ui.goi(this, AdActions.TAT_2_LOP, Map.of("maTaiKhoan", t.maTaiKhoan()), r -> {
            Ui.thongBao(this, r.getMessage());
            taiLai();
        }, null);
    }

    /** Bật xác thực 2 lớp cho tài khoản Admin đang dùng: hiện khóa, nhập mã 6 số để xác nhận. */
    private void bat2Lop() {
        Ui.goi(this, AdActions.BAT_2_LOP, null, r -> {
            HaiLop h = r.dataAs(HaiLop.class);
            JTextField khoa = new JTextField(h.khoaBiMat(), 36);
            khoa.setEditable(false);
            JTextField uri = new JTextField(h.uri(), 36);
            uri.setEditable(false);
            JTextField ma = new JTextField(8);
            JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
            p.add(new JLabel("1. Mở Google Authenticator / Microsoft Authenticator, chọn thêm tài khoản bằng khóa thiết lập:"));
            p.add(khoa);
            p.add(new JLabel("   (hoặc dùng URI otpauth bên dưới để tạo mã QR)"));
            p.add(uri);
            p.add(new JLabel("2. Nhập mã 6 số ứng dụng hiển thị:"));
            p.add(ma);
            if (JOptionPane.showConfirmDialog(this, p, "Bật xác thực 2 lớp", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            Ui.goi(this, AdActions.XAC_NHAN_2_LOP, Map.of("ma", ma.getText().trim()), r2 -> {
                Ui.thongBao(this, r2.getMessage());
                taiLai();
            }, null);
        }, null);
    }

    private static String o(List<String> r, int i) { return i < r.size() && r.get(i) != null ? r.get(i).trim() : ""; }

    /** Cột vai trò chấp nhận mã (SINH_VIEN) hoặc tên hiển thị (Sinh viên). */
    private static String vaiTro(String s) {
        for (String v : AdDto.VAI_TRO) {
            if (v.equalsIgnoreCase(s) || ChucNang.tenVaiTro(v).equalsIgnoreCase(s)) return v;
        }
        return s.toUpperCase(Locale.ROOT);
    }

    private void importExcel() {
        Ui.goi(this, AdActions.HOC_KY_DS, null, r -> {
            List<HocKy> hk = Ui.ds(r, HocKy.class);
            if (hk.isEmpty()) {
                Ui.loi(this, "Chưa có học kỳ");
                return;
            }
            HocKy chon = (HocKy) JOptionPane.showInputDialog(this, "Import tài khoản cho học kỳ:", "Import tài khoản",
                    JOptionPane.QUESTION_MESSAGE, null, hk.toArray(), hk.get(0));
            if (chon == null) return;
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Excel .xlsx", "xlsx"));
            if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
            Path f = fc.getSelectedFile().toPath();
            List<ImportTk> ds = new ArrayList<>();
            try {
                List<List<String>> rows = XlsxDoc.doc(f);
                for (int i = 1; i < rows.size(); i++) {
                    List<String> x = rows.get(i);
                    if (x.stream().allMatch(s -> s == null || s.isBlank())) continue;
                    ds.add(new ImportTk(i + 1, o(x, 0), o(x, 1), o(x, 2), vaiTro(o(x, 3)), o(x, 4), o(x, 5), o(x, 6), o(x, 7)));
                }
            } catch (Exception e) {
                Ui.loi(this, "Không đọc được file Excel: " + e.getMessage());
                return;
            }
            if (ds.isEmpty()) {
                Ui.loi(this, "File không có dòng dữ liệu (dòng 1 là tiêu đề)");
                return;
            }
            Ui.goi(this, AdActions.IMPORT, new ImportYeuCau(chon.hocKyId(), f.getFileName().toString(), ds),
                    r2 -> ketQuaImport(r2.dataAs(ImportKetQua.class)), null);
        }, null);
    }

    private void ketQuaImport(ImportKetQua k) {
        StringBuilder sb = new StringBuilder("Đợt import " + k.dotImportId() + ": tạo " + k.soThanhCong() + "/" + k.soDong()
                + " tài khoản, " + k.loi().size() + " dòng lỗi.\n");
        for (LoiDong l : k.loi()) sb.append("  Dòng ").append(l.dong()).append(": ").append(l.lyDo()).append('\n');
        if (!k.matKhau().isEmpty()) sb.append("\nMật khẩu được sinh tự động (lưu lại để gửi người dùng):\n");
        for (MatKhauCap m : k.matKhau()) sb.append("  ").append(m.tenDangNhap()).append(": ").append(m.matKhau()).append('\n');
        JTextArea t = new JTextArea(sb.toString(), 16, 60);
        t.setEditable(false);
        Object[] nut = k.matKhau().isEmpty() ? new Object[]{"Đóng"} : new Object[]{"Lưu mật khẩu ra Excel", "Đóng"};
        int chon = JOptionPane.showOptionDialog(this, new JScrollPane(t), "Kết quả import", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, nut, nut[0]);
        if (!k.matKhau().isEmpty() && chon == 0) {
            Path f = Ui.chonFileXuat(this, "mat-khau-cap-moi", "xlsx");
            if (f != null) {
                List<List<String>> ds = new ArrayList<>();
                ds.add(List.of("Tên đăng nhập", "Mật khẩu"));
                for (MatKhauCap m : k.matKhau()) ds.add(List.of(m.tenDangNhap(), m.matKhau()));
                try {
                    XlsxDoc.ghi(f, ds);
                    Ui.thongBao(this, "Đã lưu " + f.toAbsolutePath());
                } catch (Exception e) {
                    Ui.loi(this, "Không lưu được: " + e.getMessage());
                }
            }
        }
        taiLai();
    }

    private void fileMau() {
        Path f = Ui.chonFileXuat(this, "mau-import-tai-khoan", "xlsx");
        if (f == null) return;
        try {
            XlsxDoc.ghi(f, List.of(TIEU_DE,
                    List.of("sv10", "", "sv10@dau.edu.vn", "SINH_VIEN", "2351220010", "Nguyễn Văn Mười", "23CT1", ""),
                    List.of("gv05", "", "gv05@dau.edu.vn", "Giảng viên", "GV05", "Trần Thị Năm", "", "ThS."),
                    List.of("coithi05", "Matkhau@123", "", "COI_THI", "CT05", "Lê Văn Sáu", "CNTT", "")));
            Ui.thongBao(this, "Đã tạo file mẫu\n" + f.toAbsolutePath() + "\nVai trò: ADMIN, GIANG_VIEN, KHAO_THI, KHOA, COI_THI, "
                    + "DAO_TAO, SINH_VIEN (hoặc tên tiếng Việt)");
        } catch (Exception e) {
            Ui.loi(this, "Không tạo được: " + e.getMessage());
        }
    }

    private void lichSu() {
        Ui.goi(this, AdActions.DOT_IMPORT_DS, null, r -> {
            Bang<DotImport> m = new Bang<>(new String[]{"Đợt", "Học kỳ", "File", "Số dòng", "Thành công", "Lỗi", "Người import",
                    "Thời điểm"}, DotImport::dotImportId, DotImport::hocKy, DotImport::tenFile, DotImport::soDong,
                    DotImport::soThanhCong, DotImport::soDongLoi, DotImport::nguoi, d -> Ui.tg(d.thoiDiem()));
            m.dat(Ui.ds(r, DotImport.class));
            Ui.moBang(this, "Lịch sử import tài khoản", new JTable(m), 900, 350);
        }, null);
    }
}
'@
W "dau-common\src\main\java\vn\edu\dau\exam\common\action\AdActions.java" @'
package vn.edu.dau.exam.common.action;

/** MOD-07 Quản trị hệ thống (Admin). */
public final class AdActions {
    public static final String TAI_KHOAN_DS = "AD_TAI_KHOAN_DS";
    public static final String THEM_TAI_KHOAN = "AD_THEM_TAI_KHOAN";
    public static final String KHOA_TAI_KHOAN = "AD_KHOA_TAI_KHOAN";
    public static final String DAT_LAI_MAT_KHAU = "AD_DAT_LAI_MAT_KHAU";
    public static final String HOC_KY_DS = "AD_HOC_KY_DS";
    public static final String IMPORT = "AD_IMPORT";
    public static final String DOT_IMPORT_DS = "AD_DOT_IMPORT_DS";
    public static final String NHAT_KY_DS = "AD_NHAT_KY_DS";
    public static final String CANH_BAO_DS = "AD_CANH_BAO_DS";
    public static final String CANH_BAO_XU_LY = "AD_CANH_BAO_XU_LY";
    public static final String PHIEN_DS = "AD_PHIEN_DS";
    public static final String PHIEN_KHOA = "AD_PHIEN_KHOA";
    public static final String SAO_LUU_DS = "AD_SAO_LUU_DS";
    public static final String SAO_LUU_TAO = "AD_SAO_LUU_TAO";
    public static final String SAO_LUU_KIEM_TRA = "AD_SAO_LUU_KIEM_TRA";
    public static final String PHUC_HOI = "AD_PHUC_HOI";
    public static final String PHUC_HOI_DS = "AD_PHUC_HOI_DS";
    public static final String BAT_2_LOP = "AD_BAT_2_LOP";
    public static final String XAC_NHAN_2_LOP = "AD_XAC_NHAN_2_LOP";
    public static final String TAT_2_LOP = "AD_TAT_2_LOP";

    private AdActions() {}
}
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\mod07_quantri\controller\QuanTriController.java" @'
package vn.edu.dau.exam.server.mod07_quantri.controller;

import vn.edu.dau.exam.common.action.AdActions;
import vn.edu.dau.exam.common.dto.AdDto;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.core.RequestDispatcher;
import vn.edu.dau.exam.server.core.Tham;
import vn.edu.dau.exam.server.mod07_quantri.service.QuanTriService;
import vn.edu.dau.exam.server.mod07_quantri.service.SaoLuuService;

import java.util.Map;

/** Đăng ký action AD_* (MOD-07-02 .. 07-06). Chỉ ADMIN. */
public final class QuanTriController {
    private static final String AD = "ADMIN";

    private QuanTriController() {}

    public static void dangKy(RequestDispatcher d, SaoLuuService sl) {
        QuanTriService qt = new QuanTriService();

        d.register(AdActions.TAI_KHOAN_DS, (s, req) -> Message.ok(req, null,
                qt.dsTaiKhoan(Tham.chuoi(req, "tuKhoa"), Tham.chuoi(req, "vaiTro"))), AD);
        d.register(AdActions.THEM_TAI_KHOAN, (s, req) -> {
            AdDto.ImportTk r = Tham.dto(req, AdDto.ImportTk.class);
            String mk = qt.themTaiKhoan(s.getMaTaiKhoan(), s.getIp(), r);
            return Message.ok(req, "Đã thêm tài khoản " + r.tenDangNhap().trim(), mk == null ? Map.of() : Map.of("matKhau", mk));
        }, AD);
        d.register(AdActions.KHOA_TAI_KHOAN, (s, req) -> Message.ok(req, qt.khoa(s.getMaTaiKhoan(), s.getIp(),
                Tham.so(req, "maTaiKhoan"), Boolean.parseBoolean(Tham.chuoi(req, "khoa"))), null), AD);
        d.register(AdActions.DAT_LAI_MAT_KHAU, (s, req) -> Message.ok(req, "Đã đặt lại mật khẩu", Map.of("matKhau",
                qt.datLaiMatKhau(s.getMaTaiKhoan(), s.getIp(), Tham.dto(req, AdDto.DatLaiMatKhau.class)))), AD);
        d.register(AdActions.HOC_KY_DS, (s, req) -> Message.ok(req, null, qt.dsHocKy()), AD);
        d.register(AdActions.IMPORT, (s, req) -> Message.ok(req, "Đã import tài khoản",
                qt.importTaiKhoan(s.getMaTaiKhoan(), s.getIp(), Tham.dto(req, AdDto.ImportYeuCau.class))), AD);
        d.register(AdActions.DOT_IMPORT_DS, (s, req) -> Message.ok(req, null, qt.dsDotImport()), AD);

        d.register(AdActions.NHAT_KY_DS, (s, req) -> Message.ok(req, null, qt.dsNhatKy(Tham.chuoi(req, "tuKhoa"))), AD);
        d.register(AdActions.CANH_BAO_DS, (s, req) -> Message.ok(req, null, qt.dsCanhBao()), AD);
        d.register(AdActions.CANH_BAO_XU_LY, (s, req) -> Message.ok(req, qt.xuLyCanhBao(s.getMaTaiKhoan(), s.getIp(),
                Tham.dto(req, AdDto.XuLyCanhBao.class)), null), AD);
        d.register(AdActions.PHIEN_DS, (s, req) -> Message.ok(req, null, qt.dsPhien()), AD);
        d.register(AdActions.PHIEN_KHOA, (s, req) -> Message.ok(req, qt.khoaPhien(s.getMaTaiKhoan(), s.getIp(),
                Tham.so(req, "phienId")), null), AD);

        d.register(AdActions.SAO_LUU_DS, (s, req) -> Message.ok(req, null, sl.ds()), AD);
        d.register(AdActions.SAO_LUU_TAO, (s, req) -> Message.ok(req, "Đã sao lưu", sl.tao(s.getMaTaiKhoan())), AD);
        d.register(AdActions.SAO_LUU_KIEM_TRA, (s, req) -> Message.ok(req, sl.kiemTra(s.getMaTaiKhoan(), Tham.so(req, "id")), null), AD);
        d.register(AdActions.PHUC_HOI, (s, req) -> Message.ok(req, sl.phucHoi(s.getMaTaiKhoan(),
                Tham.dto(req, AdDto.YeuCauPhucHoi.class)), null), AD);
        d.register(AdActions.PHUC_HOI_DS, (s, req) -> Message.ok(req, null, sl.dsPhucHoi()), AD);

        d.register(AdActions.BAT_2_LOP, (s, req) -> Message.ok(req, null, qt.bat2Lop(s.getMaTaiKhoan())), AD);
        d.register(AdActions.XAC_NHAN_2_LOP, (s, req) -> {
            qt.xacNhan2Lop(s.getMaTaiKhoan(), s.getIp(), Tham.chuoi(req, "ma"));
            return Message.ok(req, "Đã bật xác thực 2 lớp. Lần đăng nhập sau cần nhập mã trên điện thoại", null);
        }, AD);
        d.register(AdActions.TAT_2_LOP, (s, req) -> {
            qt.tat2Lop(s.getMaTaiKhoan(), s.getIp(), Tham.so(req, "maTaiKhoan"));
            return Message.ok(req, "Đã tắt xác thực 2 lớp", null);
        }, AD);
    }
}
'@
W "dau-server\src\main\java\vn\edu\dau\exam\server\mod07_quantri\service\QuanTriService.java" @'
package vn.edu.dau.exam.server.mod07_quantri.service;

import org.mindrot.jbcrypt.BCrypt;
import vn.edu.dau.exam.common.dto.AdDto;
import vn.edu.dau.exam.common.dto.AdDto.CanhBao;
import vn.edu.dau.exam.common.dto.AdDto.DotImport;
import vn.edu.dau.exam.common.dto.AdDto.HaiLop;
import vn.edu.dau.exam.common.dto.AdDto.ImportKetQua;
import vn.edu.dau.exam.common.dto.AdDto.ImportTk;
import vn.edu.dau.exam.common.dto.AdDto.ImportYeuCau;
import vn.edu.dau.exam.common.dto.AdDto.MatKhauCap;
import vn.edu.dau.exam.common.dto.AdDto.NhatKy;
import vn.edu.dau.exam.common.dto.AdDto.Phien;
import vn.edu.dau.exam.common.dto.AdDto.TaiKhoan;
import vn.edu.dau.exam.common.dto.KtDto.HocKy;
import vn.edu.dau.exam.common.dto.NhDto.LoiDong;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.server.core.AppException;
import vn.edu.dau.exam.server.core.ConnectionManager;
import vn.edu.dau.exam.server.core.SuKien;
import vn.edu.dau.exam.server.db.Database;
import vn.edu.dau.exam.server.db.Sql;
import vn.edu.dau.exam.server.mod07_quantri.dao.TaiKhoanDao;
import vn.edu.dau.exam.server.mod07_quantri.util.Totp;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** MOD-07-02 import tài khoản, 07-03 khóa / mở khóa / đặt lại mật khẩu, 07-04 nhật ký và cảnh báo, xác thực 2 lớp. */
public class QuanTriService {
    private static final String KY_TU_MK = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final TaiKhoanDao dao = new TaiKhoanDao();

    private static AppException loi(String s) { return new AppException(ErrorCode.E_VALIDATION, s); }

    private static AppException nghiepVu(String s) { return new AppException(ErrorCode.E_BUSINESS, s); }

    public static int quanTriVien(Connection c, int maTk) throws SQLException {
        Integer q = Sql.so(c, "SELECT ma_quan_tri_vien FROM quan_tri_vien WHERE ma_tai_khoan = ?", maTk);
        if (q == null) throw new AppException(ErrorCode.E_FORBIDDEN, "Tài khoản chưa có hồ sơ quản trị viên");
        return q;
    }

    /** Ghi nhật ký thao tác của Admin (MOD-07-03 bước 3). Nhật ký chỉ ghi thêm. */
    public static void nhatKy(Connection c, int maTk, String hanhDong, String ip, String chiTiet) throws SQLException {
        new TaiKhoanDao().ghiNhatKy(c, maTk, hanhDong, ip, chiTiet);
    }

    private static String taoMatKhau() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) sb.append(KY_TU_MK.charAt(RANDOM.nextInt(KY_TU_MK.length())));
        return sb.toString();
    }

    // ---------- Tài khoản ----------
    public List<TaiKhoan> dsTaiKhoan(String tuKhoa, String vaiTro) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT t.ma_tai_khoan, t.ten_dang_nhap, t.vai_tro, COALESCE(gv.ho_va_ten, kt.ho_va_ten, kh.ho_va_ten, "
                    + "ct.ho_va_ten, dt.ho_va_ten, sv.ho_va_ten, qt.ho_va_ten), COALESCE(gv.ma_so_giang_vien, kt.ma_so_can_bo, "
                    + "kh.ma_so_can_bo, ct.ma_so_can_bo, dt.ma_so_can_bo, sv.ma_so_sinh_vien, qt.ma_so_can_bo), t.email, t.trang_thai, "
                    + "t.khoa_tam_den, t.bat_xac_thuc_2_lop, t.so_lan_sai FROM tai_khoan t "
                    + "LEFT JOIN giang_vien gv ON gv.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN can_bo_khao_thi kt ON kt.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN can_bo_khoa kh ON kh.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN can_bo_coi_thi ct ON ct.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN can_bo_dao_tao dt ON dt.ma_tai_khoan = t.ma_tai_khoan LEFT JOIN sinh_vien sv ON sv.ma_tai_khoan = t.ma_tai_khoan "
                    + "LEFT JOIN quan_tri_vien qt ON qt.ma_tai_khoan = t.ma_tai_khoan "
                    + "WHERE (? = '' OR t.vai_tro = ?) AND (? = '' OR lower(t.ten_dang_nhap) LIKE ? OR lower(COALESCE(gv.ho_va_ten, "
                    + "kt.ho_va_ten, kh.ho_va_ten, ct.ho_va_ten, dt.ho_va_ten, sv.ho_va_ten, qt.ho_va_ten, '')) LIKE ? "
                    + "OR lower(COALESCE(sv.ma_so_sinh_vien, '')) LIKE ?) ORDER BY t.vai_tro, t.ten_dang_nhap LIMIT 1000",
                    rs -> new TaiKhoan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getString(7), Sql.tg(rs.getTimestamp(8)), rs.getBoolean(9), rs.getInt(10),
                            SuKien.dangOnline(rs.getInt(1))),
                    vaiTro == null ? "" : vaiTro, vaiTro == null ? "" : vaiTro, k, "%" + k + "%", "%" + k + "%", "%" + k + "%");
        }
    }

    /**
     * Admin thêm một tài khoản lẻ (ngoài đợt import), cùng quy tắc kiểm tra với import.
     * Trả về mật khẩu sinh tự động nếu để trống, ngược lại null.
     */
    public String themTaiKhoan(int maAdmin, String ip, ImportTk r) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            quanTriVien(c, maAdmin);
            String mk = taoTaiKhoan(c, null, r);
            nhatKy(c, maAdmin, "Thêm tài khoản", ip, r.tenDangNhap().trim() + " (" + r.vaiTro() + ")");
            c.commit();
            return mk;
        }
    }

    /** Đổi trạng thái Hoạt động / Khóa (không xóa tài khoản). Khóa thì đóng các phiên đang mở. */
    public String khoa(int maAdmin, String ip, int maTk, boolean khoa) throws SQLException {
        if (maTk == maAdmin && khoa) throw nghiepVu("Không tự khóa tài khoản đang dùng");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            if (khoa) {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Khóa' WHERE ma_tai_khoan = ?", maTk);
                Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() "
                        + "WHERE ma_tai_khoan = ? AND trang_thai = 'Hoạt động'", maTk);
            } else {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Hoạt động', so_lan_sai = 0, khoa_tam_den = NULL WHERE ma_tai_khoan = ?", maTk);
            }
            nhatKy(c, maAdmin, khoa ? "Khóa tài khoản" : "Mở khóa tài khoản", ip, ten);
            c.commit();
            if (khoa) ConnectionManager.get().buocDangXuat(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk,
                    "Tài khoản đã bị Admin khóa");
            return (khoa ? "Đã khóa " : "Đã mở khóa ") + ten;
        }
    }

    /** Lưu giá trị băm mới; để trống thì sinh mật khẩu ngẫu nhiên và trả về cho Admin. */
    public String datLaiMatKhau(int maAdmin, String ip, AdDto.DatLaiMatKhau d) throws SQLException {
        String mk = d.matKhauMoi() == null || d.matKhauMoi().isBlank() ? taoMatKhau() : d.matKhauMoi();
        if (mk.length() < 6 || mk.length() > 72) throw loi("Mật khẩu từ 6 đến 72 ký tự");
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", d.maTaiKhoan());
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            Sql.capNhat(c, "UPDATE tai_khoan SET mat_khau_bam = ?, so_lan_sai = 0, khoa_tam_den = NULL WHERE ma_tai_khoan = ?",
                    BCrypt.hashpw(mk, BCrypt.gensalt(10)), d.maTaiKhoan());
            nhatKy(c, maAdmin, "Đặt lại mật khẩu", ip, ten);
            return mk;
        }
    }

    // ---------- MOD-07-02 Import ----------
    public List<HocKy> dsHocKy() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT ma_hoc_ky, ten_hoc_ky || ' ' || nam_hoc, ngay_bat_dau, ngay_ket_thuc FROM hoc_ky ORDER BY ngay_bat_dau DESC",
                    rs -> new HocKy(rs.getInt(1), rs.getString(2), rs.getDate(3).toLocalDate(), rs.getDate(4).toLocalDate()));
        }
    }

    public List<DotImport> dsDotImport() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT d.ma_dot_import, h.ten_hoc_ky || ' ' || h.nam_hoc, d.ten_file_excel, d.so_dong, d.so_tao_thanh_cong, "
                    + "d.so_dong_loi, q.ho_va_ten, d.thoi_diem_import FROM dot_import d JOIN hoc_ky h ON h.ma_hoc_ky = d.ma_hoc_ky "
                    + "JOIN quan_tri_vien q ON q.ma_quan_tri_vien = d.ma_quan_tri_vien ORDER BY d.ma_dot_import DESC",
                    rs -> new DotImport(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5), rs.getInt(6),
                            rs.getString(7), Sql.tg(rs.getTimestamp(8))));
        }
    }

    /**
     * Tạo đợt import, đọc từng dòng: kiểm tra trùng tên đăng nhập, mã số; tạo tài khoản và hồ sơ theo vai trò.
     * Mỗi dòng một savepoint nên dòng lỗi không ảnh hưởng dòng khác. Ghi số dòng, số tạo thành công, số lỗi.
     */
    public ImportKetQua importTaiKhoan(int maAdmin, String ip, ImportYeuCau y) throws SQLException {
        if (y.ds() == null || y.ds().isEmpty()) throw loi("File không có dòng dữ liệu");
        if (y.ds().size() > 5000) throw loi("Tối đa 5000 dòng mỗi lần import");
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int qtv = quanTriVien(c, maAdmin);
            if (Sql.so(c, "SELECT 1 FROM hoc_ky WHERE ma_hoc_ky = ?", y.hocKyId()) == null) throw loi("Chưa chọn học kỳ");
            int dot = Sql.so(c, "INSERT INTO dot_import (ma_hoc_ky, ma_quan_tri_vien, ten_file_excel, so_dong) VALUES (?, ?, ?, ?) "
                    + "RETURNING ma_dot_import", y.hocKyId(), qtv, y.tenFile() == null ? "import.xlsx" : y.tenFile(), y.ds().size());
            List<LoiDong> loi = new ArrayList<>();
            List<MatKhauCap> mk = new ArrayList<>();
            int ok = 0;
            for (ImportTk r : y.ds()) {
                Savepoint sp = c.setSavepoint();
                try {
                    String matKhau = taoTaiKhoan(c, dot, r);
                    c.releaseSavepoint(sp);
                    ok++;
                    if (matKhau != null) mk.add(new MatKhauCap(r.tenDangNhap().trim(), matKhau));
                } catch (AppException e) {
                    c.rollback(sp);
                    loi.add(new LoiDong(r.dong(), e.getMessage()));
                } catch (SQLException e) {
                    c.rollback(sp);
                    loi.add(new LoiDong(r.dong(), "Lỗi lưu dữ liệu: " + e.getMessage()));
                }
            }
            Sql.capNhat(c, "UPDATE dot_import SET so_tao_thanh_cong = ?, so_dong_loi = ? WHERE ma_dot_import = ?", ok, loi.size(), dot);
            nhatKy(c, maAdmin, "Import tài khoản", ip, "Đợt " + dot + ": " + ok + "/" + y.ds().size() + " dòng thành công");
            c.commit();
            return new ImportKetQua(dot, y.ds().size(), ok, loi, mk);
        }
    }

    private static String bat(String s, String ten) {
        if (s == null || s.isBlank()) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu " + ten);
        return s.trim();
    }

    /** Trả về mật khẩu sinh tự động (nếu cột mật khẩu để trống), ngược lại null. */
    private String taoTaiKhoan(Connection c, Integer dot, ImportTk r) throws SQLException {
        String ten = bat(r.tenDangNhap(), "tên đăng nhập");
        if (!ten.matches("[A-Za-z0-9._-]{3,50}")) throw loi("Tên đăng nhập 3-50 ký tự, chỉ gồm chữ không dấu, số, . _ -");
        String vaiTro = bat(r.vaiTro(), "vai trò").toUpperCase();
        if (!AdDto.VAI_TRO.contains(vaiTro)) throw loi("Vai trò không hợp lệ: " + r.vaiTro());
        String maSo = bat(r.maSo(), "mã số");
        String hoTen = bat(r.hoTen(), "họ và tên");
        String email = r.email() == null || r.email().isBlank() ? null : r.email().trim();
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw loi("Email không hợp lệ: " + email);
        if (Sql.so(c, "SELECT 1 FROM tai_khoan WHERE lower(ten_dang_nhap) = lower(?)", ten) != null) {
            throw nghiepVu("Trùng tên đăng nhập " + ten);
        }
        if (email != null && Sql.so(c, "SELECT 1 FROM tai_khoan WHERE lower(email) = lower(?)", email) != null) {
            throw nghiepVu("Trùng email " + email);
        }
        String matKhau = r.matKhau() == null || r.matKhau().isBlank() ? null : r.matKhau();
        String sinh = matKhau == null ? taoMatKhau() : null;
        if (matKhau != null && matKhau.length() < 6) throw loi("Mật khẩu tối thiểu 6 ký tự");
        int tk = Sql.so(c, "INSERT INTO tai_khoan (ma_dot_import, ten_dang_nhap, mat_khau_bam, email, vai_tro) VALUES (?, ?, ?, ?, ?) "
                + "RETURNING ma_tai_khoan", dot, ten, BCrypt.hashpw(matKhau == null ? sinh : matKhau, BCrypt.gensalt(10)), email, vaiTro);
        String phu = r.lopKhoa() == null || r.lopKhoa().isBlank() ? null : r.lopKhoa().trim();
        String chucVu = r.chucVu() == null || r.chucVu().isBlank() ? null : r.chucVu().trim();
        switch (vaiTro) {
            case "SINH_VIEN" -> {
                trungMaSo(c, "sinh_vien", "ma_so_sinh_vien", maSo);
                Sql.capNhat(c, "INSERT INTO sinh_vien (ma_tai_khoan, ma_so_sinh_vien, ho_va_ten, lop) VALUES (?, ?, ?, ?)", tk, maSo, hoTen, phu);
            }
            case "GIANG_VIEN" -> {
                trungMaSo(c, "giang_vien", "ma_so_giang_vien", maSo);
                Sql.capNhat(c, "INSERT INTO giang_vien (ma_tai_khoan, ma_so_giang_vien, ho_va_ten, hoc_ham_hoc_vi) VALUES (?, ?, ?, ?)",
                        tk, maSo, hoTen, chucVu);
            }
            case "KHOA", "COI_THI" -> {
                if (phu == null) throw loi("Cột Lớp / Khoa phải ghi ký hiệu khoa (ví dụ CNTT)");
                Integer khoa = Sql.so(c, "SELECT ma_khoa FROM khoa WHERE upper(ky_hieu_khoa) = upper(?)", phu);
                if (khoa == null) throw loi("Không có khoa ký hiệu " + phu);
                if ("KHOA".equals(vaiTro)) {
                    trungMaSo(c, "can_bo_khoa", "ma_so_can_bo", maSo);
                    Sql.capNhat(c, "INSERT INTO can_bo_khoa (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten, chuc_vu) VALUES (?, ?, ?, ?, ?)",
                            tk, khoa, maSo, hoTen, chucVu);
                } else {
                    trungMaSo(c, "can_bo_coi_thi", "ma_so_can_bo", maSo);
                    Sql.capNhat(c, "INSERT INTO can_bo_coi_thi (ma_tai_khoan, ma_khoa, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?, ?)",
                            tk, khoa, maSo, hoTen);
                }
            }
            case "KHAO_THI" -> {
                trungMaSo(c, "can_bo_khao_thi", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO can_bo_khao_thi (ma_tai_khoan, ma_so_can_bo, ho_va_ten, chuc_vu) VALUES (?, ?, ?, ?)",
                        tk, maSo, hoTen, chucVu);
            }
            case "DAO_TAO" -> {
                trungMaSo(c, "can_bo_dao_tao", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO can_bo_dao_tao (ma_tai_khoan, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?)", tk, maSo, hoTen);
            }
            default -> {
                trungMaSo(c, "quan_tri_vien", "ma_so_can_bo", maSo);
                Sql.capNhat(c, "INSERT INTO quan_tri_vien (ma_tai_khoan, ma_so_can_bo, ho_va_ten) VALUES (?, ?, ?)", tk, maSo, hoTen);
            }
        }
        return sinh;
    }

    /** Bảng và cột cố định trong mã nguồn, không lấy từ người dùng. */
    private static void trungMaSo(Connection c, String bang, String cot, String maSo) throws SQLException {
        if (Sql.so(c, "SELECT 1 FROM " + bang + " WHERE upper(" + cot + ") = upper(?)", maSo) != null) {
            throw nghiepVu("Trùng mã số " + maSo);
        }
    }

    // ---------- MOD-07-04 ----------
    public List<NhatKy> dsNhatKy(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT n.ma_nhat_ky, t.ten_dang_nhap, n.hanh_dong, COALESCE(n.dia_chi_ip, ''), COALESCE(n.chi_tiet, ''), "
                    + "n.thoi_diem FROM nhat_ky n JOIN tai_khoan t ON t.ma_tai_khoan = n.ma_tai_khoan WHERE ? = '' "
                    + "OR lower(t.ten_dang_nhap) LIKE ? OR lower(n.hanh_dong) LIKE ? OR lower(COALESCE(n.chi_tiet, '')) LIKE ? "
                    + "OR COALESCE(n.dia_chi_ip, '') LIKE ? ORDER BY n.ma_nhat_ky DESC LIMIT 1000",
                    rs -> new NhatKy(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            Sql.tg(rs.getTimestamp(6))), k, "%" + k + "%", "%" + k + "%", "%" + k + "%", "%" + k + "%");
        }
    }

    public List<CanhBao> dsCanhBao() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            return Sql.ds(c, "SELECT cb.ma_canh_bao, t.ma_tai_khoan, t.ten_dang_nhap, cb.loai, cb.thoi_diem_phat_hien, cb.trang_thai, "
                    + "cb.cach_xu_ly, q.ho_va_ten FROM canh_bao cb JOIN tai_khoan t ON t.ma_tai_khoan = cb.ma_tai_khoan "
                    + "LEFT JOIN quan_tri_vien q ON q.ma_quan_tri_vien = cb.ma_quan_tri_vien "
                    + "ORDER BY cb.trang_thai DESC, cb.ma_canh_bao DESC LIMIT 500",
                    rs -> new CanhBao(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), Sql.tg(rs.getTimestamp(5)),
                            rs.getString(6), rs.getString(7), rs.getString(8)));
        }
    }

    /** Admin chọn khóa tài khoản hoặc khóa phiên; cảnh báo chuyển Đã xử lý. */
    public String xuLyCanhBao(int maAdmin, String ip, AdDto.XuLyCanhBao x) throws SQLException {
        if (!Set.of("Khóa tài khoản", "Khóa phiên").contains(x.cachXuLy())) throw loi("Cách xử lý không hợp lệ");
        int maTk;
        try (Connection c = Database.ketNoi()) {
            c.setAutoCommit(false);
            int qtv = quanTriVien(c, maAdmin);
            Integer tk = Sql.so(c, "SELECT ma_tai_khoan FROM canh_bao WHERE ma_canh_bao = ? AND trang_thai = 'Mới'", x.canhBaoId());
            if (tk == null) throw nghiepVu("Cảnh báo không tồn tại hoặc đã xử lý");
            maTk = tk;
            if (maTk == maAdmin) throw nghiepVu("Không tự khóa tài khoản / phiên đang dùng");
            Sql.capNhat(c, "UPDATE canh_bao SET trang_thai = 'Đã xử lý', cach_xu_ly = ?, ma_quan_tri_vien = ? WHERE ma_canh_bao = ?",
                    x.cachXuLy(), qtv, x.canhBaoId());
            if ("Khóa tài khoản".equals(x.cachXuLy())) {
                Sql.capNhat(c, "UPDATE tai_khoan SET trang_thai = 'Khóa' WHERE ma_tai_khoan = ?", maTk);
            }
            Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() "
                    + "WHERE ma_tai_khoan = ? AND trang_thai = 'Hoạt động'", maTk);
            nhatKy(c, maAdmin, "Xử lý cảnh báo", ip, "Cảnh báo " + x.canhBaoId() + ": " + x.cachXuLy());
            c.commit();
        }
        int n = ConnectionManager.get().buocDangXuat(s -> s.getMaTaiKhoan() != null && s.getMaTaiKhoan() == maTk,
                "Khóa tài khoản".equals(x.cachXuLy()) ? "Tài khoản đã bị Admin khóa" : "Phiên đăng nhập bị Admin khóa");
        return "Đã xử lý cảnh báo (" + x.cachXuLy() + "), đóng " + n + " kết nối";
    }

    public List<Phien> dsPhien() throws SQLException {
        try (Connection c = Database.ketNoi()) {
            List<Integer> online = ConnectionManager.get().all().stream().map(s -> s.getMaPhien())
                    .filter(java.util.Objects::nonNull).toList();
            return Sql.ds(c, "SELECT p.ma_phien, t.ma_tai_khoan, t.ten_dang_nhap, t.vai_tro, COALESCE(p.dia_chi_ip, ''), p.thoi_diem_bat_dau, "
                    + "p.trang_thai FROM phien_dang_nhap p JOIN tai_khoan t ON t.ma_tai_khoan = p.ma_tai_khoan "
                    + "ORDER BY (p.trang_thai = 'Hoạt động') DESC, p.ma_phien DESC LIMIT 300",
                    rs -> new Phien(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                            Sql.tg(rs.getTimestamp(6)), rs.getString(7), online.contains(rs.getInt(1))));
        }
    }

    /** Khóa một phiên nghi vấn: đóng kết nối của phiên đó, tài khoản vẫn đăng nhập lại được. */
    public String khoaPhien(int maAdmin, String ip, int phien) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            Integer tk = Sql.so(c, "SELECT ma_tai_khoan FROM phien_dang_nhap WHERE ma_phien = ?", phien);
            if (tk == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy phiên");
            if (tk == maAdmin && ConnectionManager.get().all().stream().anyMatch(s -> Integer.valueOf(phien).equals(s.getMaPhien()))) {
                throw nghiepVu("Không khóa phiên đang dùng");
            }
            Sql.capNhat(c, "UPDATE phien_dang_nhap SET trang_thai = 'Bị khóa', thoi_diem_ket_thuc = NOW() WHERE ma_phien = ?", phien);
            nhatKy(c, maAdmin, "Khóa phiên", ip, "Phiên " + phien);
        }
        int n = ConnectionManager.get().buocDangXuat(s -> Integer.valueOf(phien).equals(s.getMaPhien()), "Phiên đăng nhập bị Admin khóa");
        return "Đã khóa phiên " + phien + (n > 0 ? ", đã ngắt kết nối" : "");
    }

    // ---------- Xác thực 2 lớp ----------
    public HaiLop bat2Lop(int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            String khoa = Totp.taoKhoa();
            Sql.capNhat(c, "UPDATE tai_khoan SET ma_bi_mat_2_lop = ? WHERE ma_tai_khoan = ? AND NOT bat_xac_thuc_2_lop", khoa, maTk);
            if (Sql.so(c, "SELECT 1 FROM tai_khoan WHERE ma_tai_khoan = ? AND bat_xac_thuc_2_lop", maTk) != null) {
                throw nghiepVu("Tài khoản đã bật xác thực 2 lớp");
            }
            return new HaiLop(khoa, Totp.uri(ten, khoa));
        }
    }

    public void xacNhan2Lop(int maTk, String ip, String ma) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String khoa = Sql.chuoi(c, "SELECT ma_bi_mat_2_lop FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (khoa == null) throw nghiepVu("Bấm Bật xác thực 2 lớp trước");
            if (!Totp.dung(khoa, ma)) throw loi("Mã không đúng, kiểm tra giờ điện thoại và nhập mã mới");
            Sql.capNhat(c, "UPDATE tai_khoan SET bat_xac_thuc_2_lop = TRUE WHERE ma_tai_khoan = ?", maTk);
            nhatKy(c, maTk, "Bật xác thực 2 lớp", ip, null);
        }
    }

    public void tat2Lop(int maAdmin, String ip, int maTk) throws SQLException {
        try (Connection c = Database.ketNoi()) {
            String ten = Sql.chuoi(c, "SELECT ten_dang_nhap FROM tai_khoan WHERE ma_tai_khoan = ?", maTk);
            if (ten == null) throw new AppException(ErrorCode.E_NOT_FOUND, "Không tìm thấy tài khoản");
            Sql.capNhat(c, "UPDATE tai_khoan SET bat_xac_thuc_2_lop = FALSE, ma_bi_mat_2_lop = NULL WHERE ma_tai_khoan = ?", maTk);
            nhatKy(c, maAdmin, "Tắt xác thực 2 lớp", ip, ten);
        }
    }
}
'@

Write-Host ""
Write-Host "Đã ghi $script:dem file vào $root" -ForegroundColor Green
if (Test-Path $bk) { Write-Host "Bản cũ của các file bị ghi đè nằm ở $bk" -ForegroundColor Yellow }
Write-Host "Tiếp theo: đóng server + client đang chạy, rồi chạy: mvn -B -q clean package" -ForegroundColor Cyan
