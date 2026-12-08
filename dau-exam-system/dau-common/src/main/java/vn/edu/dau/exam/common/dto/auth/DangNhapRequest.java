package vn.edu.dau.exam.common.dto.auth;

/** Dữ liệu client gửi khi đăng nhập. ma2Lop chỉ dùng cho Admin bật xác thực 2 lớp. */
public record DangNhapRequest(String tenDangNhap, String matKhau, String ma2Lop) {}