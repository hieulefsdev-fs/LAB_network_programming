package vn.edu.dau.exam.common.protocol;

/** Mã lỗi dùng chung (mục 2.3 tài liệu thiết kế). */
public enum ErrorCode {
    E_JSON("WARN", "Thông điệp không đúng định dạng JSON"),
    E_UNKNOWN_ACTION("WARN", "Action không tồn tại"),
    E_AUTH("WARN", "Chưa đăng nhập hoặc sai thông tin đăng nhập"),
    E_2FA("INFO", "Cần mã xác thực 2 lớp"),
    E_FORBIDDEN("WARN", "Không có quyền dùng chức năng này"),
    E_VALIDATION("WARN", "Dữ liệu nhập không hợp lệ"),
    E_BUSINESS("INFO", "Vi phạm ràng buộc nghiệp vụ"),
    E_NOT_FOUND("WARN", "Không tìm thấy dữ liệu"),
    E_TIMEOUT("WARN", "Đã quá hạn"),
    E_DB("ERROR", "Lỗi cơ sở dữ liệu"),
    E_SERVER("ERROR", "Lỗi máy chủ");

    public final String mucLog;
    public final String moTa;

    ErrorCode(String mucLog, String moTa) {
        this.mucLog = mucLog;
        this.moTa = moTa;
    }
}