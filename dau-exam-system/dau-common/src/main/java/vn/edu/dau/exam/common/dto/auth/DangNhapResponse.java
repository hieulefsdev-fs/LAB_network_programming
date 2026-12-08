package vn.edu.dau.exam.common.dto.auth;

/** Server trả về khi đăng nhập thành công. */
public record DangNhapResponse(int maTaiKhoan, String tenDangNhap, String vaiTro, String hoTen, String gioServer) {}