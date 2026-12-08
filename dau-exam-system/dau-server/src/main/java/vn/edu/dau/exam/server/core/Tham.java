package vn.edu.dau.exam.server.core;

import com.fasterxml.jackson.databind.JsonNode;
import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.common.protocol.Message;

/** Đọc tham số trong data của request, thiếu thì báo E_VALIDATION. */
public final class Tham {
    private Tham() {}

    public static int so(Message req, String ten) {
        JsonNode n = req.getData() == null ? null : req.getData().get(ten);
        if (n == null || !n.canConvertToInt()) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu tham số " + ten);
        return n.asInt();
    }

    public static String chuoi(Message req, String ten) {
        JsonNode n = req.getData() == null ? null : req.getData().get(ten);
        return n == null || n.isNull() ? null : n.asText();
    }

    public static <T> T dto(Message req, Class<T> cls) {
        T t = req.dataAs(cls);
        if (t == null) throw new AppException(ErrorCode.E_VALIDATION, "Thiếu dữ liệu");
        return t;
    }
}