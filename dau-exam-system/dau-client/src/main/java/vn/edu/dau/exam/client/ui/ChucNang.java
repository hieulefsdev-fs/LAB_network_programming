package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.client.ui.ad.NhatKyPanel;
import vn.edu.dau.exam.client.ui.ad.SaoLuuPanel;
import vn.edu.dau.exam.client.ui.ad.TaiKhoanPanel;
import vn.edu.dau.exam.client.ui.coithi.GiamSatPanel;
import vn.edu.dau.exam.client.ui.coithi.LichCoiPanel;
import vn.edu.dau.exam.client.ui.dt.KetQuaHocTapPanel;
import vn.edu.dau.exam.client.ui.dt.ViPhamPanel;
import vn.edu.dau.exam.client.ui.dt.XetDieuKienPanel;
import vn.edu.dau.exam.client.ui.gv.NganHangPanel;
import vn.edu.dau.exam.client.ui.khoa.PhanCongPanel;
import vn.edu.dau.exam.client.ui.kt.CaThiPanel;
import vn.edu.dau.exam.client.ui.kt.CongBoPanel;
import vn.edu.dau.exam.client.ui.kt.DanhSachPanel;
import vn.edu.dau.exam.client.ui.kt.LichThiPanel;
import vn.edu.dau.exam.client.ui.kt.TiepNhanPanel;
import vn.edu.dau.exam.client.ui.kt.XepPhongPanel;
import vn.edu.dau.exam.client.ui.kt.YeuCauCoiThiPanel;
import vn.edu.dau.exam.client.ui.sv.KetQuaSvPanel;
import vn.edu.dau.exam.client.ui.sv.LichThiSvPanel;
import vn.edu.dau.exam.client.ui.sv.OnTapPanel;
import vn.edu.dau.exam.client.ui.sv.VaoThiPanel;

import javax.swing.JPanel;
import java.util.List;
import java.util.Map;

/** Menu chức năng theo vai trò (mục 3.3 báo cáo). */
public final class ChucNang {
    public static final String THONG_BAO = "Thông báo";

    private ChucNang() {}

    private static final Map<String, String> TEN_VAI_TRO = Map.of(
            "ADMIN", "Quản trị viên",
            "GIANG_VIEN", "Giảng viên",
            "KHAO_THI", "Phòng Khảo thí",
            "KHOA", "Khoa / Trưởng bộ môn",
            "COI_THI", "Cán bộ coi thi",
            "DAO_TAO", "Phòng Đào tạo",
            "SINH_VIEN", "Sinh viên");

    private static final Map<String, List<String>> MENU = Map.of(
            "GIANG_VIEN", List.of("Ngân hàng câu hỏi"),
            "KHAO_THI", List.of("Tiếp nhận ngân hàng", "Lịch thi và đề thi", "Ca thi và phòng thi", "Danh sách thi",
                    "Xếp phòng thi", "Yêu cầu coi thi", "Công bố và kết quả", "Giám sát thi"),
            "KHOA", List.of("Phân công coi thi"),
            "COI_THI", List.of("Lịch coi thi", "Phát mã và giám sát"),
            "DAO_TAO", List.of("Xét điều kiện dự thi", "Xử lý vi phạm", "Kết quả học tập"),
            "SINH_VIEN", List.of("Lịch thi", "Vào thi", "Kết quả và phúc khảo", "Ôn tập"),
            "ADMIN", List.of("Tài khoản", "Nhật ký và cảnh báo", "Sao lưu và phục hồi"));

    public static String tenVaiTro(String vaiTro) {
        return TEN_VAI_TRO.getOrDefault(vaiTro, vaiTro);
    }

    public static List<String> theoVaiTro(String vaiTro) {
        return MENU.getOrDefault(vaiTro, List.of());
    }

    /** Tạo màn hình cho mục menu; null nếu chưa làm. */
    public static JPanel manHinh(String ten) {
        return switch (ten) {
            case "Ngân hàng câu hỏi" -> new NganHangPanel();
            case "Tiếp nhận ngân hàng" -> new TiepNhanPanel();
            case "Lịch thi và đề thi" -> new LichThiPanel();
            case "Ca thi và phòng thi" -> new CaThiPanel();
            case "Danh sách thi" -> new DanhSachPanel();
            case "Xếp phòng thi" -> new XepPhongPanel();
            case "Yêu cầu coi thi" -> new YeuCauCoiThiPanel();
            case "Công bố và kết quả" -> new CongBoPanel();
            case "Giám sát thi" -> new GiamSatPanel(false);
            case "Phát mã và giám sát" -> new GiamSatPanel(true);
            case "Phân công coi thi" -> new PhanCongPanel();
            case "Lịch coi thi" -> new LichCoiPanel();
            case "Xét điều kiện dự thi" -> new XetDieuKienPanel();
            case "Xử lý vi phạm" -> new ViPhamPanel();
            case "Kết quả học tập" -> new KetQuaHocTapPanel();
            case "Lịch thi" -> new LichThiSvPanel();
            case "Vào thi" -> new VaoThiPanel();
            case "Kết quả và phúc khảo" -> new KetQuaSvPanel();
            case "Ôn tập" -> new OnTapPanel();
            case "Tài khoản" -> new TaiKhoanPanel();
            case "Nhật ký và cảnh báo" -> new NhatKyPanel();
            case "Sao lưu và phục hồi" -> new SaoLuuPanel();
            default -> null;
        };
    }

    /** Nháy đúp vào thông báo thì mở mục menu liên quan (mỗi tiêu đề chỉ gửi tới một vai trò). */
    public static String mucCuaThongBao(String tieuDe) {
        return switch (tieuDe) {
            case "Ngân hàng câu hỏi mới" -> "Tiếp nhận ngân hàng";
            case "Yêu cầu bổ sung câu hỏi" -> "Ngân hàng câu hỏi";
            case "Danh sách thi chờ xét điều kiện" -> "Xét điều kiện dự thi";
            case "Danh sách thi chính thức" -> "Xếp phòng thi";
            case "Yêu cầu cán bộ coi thi", "Phân công coi thi cần sửa" -> "Phân công coi thi";
            case "Phân công coi thi chờ xác nhận" -> "Yêu cầu coi thi";
            case "Lịch coi thi" -> "Lịch coi thi";
            case "Lịch thi đã công bố", "Không đủ điều kiện dự thi" -> "Lịch thi";
            case "Điểm và biên bản ca thi" -> "Kết quả học tập";
            case "Đơn phúc khảo mới" -> "Công bố và kết quả";
            case "Đã có điểm thi", "Kết quả phúc khảo", "Xử lý vi phạm quy chế thi" -> "Kết quả và phúc khảo";
            default -> null;
        };
    }
}