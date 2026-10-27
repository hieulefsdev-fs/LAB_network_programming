# KIẾN TRÚC TỔNG THỂ HỆ THỐNG THI TRẮC NGHIỆM DAU
## CLIENT - SERVER ARCHITECTURE SPECIFICATION

---

## 1. MÔ HÌNH KIẾN TRÚC TỔNG QUAN

Hệ thống được thiết kế theo mô hình **Client - Server** phân tầng rõ ràng, đảm bảo tính sẵn sàng cao, bảo mật dữ liệu thi và trải nghiệm người dùng hiện đại:

```mermaid
flowchart TD
    subgraph ClientLayer [Tầng Client - Frontend]
        Browser[Trình duyệt Người dùng]
        ReactApp[React 18/19 SPA - TypeScript]
        Framer[Framer Motion - Morphing & Physics Engine]
        Query[TanStack Query - Cache & Sync]
        Browser --> ReactApp
        ReactApp --> Framer
        ReactApp --> Query
    end

    subgraph GatewayLayer [Tầng Cổng & Bảo Mật]
        Nginx[Nginx Reverse Proxy / SSL Termination]
        RateLimit[Rate Limiting / CORS / Helmet]
    end

    subgraph ServerLayer [Tầng Server - Backend Java]
        API[REST API Controller]
        AuthGuard[JWT & RBAC Security Guard]
        Services[Business Logic Services]
        GradingEngine[Objective Auto-Grading Engine]
        AuditLogger[Audit Trail Logger]
    end

    subgraph DataLayer [Tầng Dữ Liệu]
        DB[(PostgreSQL 16)]
        FileStorage[Private Secure File Storage]
    end

    ReactApp -->|HTTPS / JSON / WSS| Nginx
    Nginx --> RateLimit
    RateLimit --> API
    API --> AuthGuard
    AuthGuard --> Services
    Services --> GradingEngine
    Services --> AuditLogger
    Services --> DB
    Services --> FileStorage
```

---

## 2. NGUYÊN TẮC PHÂN CHIA TRÁCH NHIỆM

### 2.1. Phía Client (Frontend)
- **Hiển thị & Tương tác**: Render giao diện đáp ứng (responsive), hỗ trợ hiển thị đẹp mắt trên màn hình máy tính và thiết bị di động.
- **Hoạt họa & Morphing**: Sử dụng `framer-motion` cho các chuyển động mượt mà:
  - Morphing card chọn vai trò đăng nhập.
  - Morphing khung đánh dấu đáp án đang chọn (smooth gliding indicator).
  - Morphing nảy số câu hỏi trong palette matrix.
  - Morphing hộp thoại nộp bài.
- **Quản lý trạng thái**: Lưu tạm trạng thái bài làm cục bộ (tránh mất dữ liệu khi chớp mạng), tự động kích hoạt đồng bộ lên server.
- **Đồng hồ đếm ngược**: Đồng bộ mốc thời gian `deadline_at` nhận từ server, cảnh báo trực quan khi thời gian làm bài dưới 5 phút.

### 2.2. Phía Server (Java Backend)
- **Xác thực & Phân quyền**: Kiểm soát chặt chẽ token, kiểm tra quyền trên từng thực thể (ví dụ: Giảng viên chỉ sửa câu hỏi mình tạo, Sinh viên chỉ làm đề đúng ca).
- **Tính toàn vẹn đề thi**: Tuyệt đối không gửi đáp án đúng xuống client trước khi kết thúc ca thi.
- **Quản lý lượt thi**: Khởi tạo lượt thi, chốt deadline cố định theo đồng hồ server, từ chối mọi yêu cầu gửi đáp án sau khi hết hạn.
- **Chấm thi tự động**: Chấm điểm trắc nghiệm nguyên tử (atomic transaction) trên server, không tin tưởng bất kỳ thông tin điểm số nào từ client.
- **Audit Logs**: Ghi vết kiểm toán đầy đủ mọi thao tác quan trọng (duyệt đề, nộp bài, điểm danh, công bố điểm).
