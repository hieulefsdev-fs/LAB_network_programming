package vn.edu.dau.exam.common.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/** Chuyển đổi Message <-> 1 dòng JSON (giao thức: mỗi thông điệp 1 dòng, UTF-8). */
public final class Json {
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    /** Thông điệp tối đa 1 triệu ký tự. */
    public static final int MAX_CHARS = 1_000_000;

    private Json() {}

    public static String toLine(Object o) {
        try {
            return MAPPER.writeValueAsString(o);   // Jackson không sinh ký tự xuống dòng
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Không chuyển được sang JSON", e);
        }
    }

    public static Message fromLine(String line) throws JsonProcessingException {
        return MAPPER.readValue(line, Message.class);
    }
}