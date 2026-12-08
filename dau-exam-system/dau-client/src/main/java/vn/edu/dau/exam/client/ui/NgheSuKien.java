package vn.edu.dau.exam.client.ui;

import vn.edu.dau.exam.common.protocol.Message;

/** Màn hình muốn nhận EVENT do server đẩy về (MainFrame chuyển tiếp trên luồng giao diện). */
public interface NgheSuKien {
    void suKien(Message m);
}