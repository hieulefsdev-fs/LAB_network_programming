package vn.edu.dau.exam.common.protocol;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

/** Thông điệp trao đổi giữa client và server (REQUEST / RESPONSE / EVENT). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Message {
    private String id;
    private MessageType type;
    private String action;
    private String event;
    private String status;      // OK hoặc ERROR (chỉ RESPONSE)
    private String errorCode;
    private String message;
    private JsonNode data;

    public static Message request(String id, String action, Object data) {
        Message m = new Message();
        m.id = id;
        m.type = MessageType.REQUEST;
        m.action = action;
        m.data = toNode(data);
        return m;
    }

    public static Message ok(Message req, String message, Object data) {
        Message m = new Message();
        m.id = req.id;
        m.type = MessageType.RESPONSE;
        m.action = req.action;
        m.status = "OK";
        m.message = message;
        m.data = toNode(data);
        return m;
    }

    public static Message error(String id, String action, ErrorCode code, String message) {
        Message m = new Message();
        m.id = id;
        m.type = MessageType.RESPONSE;
        m.action = action;
        m.status = "ERROR";
        m.errorCode = code.name();
        m.message = message;
        return m;
    }

    public static Message event(String event, Object data) {
        Message m = new Message();
        m.type = MessageType.EVENT;
        m.event = event;
        m.data = toNode(data);
        return m;
    }

    private static JsonNode toNode(Object o) {
        return o == null ? null : Json.MAPPER.valueToTree(o);
    }

    /** Đọc data thành đối tượng DTO. */
    public <T> T dataAs(Class<T> cls) {
        return data == null ? null : Json.MAPPER.convertValue(data, cls);
    }

    @JsonIgnore
    public boolean isOk() { return "OK".equals(status); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public JsonNode getData() { return data; }
    public void setData(JsonNode data) { this.data = data; }
}