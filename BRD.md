### Backend "WargaKu"

**1. Visi Proyek & Tujuan**
Membangun API backend yang *robust*, berperforma tinggi, aman, dan *developer-friendly* untuk Aplikasi Super "WargaKu". API ini harus melayani klien *mobile* dan *web admin*, dengan memanfaatkan **Lombok** secara ekstensif untuk mengurangi *boilerplate code*.

**2. Core Technology Stack**
* **Language/Framework:** Java 21 & Spring Boot 3.5.6
* **Core Utility:** **Lombok** (wajib diintegrasikan)
* **Build Tool:** Maven (Single Module)
* **Database:** PostgreSQL
* **Security:** JWT (JSON Web Tokens)
* **Integrations:** Feign Client
* **Performance:** Caching (Redis/Caffeine), Asynchronous Processing (`@Async` dengan Virtual Threads)
* **Real-time:** Spring WebSocket

**3. Arsitektur & Tanggung Jawab Package (dengan Integrasi Lombok)**

Struktur ini harus dipatuhi, dengan memaksimalkan penggunaan anotasi Lombok.

* **`controller`**
    * Berisi kelas `@RestController`. Gunakan **`@RequiredArgsConstructor`** untuk *constructor injection* `service`.
    * Gunakan **`@Slf4j`** untuk *logging*.
    * **Tanggung Jawab:** Menerima HTTP request, validasi DTO (`@Valid`), memanggil `service`, dan mengembalikan `ResponseEntity`.

* **`service`**
    * Berisi kelas `@Service`. Gunakan **`@RequiredArgsConstructor`** untuk *injection* `repository`, `service` lain, atau *utility*.
    * Gunakan **`@Slf4j`** untuk *logging* logika bisnis.
    * **Tanggung Jawab:** Inti logika bisnis, orkestrasi, dan manajemen transaksi (`@Transactional`).

* **`repository`**
    * Berisi *interface* Spring Data JPA (`extends JpaRepository<User, UUID>`). (Lombok tidak banyak digunakan di sini).

* **`entity`**
    * Berisi kelas POJO `@Entity` (JPA).
    * **Tanggung Jawab:** Representasi tabel **PostgreSQL**.
    * **Implementasi Lombok:** Gunakan **`@Getter`**, **`@Setter`**, **`@Builder`**, **`@NoArgsConstructor`**, dan **`@AllArgsConstructor`**. Hindari `@Data` atau `@EqualsAndHashCode` pada *entity* JPA untuk mencegah masalah performa dan rekursi.

* **`dto`**
    * Berisi **Java 21 Records** untuk Request dan Response (ini adalah praktik terbaik modern, *immutable* secara *default*).
    * **Alternatif (jika bukan Record):** Jika menggunakan *class*, gunakan **`@Data`** (atau `@Value` untuk *immutable*), **`@Builder`**, **`@NoArgsConstructor`**, **`@AllArgsConstructor`**.
    * *Contoh (Record):* `public record LoginRequest(String email, String password) {}`

* **`security`**
    * Berisi semua konfigurasi Spring Security 6.
    * Gunakan **`@RequiredArgsConstructor`** pada kelas `SecurityFilterChain` (jika *beans* di-*inject*), `UserDetailsService`, `JwtAuthenticationFilter`, dan `JwtTokenProvider`.
    * Gunakan **`@Slf4j`** untuk *logging* aktivitas keamanan.

* **`config`**
    * Berisi kelas `@Configuration`. Gunakan **`@RequiredArgsConstructor`** jika ada *properties* (`@Value`) atau *beans* lain yang di-*inject*.
    * **Wajib Berisi:** `AsyncConfig` (menggunakan Java 21 Virtual Threads), `CacheConfig` (Redis/Caffeine), `WebSocketConfig`, `OpenApiConfig`.

* **`client`**
    * Berisi *interface* **Feign Client** (`@FeignClient`). (Lombok tidak banyak digunakan di sini).

* **`exception`**
    * Berisi kelas *Custom Exception*.
    * Kelas `@RestControllerAdvice` (Global Exception Handler) harus menggunakan **`@Slf4j`** untuk mencatat *error* yang terjadi.

* **`enums`**
    * Berisi *Enum* global. (cth: `RoleEnum`, `ReportStatusEnum`).

* **`seeder`**
    * Kelas `@Component` (`CommandLineRunner`). Gunakan **`@RequiredArgsConstructor`** untuk meng-*inject* `repository` yang diperlukan untuk *seeding* data.
    * Gunakan **`@Slf4j`** untuk mencatat proses *seeding*.

* **`utils`**
    * Kelas *helper* statis. (Lombok tidak banyak digunakan di sini, kecuali untuk *private constructor*).

---

**4. Implementasi Fitur Kunci & Modul**

* **Modul Autentikasi & User**
    * **Endpoint:** `POST /api/v1/auth/login`, `GET /api/v1/users/me`.
    * **Alur:** `AuthController` (`@RequiredArgsConstructor`) -> `AuthService` (`@RequiredArgsConstructor`) -> `UserRepository`. `AuthService` akan menggunakan `JwtTokenProvider` (`@RequiredArgsConstructor`) dari `security`.

* **Modul Keuangan & Tagihan (Async & Feign)**
    * **Admin:** `POST /api/v1/admin/bills/generate-monthly`. *Method* di `BillingService` **wajib** `@Async`.
    * **Warga:** `GET /api/v1/bills/my-bills`, `POST /api/v1/bills/pay`.
    * **Integrasi:** `BillingService` memanggil `PaymentGatewayClient` dari `client`.
    * **Webhook:** `POST /api/v1/webhook/payments`. *Controller* menerima *callback* dan memanggil `BillingService`.

* **Modul Laporan & Keluhan**
    * **Warga:** `POST /api/v1/reports` (termasuk *upload* gambar), `GET /api/v1/reports/my-reports`.
    * **Admin:** `PUT /api/v1/admin/reports/{id}/status`.
    * Gunakan **`@Slf4j`** di `ReportService` untuk mencatat perubahan status penting.

* **Modul Pengumuman (Cache & Async)**
    * **Admin:** CRUD di `/api/v1/admin/announcements`.
    * **Warga:** `GET /api/v1/announcements`. *Method* di `AnnouncementService` **wajib** `@Cacheable`.
    * **Notifikasi:** Pembuatan pengumuman penting memicu `@Async` `NotificationService` (yang menggunakan `FcmClient`).

* **Modul Darurat / Panic Button (WebSocket - WAJIB)**
    * **Konfigurasi:** `config.WebSocketConfig`.
    * **Alur Warga:** Kirim REST `POST /api/v1/emergency/trigger`.
    * **Alur Backend:** `EmergencyController` -> `EmergencyService` (`@RequiredArgsConstructor` untuk `SimpMessagingTemplate` dan `repository`).
    * **`EmergencyService`** mencatat log ke DB **DAN** mem-broadcast pesan *real-time* ke *topic* `/topic/emergency-alerts`.
    * Gunakan **`@Slf4j`** untuk mencatat setiap *panic button event* secara detail.

---