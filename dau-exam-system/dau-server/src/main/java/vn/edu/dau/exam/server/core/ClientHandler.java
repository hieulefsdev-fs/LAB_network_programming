package vn.edu.dau.exam.server.core;

import vn.edu.dau.exam.common.protocol.ErrorCode;
import vn.edu.dau.exam.common.protocol.Json;
import vn.edu.dau.exam.common.protocol.Message;
import vn.edu.dau.exam.server.log.LogService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Luồng phục vụ 1 client: đọc từng dòng JSON, gọi dispatcher, gửi RESPONSE. */
public class ClientHandler implements Runnable {
    private final ClientSession s;

    public ClientHandler(ClientSession s) { this.s = s; }

    @Override
    public void run() {
        LogService log = LogService.get();
        log.log("INFO", s.getIp(), null, null, null, null, null, null, "Client kết nối " + s.getDiaChi(), null);
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getSocket().getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                s.tangSoYeuCau();
                GoiTin.get().nhan(s, line);
                Message res;
                if (line.length() > Json.MAX_CHARS) {
                    res = Message.error(null, null, ErrorCode.E_JSON, "Thông điệp quá lớn");
                    log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, "ERROR", "E_JSON", null, "Thông điệp quá lớn", null);
                } else {
                    Message req;
                    try {
                        req = Json.fromLine(line);
                    } catch (IOException e) {
                        req = null;
                    }
                    if (req == null) {
                        res = Message.error(null, null, ErrorCode.E_JSON, "Không đọc được JSON");
                        log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, "ERROR", "E_JSON", null,
                                "Không đọc được JSON", line.length() > 300 ? line.substring(0, 300) + "..." : line);
                    } else {
                        res = RequestDispatcher.get().dispatch(s, req);
                    }
                }
                s.send(res);
                ConnectionManager.get().thayDoi();
            }
            log.log("INFO", s.getIp(), s.getTenDangNhap(), null, null, null, null, null, "Client ngắt kết nối " + s.getDiaChi(), null);
        } catch (IOException e) {
            log.log("WARN", s.getIp(), s.getTenDangNhap(), null, null, null, null, null,
                    "Mất kết nối bất thường " + s.getDiaChi() + ": " + e.getMessage(), null);
        } finally {
            vn.edu.dau.exam.server.mod07_quantri.service.AuthService.ketThucPhien(s.getMaPhien());
            s.close();
            ConnectionManager.get().remove(s);
        }
    }
}