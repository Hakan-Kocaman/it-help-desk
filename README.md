# IT Help Desk — Destek Talebi Sistemi

**Proje Dokümantasyonu**

| | |
|---|---|
| **Ders** |  Web Tasarım ve Programlama |
| **Dönem** | 2026–2027 Güz Yarıyılı |
| **Öğretim Üyesi** | Dr. Öğr. Üyesi Samet Kaya |
| **Hazırlayan** | Hakan Kocaman (2321021003) |
| **Proje Konusu** | Yardım Masası (Help Desk) Destek Talebi Sistemi |
| **Canlı Adres** | https://hkocaman-help-desk.vercel.app |
| **API / Swagger** | https://api-hkocaman-help-desk.duckdns.org/swagger-ui.html |

## İçindekiler

1. [Projenin Amacı ve Kapsamı](#1-projenin-amacı-ve-kapsamı)
2. [Gereksinimlerin Karşılanması](#2-gereksinimlerin-karşılanması)
3. [Teknoloji Yığını](#3-teknoloji-yığını)
4. [Sistem Mimarisi](#4-sistem-mimarisi)
5. [Veritabanı Tasarımı](#5-veritabanı-tasarımı)
6. [Kullanıcı Rolleri ve İş Akışı](#6-kullanıcı-rolleri-ve-iş-akışı)
7. [Arayüz: React ve Thymeleaf](#7-arayüz-react-ve-thymeleaf)
8. [REST API](#8-rest-api)
9. [Harici Web Servis: Slack Webhook](#9-harici-web-servis-slack-webhook)
10. [Güvenlik](#10-güvenlik)
11. [Bulut Yayını (Deployment)](#11-bulut-yayını-deployment)
12. [Kurulum (Yerel Ortam)](#12-kurulum-yerel-ortam)
13. [Geliştirme Süreci (Git)](#13-geliştirme-süreci-git)

---

## 1. Projenin Amacı ve Kapsamı

IT Help Desk, bir kurumun kullanıcılarının teknik sorunlarını **destek talebi (ticket)** olarak bildirdiği ve destek personelinin bu talepleri üstlenip çözüme kavuşturduğu bir yardım masası uygulamasıdır.

Sistemin temel işlevleri:

- Kullanıcılar kayıt olup giriş yapar, kategori (Hesap, Yazılım, Donanım, Ağ, Faturalama, Diğer) ve öncelik (Düşük, Orta, Yüksek, Acil) seçerek talep açar.
- Destek personeli (Admin) atanmamış talepleri görür, üstlenir ve durumunu günceller.
- Talep üzerinde kullanıcı ile personel arasında mesajlaşma yapılır.
- Her durum değişikliği geçmiş olarak kaydedilir.
- Kapanan talep için kullanıcı 1–5 arası **memnuniyet puanı** ve yorum bırakır.
- Yeni açılan talepler **Slack Webhook API** ile destek ekibinin Slack kanalına anında bildirilir.
- Personel, kendi performans özetini (üstlendiği talep sayısı, ortalama puanı, son işlemleri) sunucu tarafında oluşturulan bir sayfada görür.

## 2. Gereksinimlerin Karşılanması

Aşağıdaki tablo, proje dokümanının değerlendirme kriterlerini (§6.2) ve projedeki karşılıklarını gösterir.

| Kriter | Puan | Projedeki karşılığı |
|---|:-:|---|
| **Veritabanı Tasarımı** | 10 | MySQL'de 7 tablo; bire-çok ve bire-bir ilişkiler; talepler üzerinde tam CRUD ([§5](#5-veritabanı-tasarımı)) |
| **Arka Uç (Spring Boot)** | 20 | Java 21, Spring Boot 3.5.7; Controller → Service → Repository katmanları ([§4](#4-sistem-mimarisi)) |
| **Ön Uç (Hibrit)** | 20 | React 19 ile dinamik sayfalar + Thymeleaf ile sunucu tarafında oluşturulan `/activity` sayfası ([§7](#7-arayüz-react-ve-thymeleaf)) |
| **API Entegrasyonu** | 15 | React ↔ Spring Boot REST API (JSON); harici servis olarak Slack Incoming Webhook ([§8](#8-rest-api), [§9](#9-harici-web-servis-slack-webhook)) |
| **Güvenlik ve Kimlik Doğrulama** | 15 | Kayıt/Giriş, JWT (httpOnly cookie), rol bazlı yetkilendirme, sahiplik kontrolü, brute-force koruması ([§10](#10-güvenlik)) |
| **Yayınlama (Bulut)** | 15 | Backend + MySQL: AWS EC2; Frontend: Vercel; uçtan uca HTTPS ([§11](#11-bulut-yayını-deployment)) |
| **Git ve Kod Kalitesi** | 5 | 18 Kasım – 7 Aralık arasına yayılmış 18 anlamlı commit ([§13](#13-geliştirme-süreci-git)) |

**CRUD örnekleri (Tickets tablosu):**

| İşlem | Uç nokta | Arayüzdeki karşılığı |
|---|---|---|
| Create | `POST /api/home/ticket` | Ana sayfada "Yeni Talep Oluştur" formu |
| Read | `GET /api/home`, `GET /api/ticket/{no}` | Talep listesi ve talep detay sayfası |
| Update | `PUT /api/ticket/{no}`, `PATCH /api/ticket/{no}/status` | Talep düzenleme; Admin için durum değiştirme |
| Delete | `DELETE /api/ticket/{no}` | Talep detayında "Sil" (yalnızca `Open` durumunda) |

## 3. Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Arka uç | Java 21, Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA (Hibernate), Bean Validation, Lombok |
| Kimlik doğrulama | JWT (jjwt 0.12): httpOnly cookie'de access + refresh token |
| Ön uç (dinamik) | JavaScript (ES6+), React 19, React Router 7, Vite, Tailwind CSS |
| Ön uç (gömülü / SSR) | Thymeleaf |
| Veritabanı | MySQL 8 |
| Harici servis | Slack Incoming Webhook |
| API dokümantasyonu | springdoc-openapi (Swagger UI) |
| Yayın | AWS EC2 (Ubuntu 24.04), Caddy (HTTPS), DuckDNS, Vercel |
| Geliştirme ortamı | IntelliJ IDEA, Git / GitHub (private depo) |

## 4. Sistem Mimarisi

### 4.1. Genel yapı

```
┌──────────────┐   /api/*  (JSON, cookie)   ┌──────────────────────────────┐      ┌────────┐
│ React (Vite) │ ─────────────────────────▶ │ Spring Boot                  │ ───▶ │ MySQL  │
│  SPA         │   /activity (HTML)         │  Controller → Service → Repo │      └────────┘
└──────────────┘ ─────────────────────────▶ │  Thymeleaf (activity.html)   │
                                            │  NotificationService (@Async)│ ───▶ Slack Webhook
                                            └──────────────────────────────┘
```

Uygulama iki parçadan oluşur:

- **React SPA (remote arayüz):** Kullanıcının etkileşimde bulunduğu dinamik sayfalar. Backend ile yalnızca REST API üzerinden JSON alışverişi yapar.
- **Spring Boot backend:** İş kurallarını, güvenliği ve veri erişimini yürütür. Ayrıca Thymeleaf ile `/activity` sayfasını sunucu tarafında HTML olarak üretir (embedded arayüz).

### 4.2. Katmanlı mimari

Backend, her özellik için bir Controller–Service çifti ve ortak domain/repository katmanlarından oluşur:

| Katman | Paket | Görevi |
|---|---|---|
| Controller | `application/*` (`auth`, `home`, `ticket`, `activity`) | HTTP isteğini karşılar, `@Valid` ile doğrular, Service'i çağırır |
| Service | `application/*` | İş kuralları (durum geçişleri, sahiplik kontrolü, puanlama koşulları) |
| Repository | `repository` | Spring Data JPA arayüzleri; SQL'i Hibernate üretir |
| Domain | `domain/models`, `domain/enums` | JPA entity'leri ve enum'lar |
| DTO / Mapper | `domain/transfer`, `domain/mapper` | Entity'lerin dışarıya doğrudan açılmaması için istek/yanıt nesneleri |
| Altyapı | `infrastructure/token`, `infrastructure/notification` | JWT, güvenlik yapılandırması, Slack bildirimi |
| Yardımcı | `tool` | `ServiceResult` (tek tip yanıt), `HashService`, regex desenleri |

Bağımlılıklar Spring'in **constructor injection** mekanizmasıyla verilir (Lombok `@RequiredArgsConstructor`). Service sınıfları `@Service`, Controller'lar `@RestController` / `@Controller` bean'leridir.

### 4.3. Bir isteğin yolculuğu

Örnek: Customer'ın `PUT /api/ticket/42` ile talebini güncellemesi.

1. **`JwtMiddleware`** (Spring Security filtresi) cookie'deki access token'ı doğrular ve kullanıcıyı `SecurityContext`'e yerleştirir.
2. **`SecurityFilterChain`** uç noktanın gerektirdiği rolü kontrol eder (`Customer` veya `Admin`).
3. **`TicketController`** gövdeyi `@Valid` ile doğrular.
4. **`TicketService`** talebin bu kullanıcıya ait ve `Open` durumunda olduğunu kontrol eder; değilse 404 / 400 döner.
5. **`TicketRepo`** değişikliği MySQL'e yazar.
6. Sonuç `ServiceResult` ile `{ success, data, message }` biçiminde döner.

### 4.4. Ön uç yapısı (`frontend/src`)

| Klasör | İçerik |
|---|---|
| `app/` | Sayfalar: `(auth)/login`, `(auth)/register`, `home`, `ticket/[ticketNumber]`, `warning` |
| `components/` | Ortak bileşenler; `RouteGuards` (ProtectedRoute / GuestRoute), `Navbar`, `TicketForm` |
| `context/` | `AccountContext`: oturumdaki kullanıcı bilgisini tüm uygulamaya sağlar |
| `lib/` | `apiFetch` (401 alınca token'ı otomatik yeniler), doğrulama, rota ve enum tanımları |

Durum yönetimi React hook'ları ile yapılır: sayfa verisi `useState` + `useEffect` ile yüklenir, oturum bilgisi `useContext(AccountContext)` ile paylaşılır.

## 5. Veritabanı Tasarımı

Veritabanı MySQL 8'dir. Şema JPA entity'lerinden Hibernate tarafından oluşturulur (`ddl-auto=update`). Tüm tablolar UUID birincil anahtar ve `createdAt` alanını ortak `BaseModel` sınıfından devralır.

| Tablo | Açıklama | İlişkiler |
|---|---|---|
| `Accounts` | Kullanıcılar (rol: Customer / Admin) | — |
| `Tickets` | Destek talepleri (numara, başlık, açıklama, durum, öncelik, kategori) | `createdBy` → Accounts (N:1), `assignedTo` → Accounts (N:1) |
| `TicketMessages` | Talep altındaki mesajlar | → Tickets (N:1), `sender` → Accounts (N:1) |
| `TicketStatusHistories` | Durum değişikliği kayıtları (eski → yeni durum) | → Tickets (N:1), `changedBy` → Accounts (N:1) |
| `SatisfactionRatings` | Kapanan talep için 1–5 puan ve yorum | → Tickets (1:1) |
| `RefreshTokens` | Refresh token'lar (yenileme, iptal) | → Accounts (N:1) |
| `LoginAttempts` | Giriş denemeleri (brute-force koruması) | → Accounts (N:1) |

```mermaid
erDiagram
    Accounts ||--o{ Tickets : "createdBy"
    Accounts |o--o{ Tickets : "assignedTo"
    Tickets ||--o{ TicketMessages : "messages"
    Accounts ||--o{ TicketMessages : "sender"
    Tickets ||--o{ TicketStatusHistories : "statusHistory"
    Accounts ||--o{ TicketStatusHistories : "changedBy"
    Tickets ||--o| SatisfactionRatings : "rating"
    Accounts ||--o{ RefreshTokens : "owner"
    Accounts ||--o{ LoginAttempts : "owner"
```

`Tickets` tablosu `TicketMessages` ve `TicketStatusHistories` ile `@OneToMany(cascade = ALL, orphanRemoval = true)` ilişkisindedir; bir talep silindiğinde mesajları ve geçmişi de silinir.

## 6. Kullanıcı Rolleri ve İş Akışı

| Rol | Yetkiler |
|---|---|
| **Customer** | Kayıt olur, talep açar; talebini yalnızca `Open` durumdayken düzenler veya siler; mesaj yazar; kapanan talebi puanlar |
| **Admin** (destek personeli) | Tüm / atanmamış / kendine atanmış talepleri listeler; talebi üstlenir; durumunu değiştirir; durum geçmişini ve `/activity` sayfasını görür |

Talep yaşam döngüsü:

```
Open ──(Admin üstlenir)──▶ InProgress ◀──▶ WaitingCustomer
                               │
                               ▼
                            Closed ──(Customer puanlar)──▶ SatisfactionRating
```

Kayıt olan her kullanıcı `Customer` rolüyle başlar; Admin yetkisi veritabanından verilir ([§12](#12-kurulum-yerel-ortam)).

## 7. Arayüz: React ve Thymeleaf

**React sayfaları (dinamik):**

| Sayfa | Yol | Açıklama |
|---|---|---|
| Giriş | `/login` | Kullanıcı adı + şifre ile giriş |
| Kayıt | `/register` | Yeni hesap oluşturma |
| Ana sayfa | `/` | Customer: kendi talepleri ve yeni talep formu. Admin: tüm / atanmamış / üstlendiği talepler |
| Talep detayı | `/ticket/{no}` | Talep bilgileri, mesajlaşma, durum değiştirme, puanlama |

Sayfalar `ProtectedRoute` / `GuestRoute` bileşenleriyle korunur: giriş yapmamış kullanıcı korumalı sayfalara, giriş yapmış kullanıcı giriş/kayıt sayfalarına gidemez.

**Thymeleaf sayfası (sunucu tarafında oluşturma):**

`/activity` sayfası Spring MVC `@Controller` tarafından modele veri eklenip `templates/activity.html` şablonuyla sunucuda HTML olarak üretilir. Admin'e şunları gösterir:

- Üstlendiği toplam talep sayısı
- Kapanan taleplerinden aldığı ortalama memnuniyet puanı
- Son 10 durum değişikliği (talep no, eski → yeni durum, tarih)

## 8. REST API

React ile Spring Boot arasındaki tüm iletişim aşağıdaki JSON uç noktaları üzerinden yapılır. Uç noktalar Swagger UI'da belgelenmiştir ve denenebilir.

| Metot | Yol | Yetki |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout` | Herkes |
| GET | `/api/auth` | Giriş yapmış kullanıcı |
| GET | `/api/home` | Customer: kendi talepleri |
| POST | `/api/home/ticket` | Customer: talep oluştur |
| GET | `/api/home/all`, `/api/home/assigned`, `/api/home/unassigned` | Admin |
| GET | `/api/ticket/{no}` | Talep sahibi veya Admin |
| POST | `/api/ticket/{no}/message` | Talep sahibi veya atanan Admin |
| PUT / DELETE | `/api/ticket/{no}` | Talep sahibi (yalnızca `Open`) |
| POST | `/api/ticket/{no}/rate` | Talep sahibi (yalnızca `Closed`) |
| PATCH | `/api/ticket/{no}/assign`, `/api/ticket/{no}/status` | Admin |
| GET | `/api/ticket/{no}/history` | Atanan Admin |
| GET | `/activity` (Thymeleaf HTML) | Admin |

Tüm yanıtlar aynı biçimdedir:

```json
{ "success": true, "data": { ... }, "message": "..." }
```

## 9. Harici Web Servis: Slack Webhook

Proje dokümanında bu konu için önerilen **Slack Incoming Webhook API** kullanılmıştır.

- Customer yeni talep oluşturduğunda `HomeService`, `NotificationService.notify()` metodunu çağırır.
- Servis, Spring'in `RestClient`'ı ile Slack webhook adresine JSON (Block Kit) mesajı **POST** eder.
- Mesajda talep numarası, başlık, kategori ve öncelik yer alır; `Urgent` talepler 🚨, `High` talepler ⚠️ ile vurgulanır.
- Metot `@Async` olduğundan kullanıcı Slack'in yanıtını beklemez. Slack'e ulaşılamazsa hata loglanır, talep oluşturma etkilenmez.
- Webhook adresi kodda değil, `SLACK_WEBHOOK_URL` ortam değişkenindedir.

## 10. Güvenlik

| Önlem | Uygulama |
|---|---|
| Kimlik doğrulama | Kayıt/giriş sonrası JWT access token (15 dk) ve refresh token (7 gün) üretilir |
| Token saklama | Token'lar **httpOnly, SameSite=Lax, Secure** cookie'lerde tutulur; JavaScript erişemez (XSS'e karşı) |
| Token yenileme | Refresh token veritabanında saklanır, her kullanımda iptal edilip yenisi verilir (rotation); çıkışta iptal edilir |
| Yetkilendirme | `SecurityFilterChain` ile rol bazlı (Customer / Admin) uç nokta erişimi |
| Sahiplik kontrolü | Service katmanında: kullanıcı başkasının talebine erişmeye çalışırsa 404 döner |
| Brute-force koruması | Son 24 saatte 10 hatalı girişten sonra hesap kilitlenir (HTTP 429) |
| Girdi doğrulama | Bean Validation (`@Valid`) ve regex desenleri |
| Şifre saklama | Şifreler düz metin olarak değil, gizli anahtarlı HMAC-SHA256 özeti olarak saklanır (`HashService`) |
| CORS | Yalnızca frontend origin'ine (`FRONTEND_URL`) izin verilir |
| Gizli bilgiler | JWT secret, veritabanı şifresi ve webhook adresi `.env` dosyasındadır; git'e eklenmez |
| Sunucu | Dışarıya yalnızca 80/443 açıktır; MySQL ve Spring portları kapalıdır, trafik HTTPS ile gelir |

## 11. Bulut Yayını (Deployment)

Uygulama canlıdır: **https://hkocaman-help-desk.vercel.app**

### 11.1. Dağıtım mimarisi

```
Tarayıcı ──HTTPS──▶ Vercel (React build + rewrite)
                      │  /api/*, /activity
                      ▼ HTTPS
                    AWS EC2 (eu-central-1, t3.small)
                      Caddy :443  ──▶  Spring Boot :8080  ──▶  MySQL :3306
                      (TLS, Let's Encrypt)   (systemd)          (yalnızca localhost)
```

| Bileşen | Platform | Açıklama |
|---|---|---|
| Frontend (React) | Vercel | GitHub'a her push'ta otomatik build alınır ve yayınlanır |
| Backend (Spring Boot) | AWS EC2, Ubuntu 24.04, t3.small, Frankfurt | Tek jar olarak `systemd` servisi şeklinde çalışır; çökerse veya sunucu yeniden başlarsa kendiliğinden kalkar |
| Veritabanı (MySQL 8) | Aynı EC2 makinesi | Yalnızca sunucu içinden erişilebilir |
| HTTPS | Caddy + DuckDNS | Let's Encrypt sertifikasını otomatik alır ve yeniler; isteği Spring'e iletir |
| Sabit adres | AWS Elastic IP | Makine yeniden başlatılsa da IP ve alan adı değişmez |

### 11.2. Tasarım kararları

- **Tek origin (Vercel rewrite):** Frontend kodunda backend adresi yoktur; istekler göreli `/api/...` adreslerine gider. Production'da Vercel bu istekleri `vercel.json` ile backend'e iletir, yerelde aynı işi Vite proxy'si yapar. Böylece tarayıcı yalnızca tek bir adresle konuşur; cookie'ler sorunsuz taşınır, CORS ve mixed content sorunu oluşmaz.

  ```json
  {
    "rewrites": [
      { "source": "/api/:path*", "destination": "https://api-hkocaman-help-desk.duckdns.org/api/:path*" },
      { "source": "/activity", "destination": "https://api-hkocaman-help-desk.duckdns.org/activity" },
      { "source": "/(.*)", "destination": "/index.html" }
    ]
  }
  ```

- **HTTPS için Caddy:** Spring'e doğrudan sertifika tanımlamak yerine önüne Caddy reverse proxy konuldu. Sertifika alma ve yenileme otomatiktir, yapılandırma üç satırdır. 
- **Yapılandırmanın koddan ayrılması:** `application.properties` yalnızca `${...}` yer tutucuları içerir; gerçek değerler sunucudaki `.env` dosyasındadır. Aynı jar her ortamda değişmeden çalışır.
- **Servis olarak çalışma:** Backend `systemd` servisi olarak (`Restart=always`, `enable`) çalışır; uygulama çökse ya da sunucu yeniden başlasa da otomatik ayağa kalkar.

### 11.3. Güncelleme akışı

| Değişiklik | Adımlar |
|---|---|
| Backend kodu | `mvn clean package` → jar sunucuya `scp` ile kopyalanır → `sudo systemctl restart helpdesk` |
| Frontend kodu | `git push` → Vercel otomatik build alır |

## 12. Kurulum (Yerel Ortam)

**Gereksinimler:** JDK 21, Maven 3.9+, Node.js 20+, MySQL 8

**1. Veritabanı**

```sql
CREATE DATABASE helpdesk CHARACTER SET utf8mb4;
```

Tablolar backend ilk açıldığında otomatik oluşur.

**2. Backend:** `backend/.env` dosyası oluşturun:

```properties
ENVIRONMENT=development
FRONTEND_URL=http://localhost:3000
DB_URL=jdbc:mysql://localhost:3306/helpdesk
DB_USER=root
DB_PASSWORD=...
JWT_SECRET=...            # Base64, en az 256 bit (ör. openssl rand -base64 48)
HASHING_SECRET=...        # rastgele uzun bir değer
SLACK_WEBHOOK_URL=https://hooks.slack.com/services/...
SECURE_COOKIE=true
```

```bash
cd backend
mvn spring-boot:run       # http://localhost:8080
```

**3. Frontend:** `frontend/.env` dosyası oluşturun (Vite proxy'sinin hedefi):

```properties
VITE_BACKEND_URL=http://localhost:8080
```

```bash
cd frontend
npm install
npm run dev               # http://localhost:3000
```

**4. Admin hesabı:** Kayıt olan her kullanıcı `Customer` rolündedir. Bir hesabı Admin yapmak için:

```sql
UPDATE Accounts SET role = 'Admin' WHERE username = 'kullanici_adi';
```

## 13. Geliştirme Süreci (Git)

Proje private GitHub deposunda geliştirilmiştir. Commit geçmişi, geliştirmenin dönem boyunca adım adım ilerlediğini gösterir:

| Tarih | Aşama |
|---|---|
| 18 Kasım | Depo oluşturuldu |
| 20 Kasım | Domain modelleri, veritabanı katmanı, controller iskeletleri |
| 21 Kasım | JWT kimlik doğrulama ve token rotation; talep listeleme/oluşturma API'leri |
| 23–24 Kasım | Talep yönetimi iş akışları, kullanıcı adıyla giriş, istek doğrulama |
| 25 Kasım | Admin aktivite sayfası (Thymeleaf), Slack bildirimleri; React kimlik doğrulama ve talep iskeleti |
| 26 Kasım | React tarafında talep iş akışlarının tamamlanması |
| 6–7 Aralık | Yayın yapılandırması (AWS, Vercel), demo uyarısı, dokümantasyon |
