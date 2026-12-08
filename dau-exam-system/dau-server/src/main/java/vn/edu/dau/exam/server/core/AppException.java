package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.ErrorCode;

/** Lỗi nghiệp vụ có mã lỗi; RequestDispatcher chuyển thành RESPONSE status=ERROR. */
public class AppException extends RuntimeException {
    private final ErrorCode code;

    public AppException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() { return code; }
}