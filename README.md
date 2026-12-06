# IT Help Desk — Destek Talebi Sistemi

Kullanıcıların destek talebi (ticket) açtığı, destek personelinin talepleri üstlenip yanıtladığı bir yardım masası uygulaması. Talep geçmişi, durum değişiklikleri ve memnuniyet puanı tutulur; yeni talepler Slack Webhook API'si ile ekibe bildirilir.

**Canlı adres:** _(yayınlandıktan sonra eklenecek)_

## Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA (Hibernate), Bean Validation |
| Authentication | JWT (jjwt) — httpOnly cookie'de access + refresh token |
| Frontend (dinamik) | React 19, React Router 7, Vite, Tailwind CSS |
| Backend (gömülü / SSR) | Thymeleaf — `/activity` admin aktivite sayfası |
| Veritabanı | MySQL |
| Harici servis | Slack Incoming Webhook |
| API dokümantasyonu | springdoc-openapi (Swagger UI: `/swagger-ui.html`) |

## Mimari

```
┌──────────────┐   /api/*  (JSON, cookie)   ┌──────────────────────────────┐      ┌────────┐
│ React (Vite) │ ─────────────────────────▶ │ Spring Boot                  │ ───▶ │ MySQL  │
│  :3000       │   /activity (HTML)         │  Controller → Service → Repo │      └────────┘
└──────────────┘ ─────────────────────────▶ │  Thymeleaf (activity.html)   │
                                            │  NotificationService (@Async)│ ───▶ Slack Webhook
                                            └──────────────────────────────┘
```

Geliştirmede Vite dev server `/api` ve `/activity` isteklerini backend'e proxy'ler; bu sayede tarayıcı açısından tek origin vardır ve cookie'ler sorunsuz taşınır.

### Backend paket yapısı (`backend/src/main/java/com/hakan/webproject`)

| Paket | Sorumluluk |
|---|---|
| `application/*` | Özellik bazlı Controller + Service çiftleri (`auth`, `home`, `ticket`, `activity`) |
| `domain/models` | JPA entity'leri |
| `domain/basemodels` | `BaseModel` (UUID id, createdAt), `AccountOwned` |
| `domain/transfer` | İstek/yanıt DTO'ları |
| `domain/mapper` | Entity → DTO dönüşümleri |
| `domain/enums` | Rol, talep durumu, öncelik, kategori |
| `repository` | Spring Data JPA repository arayüzleri |
| `infrastructure/token` | JWT üretimi, doğrulama filtresi (`JwtMiddleware`), güvenlik yapılandırması |
| `infrastructure/notification` | Slack Webhook bildirimi |
| `tool` | `ServiceResult`, `HashService`, regex desenleri |

### Frontend yapısı (`frontend/src`)

| Klasör | İçerik |
|---|---|
| `app/` | Sayfalar: `(auth)/login`, `(auth)/register`, `home`, `ticket/[ticketNumber]` |
| `components/` | Ortak bileşenler, `RouteGuards` (ProtectedRoute / GuestRoute), `Navbar` |
| `context/` | `AccountContext` — oturumdaki kullanıcı bilgisi |
| `lib/` | `apiFetch` (401'de otomatik refresh), doğrulama, rota ve enum tanımları |

## Veritabanı

| Tablo | Açıklama | İlişkiler |
|---|---|---|
| `Accounts` | Kullanıcılar (Customer / Admin) | — |
| `Tickets` | Destek talepleri | `createdBy` → Accounts (N:1), `assignedTo` → Accounts (N:1) |
| `TicketMessages` | Talep mesajlaşması | → Tickets (N:1), `sender` → Accounts (N:1) |
| `TicketStatusHistories` | Durum değişikliği kayıtları | → Tickets (N:1), `changedBy` → Accounts (N:1) |
| `SatisfactionRatings` | Kapanan talep için 1–5 puan + yorum | → Tickets (1:1) |
| `RefreshTokens` | Refresh token'lar (rotation, iptal) | → Accounts (N:1) |
| `LoginAttempts` | Giriş denemeleri (brute-force koruması) | → Accounts (N:1) |

Şema Hibernate tarafından oluşturulur (`ddl-auto=update`). ER diyagramı: `db.mwb` (MySQL Workbench).

## Roller ve Akış

- **Customer:** kayıt olur, talep oluşturur / düzenler / siler (yalnızca `Open` durumdayken), mesaj yazar, kapanan talebi puanlar.
- **Admin:** tüm / atanmamış / kendine atanmış talepleri görür, talebi üstlenir (`Open → InProgress`), durumu değiştirir (`InProgress`, `WaitingCustomer`, `Closed`), durum geçmişini ve `/activity` (Thymeleaf) sayfasındaki metrikleri görür.

## API Endpointler

| Metot | Yol | Yetki |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout` | Herkes |
| GET | `/api/auth` | Giriş yap mış |
| GET | `/api/home` | Customer — kendi talepleri |
| POST | `/api/home/ticket` | Customer — talep oluştur |
| GET | `/api/home/all`, `/api/home/assigned`, `/api/home/unassigned` | Admin |
| GET | `/api/ticket/{no}` | Sahibi veya Admin |
| POST | `/api/ticket/{no}/message` | Sahibi veya atanan Admin |
| PUT / DELETE | `/api/ticket/{no}` | Sahibi (yalnızca `Open`) |
| POST | `/api/ticket/{no}/rate` | Sahibi (yalnızca `Closed`) |
| PATCH | `/api/ticket/{no}/assign`, `/api/ticket/{no}/status` | Admin |
| GET | `/api/ticket/{no}/history` | Atanan Admin |
| GET | `/activity` (Thymeleaf HTML) | Admin |

## Güvenlik

- Access token (15 dk) ve refresh token (7 gün) **httpOnly, SameSite=Lax** cookie'lerde tutulur; JavaScript erişemez.
- Refresh token veritabanında saklanır, her kullanımda iptal edilip yenisi verilir (rotation); logout'ta iptal edilir.
- Yetkilendirme `SecurityFilterChain` içinde rol bazlı yapılır; servis katmanında ayrıca sahiplik kontrolü vardır (başkasının talebi için 404 döner).
- Son 24 saatte 10 hatalı girişten sonra hesap kilitlenir (429).
- İstekler Bean Validation (`@Valid`) ve regex ile doğrulanır.

## Kurulum

### Gereksinimler
- JDK 21, Maven 3.9+
- Node.js 20+
- MySQL 8

### 1. Veritabanı
```sql
CREATE DATABASE helpdesk CHARACTER SET utf8mb4;
```

### 2. Backend
`backend/.env` dosyası oluşturun:
```properties
DB_URL=jdbc:mysql://localhost:3306/helpdesk
DB_USER=root
DB_PASSWORD=...
JWT_SECRET=...            # Base64, en az 256 bit (ör. openssl rand -base64 32)
HASHING_SECRET=...        # rastgele uzun bir değer
SLACK_WEBHOOK_URL=https://hooks.slack.com/services/...
SECURE_COOKIE=false       # yerelde HTTP için false, HTTPS yayında true
```
Çalıştırma:
```
cd backend
mvn spring-boot:run       # http://localhost:8080
```

### 3. Frontend
`frontend/.env`:
```properties
VITE_BACKEND_URL=http://localhost:8080```
Çalıştırma:
```
cd frontend
npm install
npm run dev               # http://localhost:3000
```

### 4. Admin hesabı
Kayıt olan her kullanıcı `Customer` rolündedir. Bir hesabı admin yapmak için:
```sql
UPDATE Accounts SET role = 'Admin' WHERE username = 'kullanici_adi';
```

## Yayınlama

_(AWS yayın adımları ve canlı adres eklenecek.)_
