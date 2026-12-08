package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.Message;

/** Xử lý một action. Trả về RESPONSE (dùng Message.ok) hoặc ném AppException. */
@FunctionalInterface
public interface ActionHandler {
    Message handle(ClientSession session, Message request) throws Exception;
}