package vn.edu.dau.exam.client;

import vn.edu.dau.exam.client.log.ClientLog;
import vn.edu.dau.exam.client.ui.LoginFrame;
import vn.edu.dau.exam.client.ui.Ui;
import vn.edu.dau.exam.common.AppInfo;

import javax.swing.SwingUtilities;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.TimeZone;

/** Chạy client: java -jar dau-client.jar */
public class ClientMain {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        ClientLog.get().info("Khởi động client " + AppInfo.TEN_HE_THONG);
        SwingUtilities.invokeLater(() -> {
            Ui.caiGiaoDien();
            new LoginFrame().setVisible(true);
        });
    }
}