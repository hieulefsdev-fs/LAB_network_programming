# HƯỚNG DẪN TRIỂN KHAI HỆ THỐNG THI TRẮC NGHIỆM DAU
## DEPLOYMENT & INFRASTRUCTURE GUIDE

---

## 1. MÔI TRƯỜNG PHÁT TRIỂN CỤC BỘ (LOCAL DEVELOPMENT)

### Yêu cầu tiên quyết:
- **Node.js**: v18.x - v22.x LTS (Đã kiểm tra tương thích trên máy: v24.11.1)
- **Java**: OpenJDK 21 LTS hoặc OpenJDK 25 LTS
- **Hệ điều hành**: Windows 11 / Linux Ubuntu / macOS

### Khởi chạy Frontend (Client):
```bash
cd client
npm install
npm run dev
```
Truy cập: `http://localhost:5173`

---

## 2. TRIỂN KHAI VỚI DOCKER COMPOSE

Hệ thống cung cấp file cấu hình `docker-compose.yml` tích hợp sẵn Frontend, Backend Java, PostgreSQL và Reverse Proxy Nginx:

```bash
# Build và khởi chạy toàn bộ container
docker-compose up --build -d

# Xem log các dịch vụ
docker-compose logs -f client
docker-compose logs -f server
docker-compose logs -f db

# Dừng hệ thống
docker-compose down
```

---

## 3. QUY TRÌNH SAO LƯU & PHỤC HỒI (BACKUP & RESTORE)

### Sao lưu cơ sở dữ liệu:
```bash
docker exec -t dau-postgres pg_dump -U dau_admin dau_exam_db | gzip > backup_$(date +%Y%m%d_%H%M%S).sql.gz
```

### Phục hồi cơ sở dữ liệu:
```bash
gunzip < backup_20261019_010000.sql.gz | docker exec -i dau-postgres psql -U dau_admin -d dau_exam_db
```
