package vn.edu.dau.exam.common.action;

/** Action đăng nhập / đăng xuất (MOD-07-01). */
public final class AuthActions {
    public static final String DANG_NHAP = "AUTH_DANG_NHAP";
    public static final String DANG_XUAT = "AUTH_DANG_XUAT";
    /** EVENT: Admin khóa tài khoản / phiên, client phải về màn hình đăng nhập. */
    public static final String EVENT_BUOC_DANG_XUAT = "BUOC_DANG_XUAT";

    private AuthActions() {}
}