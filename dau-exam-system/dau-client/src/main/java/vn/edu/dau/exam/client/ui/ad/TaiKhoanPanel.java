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