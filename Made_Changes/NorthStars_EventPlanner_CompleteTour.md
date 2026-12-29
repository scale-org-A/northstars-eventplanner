# NorthStars Event Planner - Komple Teknik Tur ve Detaylı Dokümantasyon

**Proje:** NorthStars Event Planner
**Versiyon:** 0.1.0-SNAPSHOT
**Tarih:** 2025
**Ders:** COMP301 - Software Architectures and Tools (Fall 2025)

---

## İçindekiler

1. [Proje Genel Bakış](#1-proje-genel-bakış)
2. [Teknoloji Stack'i ve Detaylı Açıklamaları](#2-teknoloji-stacki-ve-detaylı-açıklamaları)
3. [Proje Yapısı ve Mimari](#3-proje-yapısı-ve-mimari)
4. [Infrastructure Services (Altyapı Servisleri)](#4-infrastructure-services-altyapı-servisleri)
5. [Business Services (İş Mantığı Servisleri)](#5-business-services-iş-mantığı-servisleri)
6. [Database Yapıları ve Şemaları](#6-database-yapıları-ve-şemaları)
7. [Servisler Arası İletişim ve Bağımlılıklar](#7-servisler-arası-iletişim-ve-bağımlılıklar)
8. [Her Dosyanın Detaylı Açıklaması](#8-her-dosyanın-detaylı-açıklaması)
9. [Kod Akışı ve İşleyiş Mantığı](#9-kod-akışı-ve-işleyiş-mantığı)
10. [Deployment ve Çalıştırma](#10-deployment-ve-çalıştırma)
11. [Frontend Uygulaması](#11-frontend-uygulaması)

---

## 1. Proje Genel Bakış

### 1.1 Projenin Amacı

NorthStars Event Planner, kullanıcıların etkinlikleri keşfetmesini, rezervasyon yapmasını ve ödeme işlemlerini gerçekleştirmesini sağlayan kapsamlı bir **mikroservis tabanlı** etkinlik planlama platformudur.

### 1.2 Temel Özellikler

- **Kullanıcı Yönetimi**: Kayıt, giriş, JWT (JSON Web Token - kullanıcı kimlik doğrulaması için kullanılan güvenli token standardı) tabanlı kimlik doğrulama
- **Etkinlik Kataloğu**: Etkinlikleri görüntüleme, arama, filtreleme
- **Rezervasyon Sistemi**: Etkinlik için rezervasyon oluşturma, kapasite kontrolü
- **Ödeme İşlemleri**: Stub (sahte) ödeme sağlayıcısı ile ödeme simülasyonu
- **Koltuk Tutma (Seat Hold)**: Redis (in-memory key-value veri deposu, hızlı geçici veri saklama için kullanılır) ile geçici koltuk rezervasyonu (10 dakika TTL)
- **Servis Keşfi (Service Discovery)**: Netflix Eureka (servis keşif sunucusu, mikroservislerin birbirini dinamik olarak bulmasını sağlar) ile dinamik servis kaydı
- **API Gateway**: Tek giriş noktası, rota yönetimi ve JWT doğrulama
- **Merkezi Konfigürasyon**: Spring Cloud Config (merkezi yapılandırma yönetim sunucusu, tüm servislerin ayarlarını tek noktadan yönetir) ile yapılandırma yönetimi

### 1.3 Mimari Yaklaşım

Proje, **mikroservis mimarisi** prensiplerine göre tasarlanmıştır:
- Her servis kendi veritabanına sahiptir (Database per Service pattern)
- Servisler HTTP REST API (Representational State Transfer - web servisleri arasında standart iletişim protokolü)'leri üzerinden haberleşir
- OpenFeign (deklaratif REST client kütüphanesi, servisler arası HTTP çağrılarını kolaylaştırır) ile deklaratif servisler arası iletişim
- Eureka (servis keşif sunucusu, mikroservislerin birbirini dinamik olarak bulmasını sağlar) ile dinamik servis keşfi
- API Gateway (tek giriş noktası, tüm servislere gelen istekleri yönlendiren ve JWT doğrulama yapan servis) ile merkezi erişim kontrolü

---

## 2. Teknoloji Stack'i ve Detaylı Açıklamaları

### 2.1 Backend Teknolojileri

#### 2.1.1 Java 21
- **Ne İşe Yarar:** Projenin yazıldığı programlama dili
- **Özellikler:**
  - Record types (immutable veri sınıfları, Java 14+ ile gelen özellik)
  - Pattern matching (tip kontrolü ve casting'i tek adımda yapma özelliği)
  - Virtual threads (hafif, yüksek performanslı eşzamanlılık için Project Loom özelliği)
  - Text blocks (çok satırlı string'leri kolayca yazma özelliği)
- **Projede Kullanımı:** Tüm backend servisleri Java 21 ile yazılmıştır

#### 2.1.2 Spring Boot 3.3.4
- **Ne İşe Yarar:** Hızlı uygulama geliştirme framework'ü
- **Temel Özellikleri:**
  - **Auto-configuration** (otomatik yapılandırma, Spring Boot'un bağımlılıklara göre otomatik ayar yapması): Otomatik yapılandırma
  - **Embedded servers** (gömülü sunucular, uygulamanın kendi içinde web sunucusu barındırması): Tomcat, Jetty gibi gömülü sunucular
  - **Actuator** (uygulama sağlık ve metrik bilgilerini sağlayan Spring Boot modülü): Health check, metrics endpoint'leri
  - **Starter POMs** (önceden yapılandırılmış bağımlılık grupları, hızlı proje başlatma için): Kolay bağımlılık yönetimi
- **Projede Kullanılan Spring Boot Starter'ları:**
  - `spring-boot-starter-web`: REST API (Representational State Transfer API - web servisleri için standart)'ler için
  - `spring-boot-starter-data-jpa`: PostgreSQL ile ORM (Object-Relational Mapping - nesneleri veritabanı tablolarına otomatik eşleme) için
  - `spring-boot-starter-data-mongodb`: MongoDB (NoSQL doküman-tabanlı veritabanı) erişimi için
  - `spring-boot-starter-data-redis`: Redis cache (in-memory önbellekleme sistemi) için
  - `spring-boot-starter-validation`: Bean validation (veri doğrulama annotations ile otomatik kontrol) için
  - `spring-boot-starter-actuator`: Health monitoring (uygulama sağlık durumu izleme) için

#### 2.1.3 Spring Cloud 2023.0.3
- **Ne İşe Yarar:** Mikroservis mimarisi için gerekli pattern'leri uygular
- **Bileşenler:**

##### A. Netflix Eureka (Service Discovery)
- **Kütüphane:** `spring-cloud-starter-netflix-eureka-server` ve `spring-cloud-starter-netflix-eureka-client`
- **Ne İşe Yarar:**
  - Servislerin birbirini dinamik olarak bulmasını sağlar
  - Her servis başladığında kendini Eureka'ya kaydeder
  - Diğer servisler, bir servise erişmek için IP/Port bilmesine gerek kalmadan Eureka'dan sorgular
- **Projede Kullanımı:**
  - **eureka-server**: Port 8761'de çalışır, tüm servisleri kaydeder
  - Her servis `@EnableDiscoveryClient` veya Eureka client dependency ile kayıt olur
  - Dashboard: http://localhost:8761

##### B. Spring Cloud Gateway
- **Kütüphane:** `spring-cloud-starter-gateway`
- **Ne İşe Yarar:**
  - Tek giriş noktası (Single Entry Point) sağlar
  - Routing (yönlendirme) yapar
  - Load balancing (yük dengeleme)
  - JWT authentication filter
- **Projede Kullanımı:**
  - Port 8080'de çalışır
  - `/users/**` → user-service
  - `/events/**` → event-catalog-service
  - `/bookings/**` → booking-service
  - `/payments/**` → payment-service

##### C. Spring Cloud Config Server
- **Kütüphane:** `spring-cloud-config-server`
- **Ne İşe Yarar:**
  - Merkezi konfigürasyon yönetimi
  - Tüm servislerin config'leri tek yerden yönetilir
  - Environment bazlı config (dev, prod, test)
- **Projede Kullanımı:**
  - Port 8888'de çalışır
  - Config dosyaları `config-repo/` klasöründe saklanır
  - Native profile kullanılır (Git yerine local filesystem)

##### D. OpenFeign (Declarative REST Client)
- **Kütüphane:** `spring-cloud-starter-openfeign`
- **Ne İşe Yarar:**
  - Deklaratif HTTP client
  - Interface tanımlayarak REST API çağrısı yapar
  - Eureka ile entegre çalışır (load balancing)
- **Projede Kullanımı:**
  - **booking-service** → event-catalog-service (kapasite kontrolü)
  - **booking-service** → payment-service (ödeme doğrulama)
  - **payment-service** → booking-service (webhook callback)

#### 2.1.4 Spring Data JPA (Hibernate)
- **Kütüphane:** `spring-boot-starter-data-jpa`
- **Ne İşe Yarar:**
  - Object-Relational Mapping (ORM)
  - Repository pattern ile database işlemleri
  - JPQL (Java Persistence Query Language - JPA için SQL benzeri sorgu dili)
- **Temel Anotasyonlar:**
  - `@Entity`: Veritabanı tablosunu temsil eder
  - `@Table`: Tablo adını belirtir
  - `@Id`: Primary key
  - `@GeneratedValue`: Otomatik ID üretimi
  - `@Column`: Sütun özellikleri
- **Projede Kullanımı:**
  - User, Booking, Payment entity'leri
  - PostgreSQL ile kullanılır

#### 2.1.5 Spring Data MongoDB
- **Kütüphane:** `spring-boot-starter-data-mongodb`
- **Ne İşe Yarar:**
  - MongoDB için repository pattern
  - Document-based NoSQL database erişimi
- **Temel Anotasyonlar:**
  - `@Document`: MongoDB collection
  - `@Id`: Document ID (MongoDB ObjectId)
- **Projede Kullanımı:**
  - Event entity'si MongoDB'de saklanır
  - Esnek şema yapısı sayesinde etkinlik verileri için uygundur

#### 2.1.6 Spring Data Redis
- **Kütüphane:** `spring-boot-starter-data-redis`
- **Ne İşe Yarar:**
  - In-memory cache (RAM'de tutulan hızlı erişimli önbellek)
  - Key-value store (anahtar-değer çifti şeklinde veri saklama)
  - TTL (Time To Live - verinin ne kadar süre saklanacağını belirten süre) desteği
- **Projede Kullanımı:**
  - Seat hold (koltuk tutma) mekanizması
  - Key formatı: `hold:eventId:userId`
  - TTL: 10 dakika (konfigüre edilebilir)

#### 2.1.7 JWT (JSON Web Token) - jjwt 0.12.3
- **Kütüphane:**
  - `io.jsonwebtoken:jjwt-api`
  - `io.jsonwebtoken:jjwt-impl`
  - `io.jsonwebtoken:jjwt-jackson`
- **Ne İşe Yarar:**
  - Stateless authentication
  - Token içinde kullanıcı bilgileri taşınır
  - Secret key ile imzalanır
- **JWT Yapısı:**
  ```
  Header.Payload.Signature
  ```
  - **Header**: Algoritma ve token tipi
  - **Payload**: Kullanıcı bilgileri (claims)
  - **Signature**: Secret key ile oluşturulan imza
- **Projede Kullanımı:**
  - user-service: Token üretir (`JwtUtil`)
  - gateway: Token doğrular (`JwtAuthenticationFilter`)
  - Payload'da: userId, username, roles bilgileri

#### 2.1.8 BCrypt Password Encoder
- **Kütüphane:** `spring-security-crypto`
- **Ne İşe Yarar:**
  - Şifre hashleme
  - Güvenli şifre saklama
  - Salt ile hashleme (her kullanıcı için farklı)
- **Projede Kullanımı:**
  - user-service'de şifreler BCrypt ile hashlenip saklanır
  - Login sırasında `passwordEncoder.matches()` ile doğrulama

#### 2.1.9 Jakarta Validation
- **Kütüphane:** `spring-boot-starter-validation`
- **Ne İşe Yarar:**
  - Bean validation
  - Request DTO'larda input kontrolü
- **Temel Anotasyonlar:**
  - `@NotNull`: Null olamaz
  - `@NotBlank`: Boş string olamaz
  - `@Min`, `@Max`: Sayısal değer kontrolü
  - `@Future`: Gelecek tarih kontrolü
  - `@Email`: Email formatı kontrolü
- **Projede Kullanımı:**
  - EventRequest: title, description, date validation
  - BookingRequest: eventId, userId validation

#### 2.1.10 Springdoc OpenAPI
- **Kütüphane:** `springdoc-openapi-starter-webmvc-ui` (2.2.0)
- **Ne İşe Yarar:**
  - Swagger UI (API dokümantasyonunu görsel olarak gösteren ve test etmeyi sağlayan arayüz) otomatik oluşturma
  - API dokümantasyonu
- **Projede Kullanımı:**
  - event-catalog-service'de kullanılmış
  - `/swagger-ui.html` üzerinden erişilebilir

### 2.2 Database Teknolojileri

#### 2.2.1 PostgreSQL 16
- **Ne İşe Yarar:** İlişkisel veritabanı (RDBMS) (Relational Database Management System - tablolar arası ilişkilerle veri saklama sistemi)
- **Özellikler:**
  - ACID compliance (Atomicity, Consistency, Isolation, Durability - veritabanı işlemlerinin güvenilirliğini garanti eden özellikler)
  - Transactions (işlem bütünlüğü, tüm adımlar başarılı olmazsa geri alma)
  - Foreign keys, constraints (yabancı anahtarlar ve kısıtlamalar, veri bütünlüğünü sağlayan kurallar)
  - UUID support (Universally Unique Identifier - benzersiz kimlik desteği)
- **Projede Kullanımı:**
  - **userdb**: User servisi için
  - **bookingdb**: Booking servisi için
  - **paymentdb**: Payment servisi için
- **Port:** 5432
- **Connection String Örneği:**
  ```
  jdbc:postgresql://localhost:5432/userdb
  ```

#### 2.2.2 MongoDB 7
- **Ne İşe Yarar:** NoSQL document database
- **Özellikler:**
  - Document-based (JSON benzeri)
  - Flexible schema (esnek şema, sabit tablo yapısı gerektirmeyen veri modeli)
  - Horizontal scaling (yatay ölçekleme, daha fazla sunucu ekleyerek kapasiteyi artırma)
  - Index support (indeks desteği, hızlı veri sorgulaması için)
- **Projede Kullanımı:**
  - **northstars** database: Event koleksiyonu
  - 60+ örnek etkinlik verisi seed edilir
- **Port:** 27017
- **Connection String:**
  ```
  mongodb://localhost:27017/northstars
  ```

#### 2.2.3 Redis 7.2
- **Ne İşe Yarar:** In-memory key-value store (bellekte anahtar-değer deposu, çok hızlı veri erişimi)
- **Özellikler:**
  - Çok hızlı (microsecond latency)
  - TTL (expiration) desteği
  - Pub/Sub messaging (Publish/Subscribe - mesajlaşma deseni, yayıncı-abone modeli)
  - Data structures (string, list, set, hash)
- **Projede Kullanımı:**
  - Seat hold mekanizması
  - Key: `hold:eventId:userId`
  - Value: "1"
  - TTL: 10 dakika
- **Port:** 6379

### 2.3 Build ve Deployment Araçları

#### 2.3.1 Apache Maven 3.9+
- **Ne İşe Yarar:** Build automation ve dependency management
- **Temel Kavramlar:**
  - **POM (Project Object Model)**: pom.xml dosyası
  - **Dependencies**: Kütüphane bağımlılıkları
  - **Plugins**: Build işlemleri (compile, package, test)
  - **Multi-module project**: Alt modüller
- **Maven Komutları:**
  ```bash
  ./mvnw clean package       # Tüm servisleri derle
  ./mvnw test                # Testleri çalıştır
  ./mvnw spring-boot:run     # Servisi çalıştır
  ```

#### 2.3.2 Docker ve Docker Compose
- **Ne İşe Yarar:** Containerization
- **Docker Compose Servisleri:**
  - `postgres`: PostgreSQL container
  - `mongo`: MongoDB container
  - `redis`: Redis container
- **Volumes:**
  - `pgdata`: PostgreSQL verisi
  - `mongodata`: MongoDB verisi
- **Init Scripts:**
  - `postgres-init.sql`: PostgreSQL veritabanlarını oluşturur
  - `mongo-init.js`: MongoDB northstars database'ini oluşturur

#### 2.3.3 Render Cloud Platform
- **Ne İşe Yarar:** Cloud deployment
- **Özellikler:**
  - Free tier
  - Auto-scaling
  - Environment variables
  - Health checks
- **Projede Kullanımı:**
  - Her servis için ayrı `render-*.yaml` dosyası
  - 7 servis deploy edilir

### 2.4 Frontend Teknolojileri

#### 2.4.1 Vanilla JavaScript
- **Ne İşe Yarar:** Frontend logic
- **Dosyalar:**
  - `api.js`: Backend API çağrıları
  - `app.js`: UI logic ve event handling

#### 2.4.2 HTML5 & CSS3
- **Ne İşe Yarar:** UI tasarımı
- **Dosyalar:**
  - `index.html`: Ana sayfa
  - `style.css`: Stil dosyası

---

## 3. Proje Yapısı ve Mimari

### 3.1 Dizin Yapısı

```
NorthStars_EventPlanner/
├── .mvn/                          # Maven wrapper dosyaları
├── AssignmentFiles/               # Proje dökümanları (PDF)
├── config-repo/                   # Config Server dosyaları
│   └── application.yml            # Paylaşılan konfigürasyon
├── docker/                        # Docker init scripts
│   └── initdb/
│       ├── postgres-init.sql     # PostgreSQL schema
│       ├── mongo-init.js         # MongoDB init
│       └── events.json           # Event seed data (60+ etkinlik)
├── eureka-server/                # Service Discovery
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/northstars/eureka/
│       │   └── EurekaServerApplication.java
│       └── resources/application.yml
├── config-server/                # Configuration Server
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/northstars/config/
│       │   └── ConfigServerApplication.java
│       └── resources/application.yml
├── gateway/                      # API Gateway
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/northstars/gateway/
│       │   ├── ApiGatewayApplication.java
│       │   └── filter/
│       │       └── JwtAuthenticationFilter.java
│       └── resources/application.yml
├── services/                     # Business Services
│   ├── user-service/
│   │   ├── pom.xml
│   │   └── src/main/java/com/northstars/user/
│   │       ├── UserServiceApplication.java
│   │       ├── domain/User.java
│   │       ├── dto/
│   │       │   ├── LoginRequest.java
│   │       │   ├── LoginResponse.java
│   │       │   ├── RegisterRequest.java
│   │       │   ├── TokenValidationResponse.java
│   │       │   └── UserResponse.java
│   │       ├── repository/UserRepository.java
│   │       ├── security/
│   │       │   ├── JwtUtil.java
│   │       │   └── SecurityConfig.java
│   │       ├── service/UserService.java
│   │       └── web/UserController.java
│   ├── event-catalog-service/
│   │   ├── pom.xml
│   │   └── src/main/java/com/northstars/eventcatalog/
│   │       ├── EventCatalogServiceApplication.java
│   │       ├── config/EventDataSeeder.java
│   │       ├── domain/Event.java
│   │       ├── dto/
│   │       │   ├── EventRequest.java
│   │       │   └── EventResponse.java
│   │       ├── exception/GlobalExceptionHandler.java
│   │       ├── mapper/EventMapper.java
│   │       ├── repository/EventRepository.java
│   │       ├── service/EventService.java
│   │       └── web/EventCatalogController.java
│   ├── booking-service/
│   │   ├── pom.xml
│   │   └── src/main/java/com/northstars/booking/
│   │       ├── BookingServiceApplication.java
│   │       ├── client/
│   │       │   ├── EventCatalogServiceClient.java
│   │       │   └── PaymentServiceClient.java
│   │       ├── domain/Booking.java
│   │       ├── dto/
│   │       │   ├── BookingRequest.java
│   │       │   ├── BookingResponse.java
│   │       │   ├── EventResponse.java
│   │       │   ├── PaymentCallbackRequest.java
│   │       │   └── PaymentResponse.java
│   │       ├── repository/BookingRepository.java
│   │       ├── service/BookingService.java
│   │       └── web/BookingController.java
│   └── payment-service/
│       ├── pom.xml
│       └── src/main/java/com/northstars/payment/
│           ├── PaymentServiceApplication.java
│           ├── client/BookingServiceClient.java
│           ├── domain/Payment.java
│           ├── dto/
│           │   ├── PaymentCallbackRequest.java
│           │   ├── PaymentRequest.java
│           │   └── PaymentResponse.java
│           ├── repository/PaymentRepository.java
│           ├── service/PaymentService.java
│           └── web/PaymentController.java
├── frontend/                     # Web UI
│   ├── index.html
│   ├── css/style.css
│   └── js/
│       ├── api.js
│       └── app.js
├── render-*.yaml                 # Render deployment configs (7 adet)
├── docker-compose.yml            # Docker infrastructure
├── .env                          # Environment variables
├── pom.xml                       # Root POM (parent)
├── mvnw, mvnw.cmd               # Maven wrapper
├── start-app.sh                  # Startup script (Unix)
├── start-app.bat                 # Startup script (Windows)
└── README.md                     # Proje dokümantasyonu
```

### 3.2 Mikroservis Mimarisi

```
┌─────────────────────────────────────────────────────────────┐
│                         KULLANICI                            │
│                      (Browser/Postman)                       │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (8080)                        │
│  - JWT Authentication Filter                                 │
│  - Route: /users/** → user-service                          │
│  - Route: /events/** → event-catalog-service                │
│  - Route: /bookings/** → booking-service                    │
│  - Route: /payments/** → payment-service                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              Eureka Server (8761)                            │
│              Service Registry                                │
│  - user-service                                              │
│  - event-catalog-service                                     │
│  - booking-service                                           │
│  - payment-service                                           │
└─────────────────────────────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┬─────────────┐
        ▼                ▼                ▼             ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ User Service │ │Event Catalog │ │Booking Srv   │ │Payment Srv   │
│   (9090)     │ │Service(8082) │ │  (dynamic)   │ │  (dynamic)   │
├──────────────┤ ├──────────────┤ ├──────────────┤ ├──────────────┤
│ PostgreSQL   │ │  MongoDB     │ │ PostgreSQL   │ │ PostgreSQL   │
│   (userdb)   │ │ (northstars) │ │  (bookingdb) │ │  (paymentdb) │
└──────────────┘ └──────────────┘ │   + Redis    │ └──────────────┘
                                   └──────────────┘
```

### 3.3 Servis Portları

| Servis | Port | Database | Eureka Kayıt |
|--------|------|----------|--------------|
| Eureka Server | 8761 | - | Hayır |
| Config Server | 8888 | - | Hayır |
| API Gateway | 8080 | - | Evet |
| User Service | 9090 | PostgreSQL (userdb) | Evet |
| Event Catalog | 8082 | MongoDB (northstars) | Evet |
| Booking Service | Dynamic (0) | PostgreSQL + Redis | Evet |
| Payment Service | Dynamic (0) | PostgreSQL | Evet |

**Not:** Dynamic port (0) kullanan servisler, Eureka'ya rastgele bir portla kaydolur.

---

## 4. Infrastructure Services (Altyapı Servisleri)

### 4.1 Eureka Server (Service Discovery) (servis keşif sunucusu, tüm mikroservislerin kayıt olduğu ve birbirini bulduğu merkezi sunucu)

#### 4.1.1 Amaç
Mikroservislerin birbirini dinamik olarak bulmasını sağlar. Her servis başladığında Eureka'ya kaydolur ve diğer servislerin IP/Port bilgilerine Eureka üzerinden erişir.

#### 4.1.2 Dosya Yapısı
```
eureka-server/
├── pom.xml
└── src/main/
    ├── java/com/northstars/eureka/
    │   └── EurekaServerApplication.java
    └── resources/
        └── application.yml
```

#### 4.1.3 pom.xml Analizi

```xml
<dependencies>
    <!-- Eureka Server -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
    </dependency>

    <!-- Actuator (health checks) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

**Bağımlılıklar:**
- `spring-cloud-starter-netflix-eureka-server`: Eureka Server kütüphanesi
- `spring-boot-starter-actuator`: Health check endpoint'leri (/actuator/health)

#### 4.1.4 EurekaServerApplication.java

```java
@SpringBootApplication
@EnableEurekaServer  // Eureka Server'ı aktif eder
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
```

**Anotasyonlar:**
- `@SpringBootApplication`: Spring Boot uygulaması olduğunu belirtir
  - `@Configuration`: Bean tanımlamaları
  - `@EnableAutoConfiguration`: Otomatik konfigürasyon
  - `@ComponentScan`: Component taraması
- `@EnableEurekaServer`: Bu uygulamayı Eureka Server yapar

#### 4.1.5 application.yml

```yaml
server:
  port: 8761  # Eureka Server portu

spring:
  application:
    name: eureka-server

eureka:
  client:
    register-with-eureka: false   # Kendini kaydetme
    fetch-registry: false         # Registry'yi çekme
  server:
    renewal-percent-threshold: 0.5  # Yenileme eşiği

management:
  endpoints.web.exposure.include: health,info
```

**Konfigürasyon Açıklamaları:**
- `register-with-eureka: false`: Eureka Server kendini kaydetmez
- `fetch-registry: false`: Başka Eureka'dan registry bilgisi çekmez
- `renewal-percent-threshold: 0.5`: Self-preservation threshold (%50)
- `management.endpoints`: Actuator endpoint'leri

#### 4.1.6 Eureka Dashboard
- **URL:** http://localhost:8761
- **Özellikler:**
  - Kayıtlı servisleri görüntüleme
  - Servis instance sayıları
  - Health status
  - Uptime bilgisi

---

### 4.2 Config Server (Centralized Configuration)

#### 4.2.1 Amaç
Tüm servislerin konfigürasyonlarını merkezi bir yerden yönetir. Environment bazlı (dev, prod, test) farklı config'ler sağlayabilir.

#### 4.2.2 Dosya Yapısı
```
config-server/
├── pom.xml
└── src/main/
    ├── java/com/northstars/config/
    │   └── ConfigServerApplication.java
    └── resources/
        └── application.yml
```

#### 4.2.3 pom.xml Analizi

```xml
<dependencies>
    <!-- Config Server -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-config-server</artifactId>
    </dependency>

    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

#### 4.2.4 ConfigServerApplication.java

```java
@SpringBootApplication
@EnableConfigServer  // Config Server'ı aktif eder
public class ConfigServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
```

**Anotasyonlar:**
- `@EnableConfigServer`: Config Server özelliklerini aktif eder

#### 4.2.5 application.yml

```yaml
server:
  port: 8888  # Config Server portu

spring:
  application:
    name: config-server
  cloud:
    config:
      server:
        native:
          search-locations: file:../config-repo  # Local klasör
  profiles:
    active: native  # Native (filesystem) profili aktif

management:
  endpoints.web.exposure.include: health,info
```

**Konfigürasyon Açıklamaları:**
- `native.search-locations`: Config dosyalarının bulunduğu klasör
- `profiles.active: native`: Git yerine local filesystem kullan
- Config dosyaları `config-repo/application.yml` içinde

#### 4.2.6 config-repo/application.yml

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
```

Bu config, tüm servisler tarafından paylaşılır. Her servis başladığında Config Server'dan çeker.

---

### 4.3 API Gateway

#### 4.3.1 Amaç
- Tek giriş noktası (Single Entry Point)
- Routing (yönlendirme)
- JWT authentication
- Load balancing
- Rate limiting (gelecekte eklenebilir)

#### 4.3.2 Dosya Yapısı
```
gateway/
├── pom.xml
└── src/main/
    ├── java/com/northstars/gateway/
    │   ├── ApiGatewayApplication.java
    │   └── filter/
    │       └── JwtAuthenticationFilter.java
    └── resources/
        └── application.yml
```

#### 4.3.3 pom.xml Analizi

```xml
<dependencies>
    <!-- Spring Cloud Gateway (Reactive) -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-gateway</artifactId>
    </dependency>

    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>

    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- JWT Dependencies -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

**Önemli Notlar:**
- `spring-cloud-gateway`: **Reactive** (WebFlux) tabanlıdır, Spring MVC değildir
- `jjwt`: JWT token parse ve validation için

#### 4.3.4 ApiGatewayApplication.java

```java
@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
```

Basit bir başlangıç sınıfı. Gateway routing'i `application.yml`'de tanımlıdır.

#### 4.3.5 application.yml

```yaml
server:
  port: 8080  # Gateway portu

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service  # Load-balanced URI
          predicates:
            - Path=/users/**       # /users/** istekleri user-service'e

        - id: event-catalog-service
          uri: lb://event-catalog-service
          predicates:
            - Path=/events/**

        - id: booking-service
          uri: lb://booking-service
          predicates:
            - Path=/bookings/**

        - id: payment-service
          uri: lb://payment-service
          predicates:
            - Path=/payments/**

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

jwt:
  secret: ${JWT_SECRET:NorthStarsSecretKeyForJwtTokenGeneration2025MustBeLongEnough}
```

**Routing Açıklamaları:**
- `uri: lb://service-name`: Load-balanced, Eureka'dan IP/Port alır
- `predicates.Path`: Path matching (örnek: /users/** tüm /users altını eşleştirir)
- `jwt.secret`: JWT doğrulama için secret key

#### 4.3.6 JwtAuthenticationFilter.java

**Amaç:** Her isteği JWT token kontrolünden geçirir (public endpoint'ler hariç).

```java
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final SecretKey secretKey;

    // Public endpoints (kimlik doğrulama gerektirmez)
    private static final List<String> PUBLIC_PATHS = List.of(
        "/users/ping",
        "/users/register",
        "/users/login",
        "/events/ping",
        "/events",        // GET /events (liste)
        "/bookings/ping",
        "/payments/ping",
        "/actuator"
    );

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // Public path kontrolü
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        // Authorization header kontrolü
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("Missing or invalid Authorization header for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);  // "Bearer " kısmını çıkar

        try {
            // JWT token doğrulama
            Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            String userId = claims.getSubject();
            String username = claims.get("username", String.class);
            String roles = claims.get("roles", String.class);

            // Kullanıcı bilgilerini header'lara ekle (downstream servislere gönder)
            ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", userId)
                .header("X-Username", username != null ? username : "")
                .header("X-User-Roles", roles != null ? roles : "")
                .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (JwtException | IllegalArgumentException e) {
            logger.error("JWT validation failed: {}", e.getMessage());
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.equals(publicPath) || path.startsWith(publicPath + "/")) {
                return true;
            }
        }
        // GET /events ve /events/{id} de public
        if (path.matches("/events(/[^/]+)?$")) {
            return true;
        }
        return false;
    }

    @Override
    public int getOrder() {
        return -1;  // Öncelikli çalışır (diğer filterlerden önce)
    }
}
```

**Önemli Metodlar:**
- `filter()`: Her istek için çalışır
  - Public path kontrolü
  - JWT parse ve validate
  - Claims'den kullanıcı bilgileri çıkarma
  - Custom header'lar ekleme (X-User-Id, X-Username, X-User-Roles)
- `isPublicPath()`: Public endpoint kontrolü
- `getOrder()`: Filter sırası (-1 = en yüksek öncelik)

**Reactive Programming Notları:**
- `Mono<Void>`: Asenkron operasyon döner
- `ServerWebExchange`: Request ve Response wrapper
- `chain.filter()`: Sonraki filter'a geç

---

## 5. Business Services (İş Mantığı Servisleri)

### 5.1 User Service

#### 5.1.1 Amaç
- Kullanıcı kaydı (registration)
- Kullanıcı girişi (login)
- JWT token üretimi
- Token validation

#### 5.1.2 Dosya Yapısı
```
user-service/
├── pom.xml
└── src/main/java/com/northstars/user/
    ├── UserServiceApplication.java
    ├── domain/
    │   └── User.java               # Entity
    ├── dto/
    │   ├── LoginRequest.java
    │   ├── LoginResponse.java
    │   ├── RegisterRequest.java
    │   ├── TokenValidationResponse.java
    │   └── UserResponse.java
    ├── repository/
    │   └── UserRepository.java      # JPA Repository
    ├── security/
    │   ├── JwtUtil.java             # JWT işlemleri
    │   └── SecurityConfig.java      # BCrypt config
    ├── service/
    │   └── UserService.java         # Business logic
    └── web/
        └── UserController.java      # REST endpoints
```

#### 5.1.3 pom.xml Analizi

```xml
<dependencies>
    <!-- Web (REST API) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- JPA + PostgreSQL -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- JDBC -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jdbc</artifactId>
    </dependency>

    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>

    <!-- BCrypt (Password Hashing) -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-crypto</artifactId>
    </dependency>
</dependencies>
```

#### 5.1.4 application.yml

```yaml
spring:
  application:
    name: user-service
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:userdb}
    username: ${DB_USER:user}
    password: ${DB_PASSWORD:password}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update    # Otomatik tablo oluştur/güncelle
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect

server:
  port: 9090
  address: 0.0.0.0

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_URI:http://localhost:8761/eureka/}
    fetch-registry: true
    register-with-eureka: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30

# JWT Configuration
jwt:
  secret: ${JWT_SECRET:northstars-event-planner-secret-key-change-in-production}
  expiration-ms: ${JWT_EXPIRATION_MS:3600000}  # 1 saat

# User service specific configurations
user:
  password:
    bcrypt-strength: 10
  validation:
    username-min-length: 3
    username-max-length: 50
    password-min-length: 8

logging:
  level:
    com.northstars.user: DEBUG
    org.springframework.security: DEBUG
```

**Konfigürasyon Açıklamaları:**
- `ddl-auto: update`: JPA otomatik tablo oluşturur/günceller
- `jwt.expiration-ms`: Token geçerlilik süresi (1 saat)
- `bcrypt-strength: 10`: BCrypt hash maliyeti (yüksek = daha güvenli, yavaş)

#### 5.1.5 Domain: User.java

```java
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 64)
    private String username;

    @Column(unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 255)
    private String roles = "USER";  // USER, ORGANIZER, ADMIN (comma-separated)

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Constructors, Getters, Setters...
}
```

**JPA Anotasyonları:**
- `@Entity`: JPA entity
- `@Table(name = "users")`: Tablo adı
- `@Id`: Primary key
- `@GeneratedValue(strategy = GenerationType.UUID)`: UUID otomatik üretimi
- `@Column`: Sütun özellikleri
  - `unique`: Tekil alan
  - `nullable`: NULL olabilir mi
  - `length`: Maksimum karakter sayısı

**Database Mapping:**
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    roles VARCHAR(255) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL
);
```

#### 5.1.6 Repository: UserRepository.java

```java
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Spring Data JPA Query Methods
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
```

**Spring Data JPA Metodları:**
- `findByUsername`: WHERE username = ?
- `findByEmail`: WHERE email = ?
- `existsByUsername`: SELECT COUNT(*) WHERE username = ? > 0
- `existsByEmail`: SELECT COUNT(*) WHERE email = ? > 0

**JpaRepository'den Gelen Metodlar:**
- `save()`: INSERT veya UPDATE
- `findById()`: SELECT WHERE id = ?
- `findAll()`: SELECT * FROM users
- `deleteById()`: DELETE WHERE id = ?
- `count()`: SELECT COUNT(*)

#### 5.1.7 Security: JwtUtil.java

```java
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtUtil(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration-ms}") long expirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // JWT Token Üretimi
    public String generateToken(UUID userId, String username, String roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
            .subject(userId.toString())         // Subject: userId
            .claim("username", username)        // Custom claim
            .claim("roles", roles)              // Custom claim
            .issuedAt(now)                      // Oluşturma zamanı
            .expiration(expiryDate)             // Geçerlilik süresi
            .signWith(secretKey)                // İmza
            .compact();
    }

    // JWT Token Doğrulama
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    // Claims Çıkarma
    public Claims getClaims(String token) {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    // UserId Çıkarma
    public UUID getUserIdFromToken(String token) {
        Claims claims = getClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    // Username Çıkarma
    public String getUsernameFromToken(String token) {
        Claims claims = getClaims(token);
        return claims.get("username", String.class);
    }
}
```

**JWT Token Yapısı:**
```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VySWQiLCJ1c2VybmFtZSI6ImRlbW8iLCJyb2xlcyI6IlVTRVIiLCJpYXQiOjE3MDAwMDAwMDAsImV4cCI6MTcwMDAzNjAwMH0.signature
```
- **Header**: `{"alg":"HS256"}`
- **Payload**: `{"sub":"userId","username":"demo","roles":"USER","iat":1700000000,"exp":1700036000}`
- **Signature**: HMAC-SHA256(header.payload, secretKey)

#### 5.1.8 Security: SecurityConfig.java

```java
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**BCryptPasswordEncoder:**
- Şifreleri güvenli şekilde hashler
- Salt otomatik eklenir (her kullanıcı için farklı)
- Örnek hash: `$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy`

#### 5.1.9 Service: UserService.java

```java
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Constructor injection
    public UserService(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Kullanıcı Kaydı
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Username kontrolü
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Email kontrolü
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Şifreyi hashle
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // User oluştur ve kaydet
        User user = new User(request.getUsername(), request.getEmail(), hashedPassword);
        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    // Kullanıcı Girişi
    public LoginResponse login(LoginRequest request) {
        // Kullanıcıyı bul
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        // Şifre kontrolü
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        // JWT token üret
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoles());

        return new LoginResponse(token, jwtUtil.getExpirationMs() / 1000);
    }

    // Token Doğrulama
    public TokenValidationResponse validateToken(String token) {
        try {
            if (!jwtUtil.validateToken(token)) {
                return new TokenValidationResponse(false, null, null, null);
            }
            Claims claims = jwtUtil.getClaims(token);
            UUID userId = UUID.fromString(claims.getSubject());
            String username = claims.get("username", String.class);
            String roles = claims.get("roles", String.class);
            return new TokenValidationResponse(true, userId, username, roles);
        } catch (Exception e) {
            return new TokenValidationResponse(false, null, null, null);
        }
    }

    // Entity -> DTO dönüşümü
    private UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRoles(),
            user.getCreatedAt()
        );
    }
}
```

**Business Logic Açıklamaları:**
- `@Transactional`: Database transaction yönetimi
- `passwordEncoder.encode()`: BCrypt hash
- `passwordEncoder.matches()`: Hash karşılaştırma
- DTO pattern: Entity'leri doğrudan expose etmez

#### 5.1.10 Controller: UserController.java

```java
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    // Health Check
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("user-ok");
    }

    // Kullanıcı Kaydı
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        try {
            UserResponse response = userService.register(request);
            return ResponseEntity.status(201).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Kullanıcı Girişi
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }
    }

    // Profil Bilgisi
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@RequestParam(required = false) UUID userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        return userService.getUserById(userId)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Token Doğrulama (Gateway için)
    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(
        @RequestHeader("Authorization") String authHeader
    ) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.ok(new TokenValidationResponse(false, null, null, null));
        }
        String token = authHeader.substring(7);
        TokenValidationResponse response = userService.validateToken(token);
        return ResponseEntity.ok(response);
    }
}
```

**REST Endpoint'leri:**
- `GET /users/ping`: Health check
- `POST /users/register`: Yeni kullanıcı kaydı
- `POST /users/login`: Giriş ve JWT token alma
- `GET /users/me?userId=xxx`: Kullanıcı profili
- `GET /users/{id}`: ID ile kullanıcı bilgisi
- `POST /users/validate-token`: Token doğrulama (Gateway için)

**HTTP Status Kodları:**
- `200 OK`: Başarılı
- `201 Created`: Kayıt başarılı
- `400 Bad Request`: Geçersiz input
- `401 Unauthorized`: Kimlik doğrulama hatası
- `404 Not Found`: Kullanıcı bulunamadı

---

### 5.2 Event Catalog Service

#### 5.2.1 Amaç
- Etkinlikleri listeleme
- Etkinlik arama ve filtreleme (kategori, lokasyon)
- Etkinlik CRUD (Create, Read, Update, Delete - temel veritabanı işlemleri) işlemleri
- Kapasite yönetimi (increment/decrement)
- Etkinlik durumu yönetimi (DRAFT, PUBLISHED, CANCELED)

#### 5.2.2 Dosya Yapısı
```
event-catalog-service/
├── pom.xml
└── src/main/java/com/northstars/eventcatalog/
    ├── EventCatalogServiceApplication.java
    ├── config/
    │   └── EventDataSeeder.java       # Seed data (60+ etkinlik)
    ├── domain/
    │   └── Event.java                 # MongoDB Document
    ├── dto/
    │   ├── EventRequest.java
    │   └── EventResponse.java
    ├── exception/
    │   └── GlobalExceptionHandler.java  # Global exception handling
    ├── mapper/
    │   └── EventMapper.java           # DTO <-> Entity mapper
    ├── repository/
    │   └── EventRepository.java       # MongoDB Repository
    ├── service/
    │   └── EventService.java          # Business logic
    └── web/
        └── EventCatalogController.java # REST endpoints
```

#### 5.2.3 pom.xml Analizi

```xml
<dependencies>
    <!-- Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- MongoDB -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-mongodb</artifactId>
    </dependency>

    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>

    <!-- Springdoc OpenAPI (Swagger) -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.2.0</version>
    </dependency>
</dependencies>
```

**Önemli Plugin:**
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <parameters>true</parameters>  <!-- @PathVariable("id") yazmadan çalışır -->
    </configuration>
</plugin>
```

#### 5.2.4 application.yml

```yaml
spring:
  application:
    name: event-catalog-service
  data:
    mongodb:
      uri: ${MONGODB_URI:mongodb://localhost:27017/northstars}
      auto-index-creation: true

server:
  port: 8082

eureka:
  client:
    enabled: true
    service-url:
      defaultZone: ${EUREKA_URI:http://localhost:8761/eureka/}
    fetch-registry: true
    register-with-eureka: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30

# Event catalog specific configurations
event:
  pagination:
    default-page-size: 20
    max-page-size: 100
  cache:
    ttl-minutes: 5

logging:
  level:
    com.northstars.event: DEBUG
    org.springframework.data.mongodb: DEBUG
```

#### 5.2.5 Domain: Event.java

```java
@Document(collection = "events")
public class Event {

    @Id
    private String id;  // MongoDB ObjectId (String olarak saklanır)

    private String title;
    private String description;
    private String category;      // Müzik, Tiyatro, Spor, Teknoloji, Sanat
    private String location;
    private LocalDateTime date;   // Tarih + Saat
    private int capacity;         // Toplam kapasite
    private double price;         // TRY cinsinden fiyat
    private String organizerId;   // Organizatör kullanıcı ID'si
    private String status;        // DRAFT, PUBLISHED, CANCELED

    // Constructors, Getters, Setters...
}
```

**MongoDB Mapping:**
```json
{
  "_id": "507f1f77bcf86cd799439011",
  "title": "Tarkan - Harbiye Açıkhava",
  "description": "Megastar ile unutulmaz bir yaz akşamı.",
  "category": "Müzik",
  "location": "İstanbul",
  "date": "2025-06-15T20:00:00",
  "capacity": 5000,
  "price": 1500.0,
  "organizerId": null,
  "status": "PUBLISHED"
}
```

**MongoDB vs PostgreSQL:**
- MongoDB: Schema-less, JSON-like documents
- PostgreSQL: Strict schema, relational tables
- Event için MongoDB seçilme nedeni: Esnek şema, kolay genişletilebilir

#### 5.2.6 Repository: EventRepository.java

```java
@Repository
public interface EventRepository extends MongoRepository<Event, String> {

    // Query Methods (Spring Data MongoDB otomatik implement eder)
    List<Event> findByCategory(String category);
    List<Event> findByLocation(String location);
    List<Event> findByCategoryAndLocation(String category, String location);
}
```

**MongoDB Query Örnekleri:**
- `findByCategory("Müzik")`: `db.events.find({category: "Müzik"})`
- `findByLocation("İstanbul")`: `db.events.find({location: "İstanbul"})`
- `findByCategoryAndLocation("Müzik", "İstanbul")`: `db.events.find({category: "Müzik", location: "İstanbul"})`

#### 5.2.7 Service: EventService.java

```java
@Service
public class EventService {

    private final EventRepository eventRepository;

    // CRUD İşlemleri

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(String id) {
        return eventRepository.findById(id);
    }

    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }

    public Optional<Event> updateEvent(String id, Event updatedEvent) {
        return eventRepository.findById(id)
            .map(existing -> {
                existing.setTitle(updatedEvent.getTitle());
                existing.setDescription(updatedEvent.getDescription());
                existing.setLocation(updatedEvent.getLocation());
                existing.setDate(updatedEvent.getDate());
                existing.setCategory(updatedEvent.getCategory());
                existing.setCapacity(updatedEvent.getCapacity());
                existing.setPrice(updatedEvent.getPrice());
                if (updatedEvent.getStatus() != null) {
                    existing.setStatus(updatedEvent.getStatus());
                }
                return eventRepository.save(existing);
            });
    }

    public boolean deleteEventById(String id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Arama ve Filtreleme

    public List<Event> searchEvents(String category, String location) {
        if (category != null && !category.isBlank() && location != null && !location.isBlank()) {
            return eventRepository.findByCategoryAndLocation(category, location);
        } else if (category != null && !category.isBlank()) {
            return eventRepository.findByCategory(category);
        } else if (location != null && !location.isBlank()) {
            return eventRepository.findByLocation(location);
        } else {
            return eventRepository.findAll();
        }
    }

    // Durum Yönetimi

    public Optional<Event> publishEvent(String id) {
        return eventRepository.findById(id)
            .map(existing -> {
                existing.setStatus("PUBLISHED");
                return eventRepository.save(existing);
            });
    }

    public Optional<Event> cancelEvent(String id) {
        return eventRepository.findById(id)
            .map(existing -> {
                existing.setStatus("CANCELED");
                return eventRepository.save(existing);
            });
    }

    // Kapasite Yönetimi (Booking Service çağırır)

    public Optional<Event> decrementCapacity(String id) {
        return eventRepository.findById(id)
            .filter(event -> event.getCapacity() > 0)
            .map(event -> {
                event.setCapacity(event.getCapacity() - 1);
                return eventRepository.save(event);
            });
    }

    public Optional<Event> incrementCapacity(String id) {
        return eventRepository.findById(id)
            .map(event -> {
                event.setCapacity(event.getCapacity() + 1);
                return eventRepository.save(event);
            });
    }
}
```

**Business Logic:**
- CRUD operations
- Search with multiple filters
- Status transitions (DRAFT → PUBLISHED → CANCELED)
- Capacity management (thread-safe değil, iyileştirilebilir)

#### 5.2.8 Controller: EventCatalogController.java

```java
@RestController
@RequestMapping("/api/events")  // NOT: Gateway'de /events/** olarak route edilmiş
public class EventCatalogController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    // Health Check
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("event-catalog-ok");
    }

    // Tüm Etkinlikleri Getir
    @GetMapping
    public ResponseEntity<List<EventResponse>> getAll() {
        List<EventResponse> responses = eventService.getAllEvents()
            .stream()
            .map(eventMapper::toResponse)
            .toList();
        return ResponseEntity.ok(responses);
    }

    // Arama
    @GetMapping("/search")
    public ResponseEntity<List<EventResponse>> search(
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String location
    ) {
        List<EventResponse> responses = eventService.searchEvents(category, location)
            .stream()
            .map(eventMapper::toResponse)
            .toList();
        return ResponseEntity.ok(responses);
    }

    // ID'ye Göre Getir
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable String id) {
        return eventService.getEventById(id)
            .map(event -> ResponseEntity.ok(eventMapper.toResponse(event)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Oluştur
    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {
        Event eventToSave = eventMapper.toDomain(request);
        Event saved = eventService.createEvent(eventToSave);
        return ResponseEntity.status(201).body(eventMapper.toResponse(saved));
    }

    // Güncelle
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> update(
        @PathVariable String id,
        @Valid @RequestBody EventRequest request
    ) {
        Event eventUpdateInfo = eventMapper.toDomain(request);
        return eventService.updateEvent(id, eventUpdateInfo)
            .map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Sil
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        boolean deleted = eventService.deleteEventById(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Yayınla
    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publish(@PathVariable String id) {
        return eventService.publishEvent(id)
            .map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // İptal Et
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancel(@PathVariable String id) {
        return eventService.cancelEvent(id)
            .map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Kapasite Azalt (Internal - Booking Service için)
    @PostMapping("/internal/{id}/decrement-capacity")
    public ResponseEntity<EventResponse> decrementCapacity(@PathVariable String id) {
        return eventService.decrementCapacity(id)
            .map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))
            .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    // Kapasite Artır (Internal - Booking Service için)
    @PostMapping("/internal/{id}/increment-capacity")
    public ResponseEntity<EventResponse> incrementCapacity(@PathVariable String id) {
        return eventService.incrementCapacity(id)
            .map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
```

**REST Endpoints:**
- `GET /api/events/ping`: Health check
- `GET /api/events`: Tüm etkinlikler
- `GET /api/events/search?category=Müzik&location=İstanbul`: Arama
- `GET /api/events/{id}`: Detay
- `POST /api/events`: Yeni etkinlik
- `PUT /api/events/{id}`: Güncelle
- `DELETE /api/events/{id}`: Sil
- `PATCH /api/events/{id}/publish`: Yayınla
- `PATCH /api/events/{id}/cancel`: İptal
- `POST /api/events/internal/{id}/decrement-capacity`: Kapasite azalt
- `POST /api/events/internal/{id}/increment-capacity`: Kapasite artır

**Gateway Route:**
Gateway `/events/**` path'ini bu servise yönlendirir, yani `/api/events` değil `/events` olarak erişilir.

#### 5.2.9 Config: EventDataSeeder.java

```java
@Component
public class EventDataSeeder implements CommandLineRunner {

    private final EventRepository eventRepository;

    @Override
    public void run(String... args) throws Exception {
        // Veritabanı doluysa seed etme
        if (eventRepository.count() > 0) {
            return;
        }

        System.out.println("⏳ Veritabanı boş, etkinlik verileri yükleniyor...");

        List<Event> events = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // 60+ etkinlik oluştur (Müzik, Tiyatro, Teknoloji, Spor, Sanat)
        events.add(createEvent("Tarkan - Harbiye Açıkhava", "Megastar ile unutulmaz bir yaz akşamı.",
                               "İstanbul", now.plusDays(10), "Müzik", 5000, 1500.0));
        // ... daha fazla etkinlik

        eventRepository.saveAll(events);
        System.out.println("🚀 Etkinlik verileri başarıyla yüklendi!");
    }

    private Event createEvent(String title, String description, String location,
                             LocalDateTime date, String category, Integer capacity, Double price) {
        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setLocation(location);
        event.setDate(date);
        event.setCategory(category);
        event.setCapacity(capacity);
        event.setPrice(price);
        event.setStatus("PUBLISHED");
        return event;
    }
}
```

**CommandLineRunner:**
- Uygulama başladığında otomatik çalışır
- Veritabanı boşsa 60+ örnek etkinlik ekler
- Kategoriler: Müzik (10), Tiyatro (10), Teknoloji & Eğitim (10), Spor (10), Sanat & Kültür (10)

#### 5.2.10 Exception: GlobalExceptionHandler.java

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation hatalarını yakala
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
        MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    // Genel hatalar
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralErrors(Exception ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Beklenmeyen bir hata oluştu.");
        errorResponse.put("details", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
```

**Global Exception Handling:**
- `@RestControllerAdvice`: Tüm controller'larda geçerli
- `MethodArgumentNotValidException`: Validation hataları (@Valid)
- Kullanıcıya temiz hata mesajları döner

---

## 6. Database Yapıları ve Şemaları

### 6.1 PostgreSQL Şemaları

#### 6.1.1 userdb (User Service)

**init script:** `docker/initdb/postgres-init.sql`

```sql
CREATE DATABASE userdb;
\connect userdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(64) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    roles VARCHAR(255) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT NOW()
);

INSERT INTO users (username, email, password_hash)
VALUES ('demo', 'demo@northstars.dev', 'demo123') ON CONFLICT DO NOTHING;
```

**Tablo Yapısı:**
- **id**: UUID primary key (otomatik üretilir)
- **username**: Unique, kullanıcı adı
- **email**: Unique, email adresi
- **password_hash**: BCrypt hash'lenmiş şifre
- **roles**: Roller (USER, ORGANIZER, ADMIN - comma-separated)
- **created_at**: Kayıt tarihi

#### 6.1.2 bookingdb (Booking Service)

```sql
CREATE DATABASE bookingdb;
\connect bookingdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE bookings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    event_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    payment_id UUID,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);
```

**Tablo Yapısı:**
- **id**: UUID primary key
- **user_id**: Hangi kullanıcı (User service'den)
- **event_id**: Hangi etkinlik (Event Catalog service'den, MongoDB ID)
- **status**: PENDING, CONFIRMED, CANCELED, EXPIRED
- **payment_id**: İlişkili ödeme ID'si (Payment service'den)
- **created_at**: Rezervasyon zamanı
- **updated_at**: Son güncelleme zamanı

**Foreign Key Olmama Nedeni:**
- Mikroservis mimarisi: Her servis kendi database'ine sahip
- Cross-database foreign key desteklenmez
- Referential integrity uygulama seviyesinde sağlanır

#### 6.1.3 paymentdb (Payment Service)

```sql
CREATE DATABASE paymentdb;
\connect paymentdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'TRY',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    provider_ref VARCHAR(255),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);
```

**Tablo Yapısı:**
- **id**: UUID primary key
- **booking_id**: İlişkili rezervasyon ID'si
- **amount**: Ödeme tutarı (10 digit, 2 decimal)
- **currency**: Para birimi (TRY, USD, EUR)
- **status**: PENDING, SUCCEEDED, FAILED, REFUNDED
- **provider_ref**: Harici ödeme sağlayıcısı referansı
- **created_at**: Ödeme zamanı
- **updated_at**: Son güncelleme zamanı

### 6.2 MongoDB Şeması

#### 6.2.1 northstars.events (Event Catalog Service)

**init script:** `docker/initdb/mongo-init.js`

```javascript
const dbName = 'northstars';
const dbx = db.getSiblingDB(dbName);
dbx.createCollection('events');

// events.json'dan seed data yükle
try {
  const file = cat('/docker-entrypoint-initdb.d/events.json');
  const docs = JSON.parse(file);
  if (Array.isArray(docs)) {
    dbx.events.insertMany(docs, { ordered: false });
  }
} catch (e) {
  // ignore
}
```

**Document Yapısı:**
```json
{
  "_id": "507f1f77bcf86cd799439011",
  "title": "Tarkan - Harbiye Açıkhava",
  "description": "Megastar ile unutulmaz bir yaz akşamı.",
  "category": "Müzik",
  "location": "İstanbul",
  "date": "2025-06-15T20:00:00.000Z",
  "capacity": 4998,
  "price": 1500.0,
  "organizerId": null,
  "status": "PUBLISHED"
}
```

**Index'ler:**
- `_id`: Otomatik (unique)
- `auto-index-creation: true`: Spring Data MongoDB otomatik index oluşturur

### 6.3 Redis Key-Value Pairs

#### 6.3.1 Seat Hold Keys

**Key Pattern:** `hold:eventId:userId`

**Örnek:**
```
Key: hold:507f1f77bcf86cd799439011:a1b2c3d4-5678-90ab-cdef-1234567890ab
Value: "1"
TTL: 600 seconds (10 dakika)
```

**Kullanım:**
- Booking oluşturulduğunda set edilir
- TTL dolunca otomatik silinir
- Booking confirm/cancel olunca manuel silinir

---

## 7. Servisler Arası İletişim ve Bağımlılıklar

### 7.1 İletişim Diyagramı

```
┌─────────────────┐
│  User Service   │
│     (9090)      │
└─────────────────┘
        │
        │ JWT Token
        ▼
┌─────────────────┐
│   API Gateway   │
│     (8080)      │
└─────────────────┘
        │
        ├────────────────────┬────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│Event Catalog Srv│  │ Booking Service │  │ Payment Service │
│     (8082)      │◄─┤    (dynamic)    │◄─┤    (dynamic)    │
└─────────────────┘  └─────────────────┘  └─────────────────┘
                             │                     │
                             └─────────────────────┘
```

### 7.2 OpenFeign Client'ları

#### 7.2.1 EventCatalogServiceClient (Booking Service'de)

**Dosya:** `booking-service/client/EventCatalogServiceClient.java`

```java
@FeignClient(
    name = "event-catalog-service",  // Eureka'dan bulur
    url = "${spring.cloud.openfeign.client.config.event-catalog-service.url:}"
)
public interface EventCatalogServiceClient {

    @GetMapping("/events/{id}")
    EventResponse getEventById(@PathVariable("id") String eventId);

    @PostMapping("/events/internal/{id}/decrement-capacity")
    EventResponse decrementCapacity(@PathVariable("id") String eventId);

    @PostMapping("/events/internal/{id}/increment-capacity")
    EventResponse incrementCapacity(@PathVariable("id") String eventId);
}
```

**Kullanım Senaryosu:**
1. Booking oluştururken: `getEventById()` ile event var mı, PUBLISHED mı, kapasite var mı kontrol et
2. Booking confirm olunca: `decrementCapacity()` ile kapasiteyi azalt
3. Booking cancel olunca: `incrementCapacity()` ile kapasiteyi artır

**Load Balancing:**
- `lb://event-catalog-service`: Eureka'dan instance'ları al, round-robin load balancing yap
- Manuel URL belirtilmişse (url config), direct connection

#### 7.2.2 PaymentServiceClient (Booking Service'de)

**Dosya:** `booking-service/client/PaymentServiceClient.java`

```java
@FeignClient(
    name = "payment-service",
    url = "${spring.cloud.openfeign.client.config.payment-service.url:}"
)
public interface PaymentServiceClient {

    @GetMapping("/payments/{id}")
    PaymentResponse getPaymentById(@PathVariable("id") UUID paymentId);

    @GetMapping("/payments/booking/{bookingId}")
    PaymentResponse getPaymentByBookingId(@PathVariable("bookingId") UUID bookingId);
}
```

**Kullanım Senaryosu:**
1. Booking confirm edilirken: `getPaymentById()` ile ödeme SUCCEEDED mı kontrol et
2. Payment callback handling: Booking'e ödeme bilgisi ekle

#### 7.2.3 BookingServiceClient (Payment Service'de)

**Dosya:** `payment-service/client/BookingServiceClient.java`

```java
@FeignClient(
    name = "booking-service",
    url = "${spring.cloud.openfeign.client.config.booking-service.url:}"
)
public interface BookingServiceClient {

    @PostMapping("/bookings/internal/{bookingId}/payment-callback")
    void paymentCallback(
        @PathVariable("bookingId") UUID bookingId,
        @RequestBody PaymentCallbackRequest callback
    );
}
```

**Kullanım Senaryosu:**
1. Ödeme işlendikten sonra: `paymentCallback()` ile Booking Service'e bildir
2. Asenkron çağrı (retry mekanizması ile)

### 7.3 İletişim Akışları

#### 7.3.1 Booking Oluşturma Akışı

```
1. User → Gateway: POST /bookings
2. Gateway → Booking Service: JWT doğrula, route et
3. Booking Service → Event Catalog Service: GET /events/{id} (Feign)
   - Event var mı?
   - Status PUBLISHED mı?
   - Capacity > 0 mı?
4. Booking Service → Redis: SET hold:eventId:userId (TTL 10 min)
5. Booking Service → PostgreSQL: INSERT booking (status=PENDING)
6. Booking Service → User: 201 Created + BookingResponse
```

#### 7.3.2 Ödeme ve Onay Akışı

```
1. User → Gateway: POST /payments
2. Gateway → Payment Service: Route
3. Payment Service → PostgreSQL: INSERT payment (status=SUCCEEDED in stub mode)
4. Payment Service → Booking Service: POST /bookings/internal/{id}/payment-callback (Async)
   - Retry 3 kez
   - Exponential backoff
5. Booking Service:
   - payment_id set et
   - status = CONFIRMED
   - Event Catalog: POST /events/internal/{id}/decrement-capacity
   - Redis: DELETE hold key
6. User: Payment ve Booking confirmed
```

#### 7.3.3 Booking İptal Akışı

```
1. User → Gateway: POST /bookings/{id}/cancel
2. Gateway → Booking Service: Route
3. Booking Service:
   - status = CANCELED check
   - If CONFIRMED: Event Catalog: POST /events/internal/{id}/increment-capacity
   - Redis: DELETE hold key
   - PostgreSQL: UPDATE booking status=CANCELED
4. User: 200 OK
```

### 7.4 Hata Yönetimi

#### 7.4.1 Feign Error Handling

**Default Behavior:**
- 4xx/5xx HTTP hatalarında `FeignException` fırlatır
- Catch edilmezse 500 Internal Server Error döner

**Projede:**
```java
try {
    EventResponse event = eventCatalogClient.getEventById(eventId);
} catch (Exception e) {
    logger.error("Failed to validate event: {}", e.getMessage());
    throw new IllegalArgumentException("Invalid event or event not available");
}
```

#### 7.4.2 Retry Mekanizması (Payment Callback)

```java
@Async
public void sendPaymentCallbackAsync(Payment payment) {
    int attempts = 0;
    boolean success = false;

    while (attempts < maxRetryAttempts && !success) {
        attempts++;
        try {
            bookingServiceClient.paymentCallback(payment.getBookingId(), callback);
            success = true;
        } catch (Exception e) {
            logger.error("Failed to send payment callback (attempt {}): {}", attempts, e.getMessage());
            if (attempts < maxRetryAttempts) {
                Thread.sleep(retryDelayMs * attempts);  // Exponential backoff
            }
        }
    }
}
```

**Retry Stratejisi:**
- Max 3 deneme
- 1. deneme: Hemen
- 2. deneme: 1 saniye sonra
- 3. deneme: 2 saniye sonra

---

## 8. Her Dosyanın Detaylı Açıklaması

### 8.1 Root Dizin Dosyaları

#### 8.1.1 pom.xml (Root POM)

**Satır 1-6:** XML header ve Maven POM schema
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
```

**Satır 8-12:** Project coordinates (GAV)
```xml
    <groupId>com.northstars</groupId>
    <artifactId>northstars-eventplanner</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <packaging>pom</packaging>  <!-- Multi-module parent -->
    <name>NorthStars_EventPlanner</name>
```
- **groupId**: Organizasyon ID (reverse domain)
- **artifactId**: Proje adı
- **version**: Semantic versioning
- **packaging:pom**: Bu bir parent POM (alt modüller var)

**Satır 14-18:** Properties (versiyon yönetimi)
```xml
    <properties>
        <java.version>21</java.version>
        <spring.boot.version>3.3.4</spring.boot.version>
        <spring.cloud.version>2023.0.3</spring.cloud.version>
    </properties>
```

**Satır 20-37:** Dependency Management (BOM - Bill of Materials)
```xml
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring.boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring.cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
```
- **dependencyManagement**: Alt modüllerde versiyon belirtilmeden kullanılabilir
- **scope:import**: Bu POM'un tüm dependency'lerini import et

**Satır 39-47:** Modules (alt projeler)
```xml
    <modules>
        <module>eureka-server</module>
        <module>config-server</module>
        <module>gateway</module>
        <module>services/user-service</module>
        <module>services/event-catalog-service</module>
        <module>services/booking-service</module>
        <module>services/payment-service</module>
    </modules>
```

**Satır 49-73:** Build configuration
```xml
    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <version>${spring.boot.version}</version>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.13.0</version>
                    <configuration>
                        <source>${java.version}</source>
                        <target>${java.version}</target>
                        <release>${java.version}</release>
                        <parameters>true</parameters>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
```

#### 8.1.2 docker-compose.yml

**Satır 1-2:** Version
```yaml
version: "3.9"
services:
```

**Satır 3-13:** PostgreSQL container
```yaml
  postgres:
    image: postgres:16
    container_name: ns-postgres
    environment:
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
      - ./docker/initdb/postgres-init.sql:/docker-entrypoint-initdb.d/postgres-init.sql:ro
```
- **image**: PostgreSQL 16
- **environment**: .env'den değişkenler
- **volumes**:
  - `pgdata`: Persistent storage
  - `postgres-init.sql`: Init script (read-only)

**Satır 15-23:** MongoDB container
```yaml
  mongo:
    image: mongo:7
    container_name: ns-mongo
    ports:
      - "27017:27017"
    volumes:
      - mongodata:/data/db
      - ./docker/initdb/mongo-init.js:/docker-entrypoint-initdb.d/mongo-init.js:ro
      - ./docker/initdb/events.json:/docker-entrypoint-initdb.d/events.json:ro
```

**Satır 25-30:** Redis container
```yaml
  redis:
    image: redis:7.2-alpine
    container_name: ns-redis
    ports:
      - "${REDIS_PORT}:6379"
    command: ["redis-server", "--save", "", "--appendonly", "no"]
```
- **command**: Persistence disabled (in-memory only)

**Satır 32-34:** Volumes
```yaml
volumes:
  pgdata:
  mongodata:
```

#### 8.1.3 .env

```
POSTGRES_USER=user
POSTGRES_PASSWORD=password
USER_DB=userdb
BOOKING_DB=bookingdb
MONGO_DB=northstars
REDIS_PORT=6379
```
- Docker Compose için environment variables
- **Güvenlik Notu:** Production'da secret manager kullanılmalı

#### 8.1.4 mvnw ve mvnw.cmd

**Maven Wrapper:**
- Maven'ı sistem genelinde kurmadan kullanmayı sağlar
- Her proje kendi Maven versiyonunu taşır
- `mvnw clean package`: Unix/Linux/Mac
- `mvnw.cmd clean package`: Windows

---

## 9. Kod Akışı ve İşleyiş Mantığı

### 9.1 Tam Kullanıcı Senaryosu: Etkinlik Rezervasyonu

#### Adım 1: Kullanıcı Kaydı

**Request:**
```http
POST http://localhost:8080/users/register
Content-Type: application/json

{
  "username": "ahmet",
  "email": "ahmet@example.com",
  "password": "MySecurePass123"
}
```

**İşlem Adımları:**
1. Gateway: Public path (`/users/register`), JWT kontrolü yapma
2. Gateway → User Service: Route
3. UserController.register():
   - `@RequestBody` ile JSON → RegisterRequest DTO
4. UserService.register():
   - `existsByUsername()` kontrolü (PostgreSQL query)
   - `existsByEmail()` kontrolü
   - `passwordEncoder.encode()`: BCrypt hash
   - `userRepository.save()`: INSERT INTO users
5. Response: UserResponse DTO (201 Created)

**PostgreSQL Query:**
```sql
SELECT COUNT(*) FROM users WHERE username = 'ahmet';  -- exists check
INSERT INTO users (id, username, email, password_hash, roles, created_at)
VALUES (gen_random_uuid(), 'ahmet', 'ahmet@example.com', '$2a$10$...', 'USER', NOW());
```

**Response:**
```json
{
  "id": "a1b2c3d4-5678-90ab-cdef-1234567890ab",
  "username": "ahmet",
  "email": "ahmet@example.com",
  "roles": ["USER"],
  "createdAt": "2025-01-15T10:30:00"
}
```

#### Adım 2: Kullanıcı Girişi

**Request:**
```http
POST http://localhost:8080/users/login
Content-Type: application/json

{
  "username": "ahmet",
  "password": "MySecurePass123"
}
```

**İşlem Adımları:**
1. UserService.login():
   - `findByUsername()`: User nesnesini getir
   - `passwordEncoder.matches()`: Şifre kontrolü
   - `jwtUtil.generateToken()`: JWT üret
2. JWT Token yapısı:
   - Header: `{"alg":"HS256"}`
   - Payload: `{"sub":"userId","username":"ahmet","roles":"USER","iat":xxx,"exp":xxx}`
   - Signature: HMAC-SHA256

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhMWIyYzNkNC01Njc4LTkwYWItY2RlZi0xMjM0NTY3ODkwYWIiLCJ1c2VybmFtZSI6ImFobWV0Iiwicm9sZXMiOiJVU0VSIiwiaWF0IjoxNzAwMDAwMDAwLCJleHAiOjE3MDAwMzYwMDB9.signature",
  "expiresIn": 3600
}
```

#### Adım 3: Etkinlikleri Listeleme

**Request:**
```http
GET http://localhost:8080/events
Authorization: Bearer eyJhbGciOi...
```

**İşlem Adımları:**
1. Gateway: JWT kontrolü (`JwtAuthenticationFilter`)
   - Token parse
   - Claims çıkar: userId, username, roles
   - Header'lara ekle: `X-User-Id`, `X-Username`, `X-User-Roles`
2. Gateway → Event Catalog Service: Route
3. EventCatalogController.getAll():
   - `eventService.getAllEvents()`: MongoDB'den tüm events
   - `eventMapper.toResponse()`: Entity → DTO
4. Response: EventResponse listesi

**MongoDB Query:**
```javascript
db.events.find({})
```

**Response:**
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "title": "Tarkan - Harbiye Açıkhava",
    "description": "Megastar ile unutulmaz bir yaz akşamı.",
    "category": "Müzik",
    "location": "İstanbul",
    "date": "2025-06-15T20:00:00",
    "capacity": 5000,
    "price": 1500.0
  },
  ...
]
```

#### Adım 4: Rezervasyon Oluşturma

**Request:**
```http
POST http://localhost:8080/bookings
Authorization: Bearer eyJhbGciOi...
Content-Type: application/json

{
  "eventId": "507f1f77bcf86cd799439011",
  "userId": "a1b2c3d4-5678-90ab-cdef-1234567890ab"
}
```

**İşlem Adımları:**
1. Gateway: JWT doğrulama, route
2. BookingService.createBooking():
   - **Validation**: eventId ve userId null değil mi?
   - **Feign Call**: `eventCatalogClient.getEventById(eventId)`
     - Event var mı?
     - Status == "PUBLISHED" mı?
     - Capacity > 0 mı?
   - **Duplicate Check**: `existsByUserIdAndEventIdAndStatusNot(userId, eventId, "CANCELED")`
   - **Capacity Check**: `countByEventIdAndStatus(eventId, "CONFIRMED")` < capacity
   - **Redis Seat Hold**: `SET hold:eventId:userId "1" EX 600`
   - **PostgreSQL**: INSERT INTO bookings (status=PENDING)
3. Response: BookingResponse (201 Created)

**Feign HTTP Call:**
```http
GET http://event-catalog-service:8082/api/events/507f1f77bcf86cd799439011
```

**Redis Command:**
```
SET hold:507f1f77bcf86cd799439011:a1b2c3d4-5678-90ab-cdef-1234567890ab "1" EX 600
```

**PostgreSQL Query:**
```sql
INSERT INTO bookings (id, user_id, event_id, status, payment_id, created_at)
VALUES (gen_random_uuid(), 'a1b2c3d4-...', '507f1f77...', 'PENDING', NULL, NOW());
```

**Response:**
```json
{
  "id": "b1b2c3d4-5678-90ab-cdef-1234567890cd",
  "userId": "a1b2c3d4-5678-90ab-cdef-1234567890ab",
  "eventId": "507f1f77bcf86cd799439011",
  "status": "PENDING",
  "paymentId": null,
  "createdAt": "2025-01-15T10:35:00"
}
```

#### Adım 5: Ödeme İşlemi

**Request:**
```http
POST http://localhost:8080/payments
Authorization: Bearer eyJhbGciOi...
Content-Type: application/json

{
  "bookingId": "b1b2c3d4-5678-90ab-cdef-1234567890cd",
  "amount": 1500.00,
  "currency": "TRY"
}
```

**İşlem Adımları:**
1. PaymentService.createPayment():
   - **Create Payment**: INSERT INTO payments (status=SUCCEEDED in stub mode)
   - **Provider Ref**: Generate "STUB-xxxxx"
   - **Async Callback**: `sendPaymentCallbackAsync()`
2. PaymentService.sendPaymentCallbackAsync():
   - **Feign Call**: `bookingServiceClient.paymentCallback(bookingId, callback)`
   - **Retry**: 3 attempts with exponential backoff
3. BookingService.handlePaymentCallback():
   - **Update Booking**: payment_id set, status=CONFIRMED
   - **Feign Call**: `eventCatalogClient.decrementCapacity(eventId)`
   - **Redis Delete**: DEL hold key

**PostgreSQL (Payment):**
```sql
INSERT INTO payments (id, booking_id, amount, currency, status, provider_ref, created_at)
VALUES (gen_random_uuid(), 'b1b2c3d4-...', 1500.00, 'TRY', 'SUCCEEDED', 'STUB-a1b2c3d4', NOW());
```

**Feign HTTP Call (Async):**
```http
POST http://booking-service/bookings/internal/b1b2c3d4-5678-90ab-cdef-1234567890cd/payment-callback
Content-Type: application/json

{
  "paymentId": "p1b2c3d4-5678-90ab-cdef-1234567890de",
  "status": "SUCCEEDED"
}
```

**PostgreSQL (Booking Update):**
```sql
UPDATE bookings
SET payment_id = 'p1b2c3d4-...', status = 'CONFIRMED', updated_at = NOW()
WHERE id = 'b1b2c3d4-...';
```

**MongoDB (Capacity Decrement):**
```javascript
db.events.updateOne(
  { _id: ObjectId("507f1f77bcf86cd799439011") },
  { $inc: { capacity: -1 } }
)
```

**Redis Delete:**
```
DEL hold:507f1f77bcf86cd799439011:a1b2c3d4-5678-90ab-cdef-1234567890ab
```

**Response:**
```json
{
  "id": "p1b2c3d4-5678-90ab-cdef-1234567890de",
  "bookingId": "b1b2c3d4-5678-90ab-cdef-1234567890cd",
  "amount": 1500.00,
  "currency": "TRY",
  "status": "SUCCEEDED",
  "providerRef": "STUB-a1b2c3d4",
  "createdAt": "2025-01-15T10:36:00"
}
```

---

## 10. Deployment ve Çalıştırma

### 10.1 Local Development

#### Adım 1: Docker Infrastructure Başlat
```bash
# PostgreSQL, MongoDB, Redis container'larını başlat
docker compose up -d

# Kontrol et
docker ps
```

#### Adım 2: Servisleri Derle
```bash
# Tüm servisleri derle (testleri atla)
./mvnw clean package -DskipTests

# Veya Windows'ta
mvnw.cmd clean package -DskipTests
```

#### Adım 3: Servisleri Başlat (Sırayla)

**Terminal 1: Eureka Server**
```bash
java -jar eureka-server/target/*.jar
```
Eureka başlayana kadar bekle (8761 portu)

**Terminal 2: Config Server**
```bash
java -jar config-server/target/*.jar
```

**Terminal 3: Gateway**
```bash
java -jar gateway/target/*.jar
```
Eureka'ya kayıt olana kadar bekle

**Terminal 4-7: Business Services**
```bash
java -jar services/user-service/target/*.jar
java -jar services/event-catalog-service/target/*.jar
java -jar services/booking-service/target/*.jar
java -jar services/payment-service/target/*.jar
```

#### Adım 4: Health Check
```bash
curl http://localhost:8080/users/ping
curl http://localhost:8080/events/ping
curl http://localhost:8080/bookings/ping
curl http://localhost:8080/payments/ping
```

#### Adım 5: Eureka Dashboard
http://localhost:8761

### 10.2 Startup Scripts

#### start-app.sh (Unix/Linux/Mac)

Tüm adımları otomatikleştirir:
1. Docker containers başlat
2. Maven build
3. Servisleri sırayla başlat
4. Health check

```bash
chmod +x start-app.sh
./start-app.sh
```

#### start-app.bat (Windows)

Windows için eşdeğer script.

```cmd
start-app.bat
```

### 10.3 Render Deployment

#### Render Config Files (render-*.yaml)

Her servis için ayrı config:
- `render-eureka.yaml`
- `render-config.yaml`
- `render-gateway.yaml`
- `render-user.yaml`
- `render-event.yaml`
- `render-booking.yaml`
- `render-payment.yaml`

**Örnek: render-eureka.yaml**
```yaml
services:
  - type: web
    name: northstars-eureka
    env: java
    buildCommand: ./mvnw clean package -pl eureka-server -DskipTests
    startCommand: java -jar eureka-server/target/*.jar
    envVars:
      - key: SERVER_PORT
        value: 8761
```

**Deployment Steps:**
1. Render Dashboard'da yeni service oluştur
2. GitHub repo bağla
3. render-*.yaml dosyasını seç
4. Environment variables ekle
5. Deploy

### 10.4 Environment Variables (Production)

```bash
# User Service
JWT_SECRET=<strong-secret-key>
JWT_EXPIRATION_MS=3600000
DB_HOST=<postgres-host>
DB_PORT=5432
DB_NAME=userdb
DB_USER=<username>
DB_PASSWORD=<password>
EUREKA_URI=https://northstars-eureka.onrender.com/eureka/

# Event Catalog Service
MONGODB_URI=mongodb+srv://<user>:<pass>@<cluster>.mongodb.net/northstars

# Booking Service
REDIS_HOST=<redis-host>
REDIS_PORT=6379
EVENT_CATALOG_URL=https://northstars-event-catalog.onrender.com
PAYMENT_SERVICE_URL=https://northstars-payment.onrender.com

# Payment Service
BOOKING_SERVICE_URL=https://northstars-booking.onrender.com
```

---

## 11. Frontend Uygulaması

### 11.1 Dosya Yapısı

```
frontend/
├── index.html        # Ana HTML dosyası
├── css/
│   └── style.css     # Stil dosyası
└── js/
    ├── api.js        # Backend API çağrıları
    └── app.js        # UI logic
```

### 11.2 index.html

**Temel Yapı:**
- Navbar (Login/Register/Logout)
- Auth modal (Login/Register form)
- Events grid
- Booking modal
- Payment modal

### 11.3 js/api.js

**Backend API Client:**
```javascript
const API_BASE = 'http://localhost:8080';
let authToken = localStorage.getItem('token');

// API Functions
async function register(username, email, password) {
  const response = await fetch(`${API_BASE}/users/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, email, password })
  });
  return response.json();
}

async function login(username, password) {
  const response = await fetch(`${API_BASE}/users/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  });
  const data = await response.json();
  if (data.token) {
    authToken = data.token;
    localStorage.setItem('token', authToken);
  }
  return data;
}

async function getEvents() {
  const response = await fetch(`${API_BASE}/events`, {
    headers: { 'Authorization': `Bearer ${authToken}` }
  });
  return response.json();
}

async function createBooking(eventId, userId) {
  const response = await fetch(`${API_BASE}/bookings`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`
    },
    body: JSON.stringify({ eventId, userId })
  });
  return response.json();
}

async function createPayment(bookingId, amount, currency) {
  const response = await fetch(`${API_BASE}/payments`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`
    },
    body: JSON.stringify({ bookingId, amount, currency })
  });
  return response.json();
}
```

### 11.4 js/app.js

**UI Logic:**
- DOM manipulation
- Event listeners
- Modal açma/kapatma
- Form validation
- API call orchestration

---

## 12. Tüm Servis Kodlarının Satır Satır Açıklaması

Bu bölümde, projedeki 4 ana business servisin (user-service, event-catalog-service, booking-service, payment-service) tüm Java dosyalarının satır satır detaylı açıklamaları yer almaktadır.

### 12.1 User Service - Tüm Dosyalar

#### 12.1.1 UserServiceApplication.java

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/UserServiceApplication.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user;` - Bu dosyanın Java paket yapısını tanımlar, tüm user service sınıfları com.northstars.user paketi altındadır
- **Satır 2:** `import org.springframework.boot.SpringApplication;` - Spring Boot uygulamasını başlatmak için gerekli SpringApplication sınıfını içe aktarır
- **Satır 3:** `import org.springframework.boot.autoconfigure.SpringBootApplication;` - Spring Boot'un otomatik yapılandırma annotation'ını içe aktarır
- **Satır 4:** `import org.springframework.web.bind.annotation.GetMapping;` - HTTP GET metodları için annotation'ı içe aktarır (bu satır kullanılmamış görünüyor)
- **Satır 5:** Boş satır - kod okunabilirliği için
- **Satır 6:** `@SpringBootApplication` - Bu annotation 3 annotation'ı bir araya getirir: @Configuration (bean tanımlamaları), @EnableAutoConfiguration (otomatik yapılandırma), @ComponentScan (component taraması)
- **Satır 7:** `public class UserServiceApplication {` - UserServiceApplication public sınıf tanımı, uygulama başlangıç noktası
- **Satır 8:** `public static void main(String[] args) {` - Java uygulamasının main metodu, JVM tarafından çağrılan ilk metod
- **Satır 9:** `SpringApplication.run(UserServiceApplication.class, args);` - Spring Boot uygulamasını başlatır, Spring context'i oluşturur, embedded Tomcat sunucusunu başlatır ve servisi ayağa kaldırır
- **Satır 10:** `}` - main metodunun kapanış parantezi
- **Satır 11-15:** Boş satırlar - kod okunabilirliği için
- **Satır 16:** `}` - UserServiceApplication sınıfının kapanış parantezi

#### 12.1.2 User.java (Domain Entity)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/domain/User.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.domain;` - Domain katmanı paketi, iş mantığı entity'lerini içerir
- **Satır 2:** Boş satır
- **Satır 3:** `import jakarta.persistence.*;` - JPA (Jakarta Persistence API) annotations'larını içe aktarır, veritabanı entity tanımlamaları için gerekli
- **Satır 4:** `import java.time.LocalDateTime;` - Tarih/saat işlemleri için Java 8+ LocalDateTime sınıfını içe aktarır
- **Satır 5:** `import java.util.UUID;` - Universally Unique Identifier (benzersiz kimlik) sınıfını içe aktarır
- **Satır 6:** Boş satır
- **Satır 7:** `@Entity` - Bu sınıfın bir JPA entity olduğunu belirtir, veritabanında bir tabloya karşılık gelir
- **Satır 8:** `@Table(name = "users")` - Veritabanında "users" isimli tabloya map edilir
- **Satır 9:** `public class User {` - User entity sınıf tanımı
- **Satır 10:** Boş satır
- **Satır 11:** `@Id` - Bu field'ın primary key olduğunu belirtir
- **Satır 12:** `@GeneratedValue(strategy = GenerationType.UUID)` - ID'nin otomatik olarak UUID formatında üretileceğini belirtir
- **Satır 13:** `private UUID id;` - Kullanıcının benzersiz kimliği, UUID tipinde
- **Satır 14:** Boş satır
- **Satır 15:** `@Column(unique = true, nullable = false, length = 64)` - Username sütunu: benzersiz olmalı (unique), null olamaz (nullable = false), maksimum 64 karakter
- **Satır 16:** `private String username;` - Kullanıcı adı field'ı
- **Satır 17:** Boş satır
- **Satır 18:** `@Column(unique = true, nullable = false, length = 255)` - Email sütunu: benzersiz, null olamaz, maksimum 255 karakter
- **Satır 19:** `private String email;` - Email adresi field'ı
- **Satır 20:** Boş satır
- **Satır 21:** `@Column(name = "password_hash", nullable = false, length = 255)` - Veritabanında "password_hash" olarak saklanır, null olamaz, maksimum 255 karakter (BCrypt hash için yeterli)
- **Satır 22:** `private String passwordHash;` - Hashlenmiş şifre field'ı, asla düz metin şifre saklanmaz
- **Satır 23:** Boş satır
- **Satır 24:** `@Column(nullable = false, length = 255)` - Roller sütunu, null olamaz, maksimum 255 karakter
- **Satır 25:** `private String roles = "USER";` - Kullanıcı rolleri, varsayılan değer "USER", virgülle ayrılmış string (örn: "USER,ORGANIZER,ADMIN")
- **Satır 26:** Boş satır
- **Satır 27:** `@Column(name = "created_at", nullable = false)` - Oluşturulma zamanı sütunu, veritabanında "created_at" olarak saklanır
- **Satır 28:** `private LocalDateTime createdAt;` - Kullanıcının kayıt olma zamanı
- **Satır 29:** Boş satır
- **Satır 30:** `// Default constructor for JPA` - JPA için gerekli parametresiz constructor yorumu
- **Satır 31:** `public User() {` - JPA'nın entity'leri oluşturmak için kullandığı parametresiz constructor
- **Satır 32:** `this.createdAt = LocalDateTime.now();` - Oluşturulma zamanını şimdiki zamana ayarla
- **Satır 33:** `this.roles = "USER";` - Varsayılan rol olarak USER ata
- **Satır 34:** `}` - Constructor'ın kapanışı
- **Satır 35:** Boş satır
- **Satır 36:** `// Constructor for registration` - Kayıt işlemi için constructor yorumu
- **Satır 37:** `public User(String username, String email, String passwordHash) {` - 3 parametreli constructor, yeni kullanıcı kaydı için kullanılır
- **Satır 38:** `this.username = username;` - Username parametresini field'a ata
- **Satır 39:** `this.email = email;` - Email parametresini field'a ata
- **Satır 40:** `this.passwordHash = passwordHash;` - Hashlenmiş şifreyi field'a ata
- **Satır 41:** `this.roles = "USER";` - Varsayılan rol ata
- **Satır 42:** `this.createdAt = LocalDateTime.now();` - Oluşturulma zamanını şimdiki zamana ayarla
- **Satır 43:** `}` - Constructor'ın kapanışı
- **Satır 44:** Boş satır
- **Satır 45:** `// Full constructor` - Tüm parametreleri alan constructor yorumu
- **Satır 46:** `public User(String username, String email, String passwordHash, String roles) {` - 4 parametreli constructor, rolleri de parametre olarak alır
- **Satır 47:** `this.username = username;` - Username ata
- **Satır 48:** `this.email = email;` - Email ata
- **Satır 49:** `this.passwordHash = passwordHash;` - Password hash ata
- **Satır 50:** `this.roles = roles != null ? roles : "USER";` - Roller null değilse parametreyi, null ise "USER" ata (ternary operator)
- **Satır 51:** `this.createdAt = LocalDateTime.now();` - Oluşturulma zamanını ayarla
- **Satır 52:** `}` - Constructor'ın kapanışı
- **Satır 53:** Boş satır
- **Satır 54:** `// Getters and Setters` - Getter ve Setter metodları yorumu
- **Satır 55:** `public UUID getId() {` - ID getter metodu
- **Satır 56:** `return id;` - ID değerini döndür
- **Satır 57:** `}` - Metodun kapanışı
- **Satır 58:** Boş satır
- **Satır 59:** `public void setId(UUID id) {` - ID setter metodu
- **Satır 60:** `this.id = id;` - Parametreyi field'a ata
- **Satır 61:** `}` - Metodun kapanışı
- **Satır 62:** Boş satır
- **Satır 63:** `public String getUsername() {` - Username getter metodu
- **Satır 64:** `return username;` - Username değerini döndür
- **Satır 65:** `}` - Metodun kapanışı
- **Satır 66:** Boş satır
- **Satır 67:** `public void setUsername(String username) {` - Username setter metodu
- **Satır 68:** `this.username = username;` - Parametreyi field'a ata
- **Satır 69:** `}` - Metodun kapanışı
- **Satır 70:** Boş satır
- **Satır 71:** `public String getEmail() {` - Email getter metodu
- **Satır 72:** `return email;` - Email değerini döndür
- **Satır 73:** `}` - Metodun kapanışı
- **Satır 74:** Boş satır
- **Satır 75:** `public void setEmail(String email) {` - Email setter metodu
- **Satır 76:** `this.email = email;` - Parametreyi field'a ata
- **Satır 77:** `}` - Metodun kapanışı
- **Satır 78:** Boş satır
- **Satır 79:** `public String getPasswordHash() {` - Password hash getter metodu
- **Satır 80:** `return passwordHash;` - Password hash değerini döndür
- **Satır 81:** `}` - Metodun kapanışı
- **Satır 82:** Boş satır
- **Satır 83:** `public void setPasswordHash(String passwordHash) {` - Password hash setter metodu
- **Satır 84:** `this.passwordHash = passwordHash;` - Parametreyi field'a ata
- **Satır 85:** `}` - Metodun kapanışı
- **Satır 86:** Boş satır
- **Satır 87:** `public String getRoles() {` - Roles getter metodu
- **Satır 88:** `return roles;` - Roles değerini döndür
- **Satır 89:** `}` - Metodun kapanışı
- **Satır 90:** Boş satır
- **Satır 91:** `public void setRoles(String roles) {` - Roles setter metodu
- **Satır 92:** `this.roles = roles;` - Parametreyi field'a ata
- **Satır 93:** `}` - Metodun kapanışı
- **Satır 94:** Boş satır
- **Satır 95:** `public LocalDateTime getCreatedAt() {` - CreatedAt getter metodu
- **Satır 96:** `return createdAt;` - CreatedAt değerini döndür
- **Satır 97:** `}` - Metodun kapanışı
- **Satır 98:** Boş satır
- **Satır 99:** `public void setCreatedAt(LocalDateTime createdAt) {` - CreatedAt setter metodu
- **Satır 100:** `this.createdAt = createdAt;` - Parametreyi field'a ata
- **Satır 101:** `}` - Metodun kapanışı
- **Satır 102:** `}` - User sınıfının kapanışı

#### 12.1.3 RegisterRequest.java (DTO)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/dto/RegisterRequest.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.dto;` - DTO (Data Transfer Object) paketi, servisler arası veri transferi için kullanılan sınıfları içerir
- **Satır 2:** Boş satır
- **Satır 3:** `/**` - JavaDoc yorumu başlangıcı
- **Satır 4:** ` * DTO for user registration request` - Bu DTO'nun kullanıcı kayıt isteği için olduğu açıklaması
- **Satır 5:** ` * POST /users/register` - Hangi endpoint'te kullanıldığı bilgisi
- **Satır 6:** ` */` - JavaDoc yorumu bitişi
- **Satır 7:** `public class RegisterRequest {` - RegisterRequest sınıf tanımı
- **Satır 8:** Boş satır
- **Satır 9:** `private String username;` - Kullanıcı adı field'ı
- **Satır 10:** `private String email;` - Email field'ı
- **Satır 11:** `private String password;` - Şifre field'ı (düz metin, sadece request'te gelir, asla veritabanına bu şekilde kaydedilmez)
- **Satır 12:** Boş satır
- **Satır 13:** `// Default constructor` - Varsayılan constructor yorumu
- **Satır 14:** `public RegisterRequest() {` - Parametresiz constructor, JSON deserializasyon için gerekli
- **Satır 15:** `}` - Constructor kapanışı
- **Satır 16:** Boş satır
- **Satır 17:** `// Full constructor` - Tam constructor yorumu
- **Satır 18:** `public RegisterRequest(String username, String email, String password) {` - 3 parametreli constructor
- **Satır 19:** `this.username = username;` - Username ata
- **Satır 20:** `this.email = email;` - Email ata
- **Satır 21:** `this.password = password;` - Password ata
- **Satır 22:** `}` - Constructor kapanışı
- **Satır 23:** Boş satır
- **Satır 24:** `// Getters and Setters` - Getter/Setter metodları yorumu
- **Satır 25:** `public String getUsername() {` - Username getter
- **Satır 26:** `return username;` - Değeri döndür
- **Satır 27:** `}` - Metod kapanışı
- **Satır 28:** Boş satır
- **Satır 29:** `public void setUsername(String username) {` - Username setter, JSON deserializasyon için gerekli
- **Satır 30:** `this.username = username;` - Değeri ata
- **Satır 31:** `}` - Metod kapanışı
- **Satır 32:** Boş satır
- **Satır 33:** `public String getEmail() {` - Email getter
- **Satır 34:** `return email;` - Değeri döndür
- **Satır 35:** `}` - Metod kapanışı
- **Satır 36:** Boş satır
- **Satır 37:** `public void setEmail(String email) {` - Email setter
- **Satır 38:** `this.email = email;` - Değeri ata
- **Satır 39:** `}` - Metod kapanışı
- **Satır 40:** Boş satır
- **Satır 41:** `public String getPassword() {` - Password getter
- **Satır 42:** `return password;` - Değeri döndür
- **Satır 43:** `}` - Metod kapanışı
- **Satır 44:** Boş satır
- **Satır 45:** `public void setPassword(String password) {` - Password setter
- **Satır 46:** `this.password = password;` - Değeri ata
- **Satır 47:** `}` - Metod kapanışı
- **Satır 48:** `}` - Sınıf kapanışı

#### 12.1.4 LoginRequest.java (DTO)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/dto/LoginRequest.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.dto;` - DTO paketi
- **Satır 2:** Boş satır
- **Satır 3-6:** JavaDoc yorumu - Login isteği DTO'su olduğu ve POST /users/login'de kullanıldığı açıklaması
- **Satır 7:** `public class LoginRequest {` - LoginRequest sınıf tanımı
- **Satır 8:** Boş satır
- **Satır 9:** `private String username;` - Kullanıcı adı field'ı
- **Satır 10:** `private String password;` - Şifre field'ı (düz metin)
- **Satır 11:** Boş satır
- **Satır 12-14:** Parametresiz constructor, JSON deserializasyon için
- **Satır 15:** Boş satır
- **Satır 16-20:** İki parametreli constructor
- **Satır 21:** Boş satır
- **Satır 22-38:** Getter ve Setter metodları (username ve password için)

#### 12.1.5 UserResponse.java (DTO)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/dto/UserResponse.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.dto;` - DTO paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import java.time.LocalDateTime;` - Tarih/saat için
- **Satır 4:** `import java.util.Arrays;` - Array işlemleri için
- **Satır 5:** `import java.util.List;` - List koleksiyonu için
- **Satır 6:** `import java.util.UUID;` - UUID tipi için
- **Satır 7:** Boş satır
- **Satır 8-10:** JavaDoc - Kullanıcı profil verisi response DTO'su açıklaması
- **Satır 11:** `public class UserResponse {` - UserResponse sınıf tanımı
- **Satır 12:** Boş satır
- **Satır 13:** `private UUID id;` - Kullanıcı ID'si
- **Satır 14:** `private String username;` - Kullanıcı adı
- **Satır 15:** `private String email;` - Email adresi
- **Satır 16:** `private List<String> roles;` - Roller listesi (virgülle ayrılmış string'den dönüştürülmüş)
- **Satır 17:** `private LocalDateTime createdAt;` - Oluşturulma zamanı
- **Satır 18:** Boş satır
- **Satır 19-21:** Parametresiz constructor
- **Satır 22:** Boş satır
- **Satır 23-24:** Full constructor yorumu ve başlangıcı, roles String olarak alınır
- **Satır 25:** `this.id = id;` - ID ata
- **Satır 26:** `this.username = username;` - Username ata
- **Satır 27:** `this.email = email;` - Email ata
- **Satır 28:** `this.roles = roles != null ? Arrays.asList(roles.split(",")) : List.of("USER");` - Roles string'ini virgülden bölerek List'e çevir, null ise varsayılan "USER" listesi oluştur
- **Satır 29:** `this.createdAt = createdAt;` - CreatedAt ata
- **Satır 30:** `}` - Constructor kapanışı
- **Satır 31:** Boş satır
- **Satır 32-39:** List<String> roles parametresi alan alternatif constructor
- **Satır 40:** Boş satır
- **Satır 41-81:** Tüm field'lar için getter ve setter metodları

#### 12.1.6 LoginResponse.java (DTO)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/dto/LoginResponse.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.dto;` - DTO paketi
- **Satır 2:** Boş satır
- **Satır 3-6:** JavaDoc - JWT token içeren login response DTO'su açıklaması
- **Satır 7:** `public class LoginResponse {` - LoginResponse sınıf tanımı
- **Satır 8:** Boş satır
- **Satır 9:** `private String token;` - JWT token string'i
- **Satır 10:** `private long expiresIn;` - Token'ın kaç saniye sonra geçersiz olacağı bilgisi
- **Satır 11:** Boş satır
- **Satır 12-14:** Parametresiz constructor
- **Satır 15:** Boş satır
- **Satır 16-20:** İki parametreli constructor (token ve expiresIn)
- **Satır 21:** Boş satır
- **Satır 22-38:** Getter ve Setter metodları

#### 12.1.7 TokenValidationResponse.java (DTO)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/dto/TokenValidationResponse.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.dto;` - DTO paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import java.util.UUID;` - UUID import
- **Satır 4:** Boş satır
- **Satır 5:** `public class TokenValidationResponse {` - Token doğrulama response sınıfı
- **Satır 6:** `private boolean valid;` - Token'ın geçerli olup olmadığı
- **Satır 7:** `private UUID userId;` - Token'dan çıkarılan kullanıcı ID'si
- **Satır 8:** `private String username;` - Token'dan çıkarılan kullanıcı adı
- **Satır 9:** `private String roles;` - Token'dan çıkarılan roller
- **Satır 10:** Boş satır
- **Satır 11:** `public TokenValidationResponse() {}` - Parametresiz constructor (tek satırda)
- **Satır 12:** Boş satır
- **Satır 13-18:** 4 parametreli constructor (valid, userId, username, roles)
- **Satır 19:** Boş satır
- **Satır 20-51:** Tüm field'lar için getter ve setter metodları

#### 12.1.8 UserRepository.java (Repository Interface)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/repository/UserRepository.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.repository;` - Repository paketi, veri erişim katmanı
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.user.domain.User;` - User entity'sini import et
- **Satır 4:** `import org.springframework.data.jpa.repository.JpaRepository;` - Spring Data JPA repository interface'ini import et
- **Satır 5:** `import org.springframework.stereotype.Repository;` - @Repository annotation'ını import et
- **Satır 6:** Boş satır
- **Satır 7:** `import java.util.Optional;` - Optional container sınıfını import et, null safety için
- **Satır 8:** `import java.util.UUID;` - UUID tipini import et
- **Satır 9:** Boş satır
- **Satır 10:** `@Repository` - Bu interface'in bir Spring repository component olduğunu belirtir
- **Satır 11:** `public interface UserRepository extends JpaRepository<User, UUID> {` - JpaRepository'den extends eder, User entity'si ve UUID primary key tipi ile, bu sayede CRUD metodları otomatik gelir
- **Satır 12:** Boş satır
- **Satır 13:** `// Find user by username` - Yorum
- **Satır 14:** `Optional<User> findByUsername(String username);` - Spring Data JPA query method, username'e göre kullanıcı bulur, SQL: SELECT * FROM users WHERE username = ?, Optional döner çünkü bulunamayabilir
- **Satır 15:** Boş satır
- **Satır 16:** `// Find user by email` - Yorum
- **Satır 17:** `Optional<User> findByEmail(String email);` - Email'e göre kullanıcı bulur, SQL: SELECT * FROM users WHERE email = ?
- **Satır 18:** Boş satır
- **Satır 19:** `// Check if username exists` - Yorum
- **Satır 20:** `boolean existsByUsername(String username);` - Username'in var olup olmadığını kontrol eder, SQL: SELECT EXISTS(SELECT 1 FROM users WHERE username = ?), boolean döner
- **Satır 21:** Boş satır
- **Satır 22:** `// Check if email exists` - Yorum
- **Satır 23:** `boolean existsByEmail(String email);` - Email'in var olup olmadığını kontrol eder, SQL: SELECT EXISTS(SELECT 1 FROM users WHERE email = ?)
- **Satır 24:** `}` - Interface kapanışı

#### 12.1.9 JwtUtil.java (Security Utility)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/security/JwtUtil.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.security;` - Security paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import io.jsonwebtoken.Claims;` - JWT claims (payload) sınıfını import et
- **Satır 4:** `import io.jsonwebtoken.JwtException;` - JWT exception'ını import et
- **Satır 5:** `import io.jsonwebtoken.Jwts;` - JWT oluşturma ve parse etme için ana sınıf
- **Satır 6:** `import io.jsonwebtoken.security.Keys;` - Secret key oluşturma için utility sınıfı
- **Satır 7:** `import org.slf4j.Logger;` - Logging için SLF4J Logger interface'i
- **Satır 8:** `import org.slf4j.LoggerFactory;` - Logger instance oluşturmak için factory
- **Satır 9:** `import org.springframework.beans.factory.annotation.Value;` - application.yml'den değer okumak için
- **Satır 10:** `import org.springframework.stereotype.Component;` - Spring component annotation'ı
- **Satır 11:** Boş satır
- **Satır 12:** `import javax.crypto.SecretKey;` - Kriptografik secret key sınıfı
- **Satır 13:** `import java.nio.charset.StandardCharsets;` - UTF-8 encoding için
- **Satır 14:** `import java.util.Date;` - Tarih sınıfı
- **Satır 15:** `import java.util.UUID;` - UUID sınıfı
- **Satır 16:** Boş satır
- **Satır 17:** `@Component` - Spring container'da singleton bean olarak yönetilir
- **Satır 18:** `public class JwtUtil {` - JWT utility sınıfı
- **Satır 19:** Boş satır
- **Satır 20:** `private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);` - Logger instance oluştur, static ve final, log mesajları yazmak için
- **Satır 21:** Boş satır
- **Satır 22:** `private final SecretKey secretKey;` - JWT imzalama için kullanılan secret key, HMAC-SHA algoritması ile
- **Satır 23:** `private final long expirationMs;` - Token geçerlilik süresi milisaniye cinsinden
- **Satır 24:** Boş satır
- **Satır 25:** `public JwtUtil(` - Constructor başlangıcı
- **Satır 26:** `@Value("${jwt.secret:NorthStarsSecretKeyForJwtTokenGeneration2025MustBeLongEnough}") String secret,` - application.yml'den jwt.secret değerini oku, yoksa default değeri kullan (: işareti default ayırıcı)
- **Satır 27:** `@Value("${jwt.expiration-ms:3600000}") long expirationMs) {` - jwt.expiration-ms değerini oku, yoksa 3600000 (1 saat) kullan
- **Satır 28:** `this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));` - Secret string'i UTF-8 byte array'e çevir ve HMAC-SHA key oluştur
- **Satır 29:** `this.expirationMs = expirationMs;` - Expiration süresini field'a ata
- **Satır 30:** `}` - Constructor kapanışı
- **Satır 31:** Boş satır
- **Satır 32:** `public String generateToken(UUID userId, String username, String roles) {` - JWT token üretme metodu
- **Satır 33:** `Date now = new Date();` - Şimdiki zamanı al
- **Satır 34:** `Date expiryDate = new Date(now.getTime() + expirationMs);` - Geçerlilik bitiş zamanını hesapla (şimdi + expiration süresi)
- **Satır 35:** Boş satır
- **Satır 36:** `return Jwts.builder()` - JWT builder başlat, fluent API pattern kullanır
- **Satır 37:** `.subject(userId.toString())` - Subject claim'i ayarla (JWT standardı, genelde user ID konur)
- **Satır 38:** `.claim("username", username)` - Custom claim ekle: username
- **Satır 39:** `.claim("roles", roles)` - Custom claim ekle: roles
- **Satır 40:** `.issuedAt(now)` - Token oluşturulma zamanı (iat claim)
- **Satır 41:** `.expiration(expiryDate)` - Token geçerlilik bitiş zamanı (exp claim)
- **Satır 42:** `.signWith(secretKey)` - Secret key ile imzala (HMAC-SHA256)
- **Satır 43:** `.compact();` - JWT string'ini oluştur ve döndür (Header.Payload.Signature formatında)
- **Satır 44:** `}` - Metod kapanışı
- **Satır 45:** Boş satır
- **Satır 46:** `public boolean validateToken(String token) {` - Token doğrulama metodu
- **Satır 47:** `try {` - Exception handling başlangıcı
- **Satır 48:** `Jwts.parser()` - JWT parser oluştur
- **Satır 49:** `.verifyWith(secretKey)` - İmzayı bu secret key ile doğrula
- **Satır 50:** `.build()` - Parser'ı oluştur
- **Satır 51:** `.parseSignedClaims(token);` - Token'ı parse et ve imzayı doğrula, hata fırlatırsa geçersiz demektir
- **Satır 52:** `return true;` - Parse başarılı ise token geçerli
- **Satır 53:** `} catch (JwtException | IllegalArgumentException e) {` - JWT exception veya illegal argument yakalanırsa
- **Satır 54:** `logger.error("Invalid JWT token: {}", e.getMessage());` - Hata logla
- **Satır 55:** `return false;` - Token geçersiz
- **Satır 56:** `}` - Catch bloğu kapanışı
- **Satır 57:** `}` - Metod kapanışı
- **Satır 58:** Boş satır
- **Satır 59:** `public Claims getClaims(String token) {` - Token'dan claims çıkarma metodu
- **Satır 60:** `return Jwts.parser()` - Parser oluştur
- **Satır 61:** `.verifyWith(secretKey)` - İmza doğrula
- **Satır 62:** `.build()` - Build et
- **Satır 63:** `.parseSignedClaims(token)` - Parse et
- **Satır 64:** `.getPayload();` - Payload kısmını (claims) döndür
- **Satır 65:** `}` - Metod kapanışı
- **Satır 66:** Boş satır
- **Satır 67:** `public UUID getUserIdFromToken(String token) {` - Token'dan user ID çıkarma metodu
- **Satır 68:** `Claims claims = getClaims(token);` - Claims'i al
- **Satır 69:** `return UUID.fromString(claims.getSubject());` - Subject claim'i UUID'ye çevir ve döndür
- **Satır 70:** `}` - Metod kapanışı
- **Satır 71:** Boş satır
- **Satır 72:** `public String getUsernameFromToken(String token) {` - Token'dan username çıkarma metodu
- **Satır 73:** `Claims claims = getClaims(token);` - Claims'i al
- **Satır 74:** `return claims.get("username", String.class);` - "username" claim'ini String olarak döndür
- **Satır 75:** `}` - Metod kapanışı
- **Satır 76:** Boş satır
- **Satır 77:** `public long getExpirationMs() {` - Expiration süresi getter
- **Satır 78:** `return expirationMs;` - Değeri döndür
- **Satır 79:** `}` - Metod kapanışı
- **Satır 80:** `}` - Sınıf kapanışı

#### 12.1.10 SecurityConfig.java (Security Configuration)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/security/SecurityConfig.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.security;` - Security paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import org.springframework.context.annotation.Bean;` - Bean tanımlama annotation'ı
- **Satır 4:** `import org.springframework.context.annotation.Configuration;` - Configuration sınıfı annotation'ı
- **Satır 5:** `import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;` - BCrypt password encoder sınıfı
- **Satır 6:** `import org.springframework.security.crypto.password.PasswordEncoder;` - Password encoder interface'i
- **Satır 7:** Boş satır
- **Satır 8:** `@Configuration` - Bu sınıfın Spring configuration sınıfı olduğunu belirtir, bean tanımlamaları içerir
- **Satır 9:** `public class SecurityConfig {` - Security konfigürasyon sınıfı
- **Satır 10:** Boş satır
- **Satır 11:** `@Bean` - Bu metodun döndürdüğü nesnenin Spring container'da bean olarak yönetileceğini belirtir
- **Satır 12:** `public PasswordEncoder passwordEncoder() {` - PasswordEncoder bean üreten factory metod
- **Satır 13:** `return new BCryptPasswordEncoder();` - BCrypt implementation döndür, şifreleri güvenli şekilde hashlemek için kullanılır, her hash için otomatik salt eklenir
- **Satır 14:** `}` - Metod kapanışı
- **Satır 15:** `}` - Sınıf kapanışı

#### 12.1.11 UserService.java (Business Logic Service)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/service/UserService.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.service;` - Service paketi, iş mantığı katmanı
- **Satır 2:** Boş satır
- **Satır 3-10:** Import statements - Gerekli sınıfları içe aktar
- **Satır 11:** `import com.northstars.user.security.JwtUtil;` - JWT utility sınıfını import et
- **Satır 12:** `import org.slf4j.Logger;` - Logger import
- **Satır 13:** `import org.slf4j.LoggerFactory;` - LoggerFactory import
- **Satır 14:** `import org.springframework.security.crypto.password.PasswordEncoder;` - Password encoder import
- **Satır 15:** `import org.springframework.stereotype.Service;` - @Service annotation import
- **Satır 16:** `import org.springframework.transaction.annotation.Transactional;` - @Transactional annotation import, database transaction yönetimi için
- **Satır 17:** Boş satır
- **Satır 18:** `import java.util.Optional;` - Optional import
- **Satır 19:** `import java.util.UUID;` - UUID import
- **Satır 20:** Boş satır
- **Satır 21:** `@Service` - Bu sınıfın bir service component olduğunu belirtir, Spring container tarafından yönetilir
- **Satır 22:** `public class UserService {` - User service sınıfı, iş mantığını içerir
- **Satır 23:** Boş satır
- **Satır 24:** `private static final Logger logger = LoggerFactory.getLogger(UserService.class);` - Logger instance
- **Satır 25:** Boş satır
- **Satır 26:** `private final UserRepository userRepository;` - UserRepository dependency, final olduğu için constructor injection zorunlu
- **Satır 27:** `private final PasswordEncoder passwordEncoder;` - PasswordEncoder dependency
- **Satır 28:** `private final JwtUtil jwtUtil;` - JwtUtil dependency
- **Satır 29:** Boş satır
- **Satır 30:** `public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {` - Constructor injection, Spring otomatik olarak dependency'leri enjekte eder, @Autowired gerekmez
- **Satır 31:** `this.userRepository = userRepository;` - Repository'yi field'a ata
- **Satır 32:** `this.passwordEncoder = passwordEncoder;` - Password encoder'ı field'a ata
- **Satır 33:** `this.jwtUtil = jwtUtil;` - JWT util'i field'a ata
- **Satır 34:** `}` - Constructor kapanışı
- **Satır 35:** Boş satır
- **Satır 36-38:** JavaDoc yorumu - Register metodu açıklaması
- **Satır 39:** `@Transactional` - Bu metodun bir database transaction içinde çalışacağını belirtir, hata olursa rollback yapılır
- **Satır 40:** `public UserResponse register(RegisterRequest request) {` - Kullanıcı kayıt metodu
- **Satır 41:** `logger.info("Registering user: {}", request.getUsername());` - Info log, {} placeholder'a username yerleştirilir
- **Satır 42:** Boş satır
- **Satır 43:** `// Check if username already exists` - Yorum
- **Satır 44:** `if (userRepository.existsByUsername(request.getUsername())) {` - Username zaten varsa
- **Satır 45:** `throw new IllegalArgumentException("Username already exists");` - Exception fırlat
- **Satır 46:** `}` - If kapanışı
- **Satır 47:** Boş satır
- **Satır 48:** `// Check if email already exists` - Yorum
- **Satır 49:** `if (userRepository.existsByEmail(request.getEmail())) {` - Email zaten varsa
- **Satır 50:** `throw new IllegalArgumentException("Email already exists");` - Exception fırlat
- **Satır 51:** `}` - If kapanışı
- **Satır 52:** Boş satır
- **Satır 53:** `// Create user with hashed password` - Yorum
- **Satır 54:** `String hashedPassword = passwordEncoder.encode(request.getPassword());` - Şifreyi BCrypt ile hashle, salt otomatik eklenir
- **Satır 55:** `User user = new User(request.getUsername(), request.getEmail(), hashedPassword);` - User entity oluştur
- **Satır 56:** `User savedUser = userRepository.save(user);` - Database'e kaydet, save metodu kaydedilen entity'yi döndürür (ID atanmış haliyle)
- **Satır 57:** Boş satır
- **Satır 58:** `logger.info("User registered successfully: {}", savedUser.getId());` - Başarı log
- **Satır 59:** `return toResponse(savedUser);` - Entity'yi DTO'ya çevir ve döndür
- **Satır 60:** `}` - Metod kapanışı
- **Satır 61:** Boş satır
- **Satır 62-64:** JavaDoc - Login metodu açıklaması
- **Satır 65:** `public LoginResponse login(LoginRequest request) {` - Login metodu
- **Satır 66:** `logger.info("Login attempt for user: {}", request.getUsername());` - Login denemesi log
- **Satır 67:** Boş satır
- **Satır 68:** `// Find user by username` - Yorum
- **Satır 69:** `User user = userRepository.findByUsername(request.getUsername())` - Username ile kullanıcı bul
- **Satır 70:** `.orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));` - Bulunamazsa exception fırlat (güvenlik için genel mesaj)
- **Satır 71:** Boş satır
- **Satır 72:** `// Verify password using BCrypt` - Yorum
- **Satır 73:** `if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {` - Girilen şifre ile hash'i karşılaştır
- **Satır 74:** `throw new IllegalArgumentException("Invalid username or password");` - Eşleşmezse exception
- **Satır 75:** `}` - If kapanışı
- **Satır 76:** Boş satır
- **Satır 77:** `// Generate JWT token` - Yorum
- **Satır 78:** `String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoles());` - JWT token üret
- **Satır 79:** Boş satır
- **Satır 80:** `logger.info("User logged in successfully: {}", user.getId());` - Başarı log
- **Satır 81:** `return new LoginResponse(token, jwtUtil.getExpirationMs() / 1000);` - Token ve expiration süresini saniyeye çevirerek döndür
- **Satır 82:** `}` - Metod kapanışı
- **Satır 83:** Boş satır
- **Satır 84-86:** JavaDoc - getUserById açıklaması
- **Satır 87:** `public Optional<UserResponse> getUserById(UUID userId) {` - ID ile kullanıcı getir, Optional döner çünkü bulunamayabilir
- **Satır 88:** `return userRepository.findById(userId)` - Repository'den bul
- **Satır 89:** `.map(this::toResponse);` - Bulunursa DTO'ya çevir (method reference kullanımı)
- **Satır 90:** `}` - Metod kapanışı
- **Satır 91:** Boş satır
- **Satır 92-94:** JavaDoc - getUserByUsername açıklaması
- **Satır 95:** `public Optional<UserResponse> getUserByUsername(String username) {` - Username ile kullanıcı getir
- **Satır 96:** `return userRepository.findByUsername(username)` - Repository'den bul
- **Satır 97:** `.map(this::toResponse);` - DTO'ya çevir
- **Satır 98:** `}` - Metod kapanışı
- **Satır 99:** Boş satır
- **Satır 100-102:** JavaDoc - validateToken açıklaması
- **Satır 103:** `public TokenValidationResponse validateToken(String token) {` - Token doğrulama metodu
- **Satır 104:** `try {` - Exception handling
- **Satır 105:** `if (!jwtUtil.validateToken(token)) {` - Token geçersizse
- **Satır 106:** `return new TokenValidationResponse(false, null, null, null);` - Geçersiz response döndür
- **Satır 107:** `}` - If kapanışı
- **Satır 108:** `Claims claims = jwtUtil.getClaims(token);` - Claims'i çıkar
- **Satır 109:** `UUID userId = UUID.fromString(claims.getSubject());` - Subject'ten user ID al
- **Satır 110:** `String username = claims.get("username", String.class);` - Username claim al
- **Satır 111:** `String roles = claims.get("roles", String.class);` - Roles claim al
- **Satır 112:** `return new TokenValidationResponse(true, userId, username, roles);` - Geçerli response döndür
- **Satır 113:** `} catch (Exception e) {` - Herhangi bir hata olursa
- **Satır 114:** `logger.error("Token validation failed: {}", e.getMessage());` - Hata logla
- **Satır 115:** `return new TokenValidationResponse(false, null, null, null);` - Geçersiz response döndür
- **Satır 116:** `}` - Catch kapanışı
- **Satır 117:** `}` - Metod kapanışı
- **Satır 118:** Boş satır
- **Satır 119-121:** JavaDoc - toResponse açıklaması
- **Satır 122:** `private UserResponse toResponse(User user) {` - Entity'den DTO'ya dönüştürme helper metodu, private çünkü sadece bu sınıf içinde kullanılır
- **Satır 123:** `return new UserResponse(` - Yeni UserResponse oluştur
- **Satır 124:** `user.getId(),` - ID'yi aktar
- **Satır 125:** `user.getUsername(),` - Username'i aktar
- **Satır 126:** `user.getEmail(),` - Email'i aktar
- **Satır 127:** `user.getRoles(),` - Rolleri aktar
- **Satır 128:** `user.getCreatedAt()` - CreatedAt'i aktar
- **Satır 129:** `);` - Constructor çağrısı kapanışı
- **Satır 130:** `}` - Metod kapanışı
- **Satır 131:** `}` - Sınıf kapanışı

#### 12.1.12 UserController.java (REST Controller)

**Dosya Yolu:** `services/user-service/src/main/java/com/northstars/user/web/UserController.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.user.web;` - Web paketi, REST controller'ları içerir
- **Satır 2:** Boş satır
- **Satır 3-7:** Import statements - DTO sınıfları
- **Satır 8:** `import com.northstars.user.service.UserService;` - UserService import
- **Satır 9:** `import org.springframework.http.ResponseEntity;` - ResponseEntity HTTP response wrapper sınıfı
- **Satır 10:** `import org.springframework.web.bind.annotation.*;` - REST annotations (wildcard import)
- **Satır 11:** Boş satır
- **Satır 12:** `import java.util.UUID;` - UUID import
- **Satır 13:** Boş satır
- **Satır 14:** `@RestController` - Bu sınıfın RESTful web service controller'ı olduğunu belirtir, @Controller + @ResponseBody kombinasyonu
- **Satır 15:** `@RequestMapping("/users")` - Tüm endpoint'ler /users ile başlar (base path)
- **Satır 16:** `public class UserController {` - UserController sınıfı
- **Satır 17:** Boş satır
- **Satır 18:** `private final UserService userService;` - UserService dependency
- **Satır 19:** Boş satır
- **Satır 20:** `public UserController(UserService userService) {` - Constructor injection
- **Satır 21:** `this.userService = userService;` - Dependency ata
- **Satır 22:** `}` - Constructor kapanışı
- **Satır 23:** Boş satır
- **Satır 24-26:** Yorum - Health check endpoint bölümü
- **Satır 27:** `@GetMapping("/ping")` - GET /users/ping endpoint'i
- **Satır 28:** `public ResponseEntity<String> ping() {` - Ping metodu, ResponseEntity HTTP status code ve body içerir
- **Satır 29:** `return ResponseEntity.ok("user-ok");` - 200 OK status ile "user-ok" string'i döndür
- **Satır 30:** `}` - Metod kapanışı
- **Satır 31:** Boş satır
- **Satır 32-34:** Yorum - User endpoints bölümü
- **Satır 35:** Boş satır
- **Satır 36-41:** JavaDoc - Register endpoint açıklaması, örnek request ve response
- **Satır 42:** `@PostMapping("/register")` - POST /users/register endpoint'i
- **Satır 43:** `public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {` - @RequestBody JSON'u RegisterRequest'e deserialize eder
- **Satır 44:** `try {` - Exception handling
- **Satır 45:** `UserResponse response = userService.register(request);` - Service'i çağır
- **Satır 46:** `return ResponseEntity.status(201).body(response);` - 201 Created status ile response döndür
- **Satır 47:** `} catch (IllegalArgumentException e) {` - Validation hatası yakalanırsa
- **Satır 48:** `return ResponseEntity.badRequest().build();` - 400 Bad Request döndür
- **Satır 49:** `}` - Catch kapanışı
- **Satır 50:** `}` - Metod kapanışı
- **Satır 51:** Boş satır
- **Satır 52-57:** JavaDoc - Login endpoint açıklaması
- **Satır 58:** `@PostMapping("/login")` - POST /users/login endpoint'i
- **Satır 59:** `public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {` - Login metodu
- **Satır 60:** `try {` - Exception handling
- **Satır 61:** `LoginResponse response = userService.login(request);` - Service'i çağır
- **Satır 62:** `return ResponseEntity.ok(response);` - 200 OK ile response döndür
- **Satır 63:** `} catch (IllegalArgumentException e) {` - Login hatası yakalanırsa
- **Satır 64:** `return ResponseEntity.status(401).build();` - 401 Unauthorized döndür
- **Satır 65:** `}` - Catch kapanışı
- **Satır 66:** `}` - Metod kapanışı
- **Satır 67:** Boş satır
- **Satır 68-72:** JavaDoc - getCurrentUser açıklaması
- **Satır 73:** `@GetMapping("/me")` - GET /users/me endpoint'i
- **Satır 74:** `public ResponseEntity<UserResponse> getCurrentUser(@RequestParam(required = false) UUID userId) {` - @RequestParam query parameter'dan userId alır (örn: /users/me?userId=xxx)
- **Satır 75:** `if (userId == null) {` - userId gönderilmemişse
- **Satır 76:** `return ResponseEntity.badRequest().build();` - 400 Bad Request
- **Satır 77:** `}` - If kapanışı
- **Satır 78:** `return userService.getUserById(userId)` - Service'den kullanıcı al (Optional döner)
- **Satır 79:** `.map(ResponseEntity::ok)` - Varsa 200 OK ile döndür (method reference)
- **Satır 80:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Yoksa 404 Not Found (lambda expression)
- **Satır 81:** `}` - Metod kapanışı
- **Satır 82:** Boş satır
- **Satır 83-86:** JavaDoc - getUserById açıklaması
- **Satır 87:** `@GetMapping("/{id}")` - GET /users/{id} endpoint'i, {id} path variable
- **Satır 88:** `public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {` - @PathVariable path'ten id parametresini alır
- **Satır 89:** `return userService.getUserById(id)` - Service çağır
- **Satır 90:** `.map(ResponseEntity::ok)` - 200 OK
- **Satır 91:** `.orElseGet(() -> ResponseEntity.notFound().build());` - 404 Not Found
- **Satır 92:** `}` - Metod kapanışı
- **Satır 93:** Boş satır
- **Satır 94-97:** JavaDoc - validateToken açıklaması, Gateway tarafından kullanılır
- **Satır 98:** `@PostMapping("/validate-token")` - POST /users/validate-token endpoint'i
- **Satır 99:** `public ResponseEntity<TokenValidationResponse> validateToken(@RequestHeader("Authorization") String authHeader) {` - @RequestHeader HTTP header'dan Authorization değerini alır
- **Satır 100:** `if (authHeader == null || !authHeader.startsWith("Bearer ")) {` - Header yoksa veya Bearer ile başlamıyorsa
- **Satır 101:** `return ResponseEntity.ok(new TokenValidationResponse(false, null, null, null));` - Geçersiz response (200 OK ama valid = false)
- **Satır 102:** `}` - If kapanışı
- **Satır 103:** `String token = authHeader.substring(7);` - "Bearer " (7 karakter) kısmını çıkar, sadece token'ı al
- **Satır 104:** `TokenValidationResponse response = userService.validateToken(token);` - Service'i çağır
- **Satır 105:** `return ResponseEntity.ok(response);` - Response döndür
- **Satır 106:** `}` - Metod kapanışı
- **Satır 107:** `}` - Sınıf kapanışı

### 12.2 Event Catalog Service - Detaylı Kod Açıklaması

Event Catalog Service, MongoDB kullanarak etkinlikleri yöneten servistir. MongoDB'nin esnek şeması sayesinde etkinlik verilerini dinamik olarak saklar, kategori ve lokasyon bazlı filtreleme yapar, kapasite yönetimi sağlar ve etkinlik durumlarını (DRAFT, PUBLISHED, CANCELED) kontrol eder.

#### 12.2.1 EventCatalogServiceApplication.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/EventCatalogServiceApplication.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog;` - Bu dosyanın com.northstars.eventcatalog paketine ait olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import org.springframework.boot.SpringApplication;` - Spring Boot uygulamasını başlatmak için gerekli SpringApplication sınıfını içe aktarır
- **Satır 4:** `import org.springframework.boot.autoconfigure.SpringBootApplication;` - @SpringBootApplication anotasyonunu kullanabilmek için gerekli import
- **Satır 5:** `import org.springframework.cloud.client.discovery.EnableDiscoveryClient;` - Eureka servis keşfi için @EnableDiscoveryClient anotasyonunu içe aktarır
- **Satır 6:** Boş satır
- **Satır 7:** `@SpringBootApplication` - Bu sınıfın Spring Boot uygulamasının başlangıç noktası olduğunu belirtir. @Configuration, @EnableAutoConfiguration ve @ComponentScan anotasyonlarını içerir
- **Satır 8:** `@EnableDiscoveryClient` - Bu servisi Eureka discovery server'a kaydeder ve diğer servislerin bu servisi bulmasını sağlar
- **Satır 9:** `public class EventCatalogServiceApplication {` - EventCatalogServiceApplication sınıfının başlangıcı
- **Satır 10:** `public static void main(String[] args) {` - Java uygulamasının giriş noktası olan main metodu
- **Satır 11:** `SpringApplication.run(EventCatalogServiceApplication.class, args);` - Spring Boot uygulamasını başlatır, tüm bean'leri oluşturur ve servisi ayağa kaldırır
- **Satır 12:** `}` - main metodunun kapanışı
- **Satır 13:** `}` - EventCatalogServiceApplication sınıfının kapanışı

#### 12.2.2 Event.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/domain/Event.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.domain;` - Bu domain entity'sinin domain paketi içinde olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import org.springframework.data.annotation.Id;` - MongoDB'de primary key alanı olarak kullanılacak @Id anotasyonunu içe aktarır
- **Satır 4:** `import org.springframework.data.mongodb.core.mapping.Document;` - Bu sınıfın MongoDB collection'ına map edileceğini belirten @Document anotasyonunu içe aktarır
- **Satır 5:** Boş satır
- **Satır 6:** `import java.time.LocalDateTime;` - Tarih ve saat bilgisini tutmak için LocalDateTime sınıfını içe aktarır
- **Satır 7:** Boş satır
- **Satır 8:** `@Document(collection = "events")` - Bu sınıfın MongoDB'deki "events" collection'ına karşılık geldiğini belirtir
- **Satır 9:** `public class Event {` - Event entity sınıfının başlangıcı
- **Satır 10:** Boş satır
- **Satır 11:** `@Id` - Bu alanın MongoDB'deki _id alanı olduğunu ve primary key olarak kullanılacağını belirtir
- **Satır 12:** `private String id;` - Etkinliğin benzersiz MongoDB ID'si (String tipinde çünkü MongoDB ObjectId kullanır)
- **Satır 13:** Boş satır
- **Satır 14:** `private String title;` - Etkinliğin başlığı
- **Satır 15:** `private String description;` - Etkinliğin detaylı açıklaması
- **Satır 16:** `private String category;` - Etkinlik kategorisi (örn: Müzik, Tiyatro, Teknoloji, Spor, Sanat)
- **Satır 17:** `private String location;` - Etkinliğin yapılacağı şehir veya lokasyon bilgisi
- **Satır 18:** `private LocalDateTime date;` - Etkinliğin tarih ve saat bilgisi, LocalDateTime kullanılarak hem tarih hem saat saklanır
- **Satır 19:** `private int capacity;` - Etkinliğin maksimum katılımcı kapasitesi
- **Satır 20:** `private double price;` - Etkinlik bilet fiyatı (TRY cinsinden)
- **Satır 21:** `private String organizerId;` - Etkinliği düzenleyen organizatörün user ID'si
- **Satır 22:** `private String status;` - Etkinlik durumu: "DRAFT" (taslak), "PUBLISHED" (yayında), "CANCELED" (iptal edilmiş)
- **Satır 23:** Boş satır
- **Satır 24:** `// 1. Boş Constructor (Spring Data MongoDB'nin veriyi okuyabilmesi için zorunludur)` - JPA/MongoDB için gerekli boş constructor açıklaması
- **Satır 25:** `public Event() {` - Parametresiz (default) constructor başlangıcı
- **Satır 26:** `this.status = "DRAFT";` - Yeni oluşturulan etkinliklerin varsayılan durumunu "DRAFT" olarak ayarlar
- **Satır 27:** `}` - Boş constructor kapanışı
- **Satır 28:** Boş satır
- **Satır 29:** `// 2. Dolu Constructor (Yeni kayıt oluştururken işimizi kolaylaştırır)` - Temel alanlarla etkinlik oluşturmak için constructor açıklaması
- **Satır 30:** `public Event(String title, String description, String category, String location, LocalDateTime date, int capacity, double price) {` - 7 parametreli constructor başlangıcı
- **Satır 31:** `this.title = title;` - title parametresini sınıf değişkenine atar
- **Satır 32:** `this.description = description;` - description parametresini sınıf değişkenine atar
- **Satır 33:** `this.category = category;` - category parametresini sınıf değişkenine atar
- **Satır 34:** `this.location = location;` - location parametresini sınıf değişkenine atar
- **Satır 35:** `this.date = date;` - date parametresini sınıf değişkenine atar
- **Satır 36:** `this.capacity = capacity;` - capacity parametresini sınıf değişkenine atar
- **Satır 37:** `this.price = price;` - price parametresini sınıf değişkenine atar
- **Satır 38:** `this.status = "DRAFT";` - Varsayılan durumu "DRAFT" olarak ayarlar
- **Satır 39:** `}` - Constructor kapanışı
- **Satır 40:** Boş satır
- **Satır 41:** `// 3. Tam Constructor (organizerId ve status dahil)` - Tüm alanları içeren constructor açıklaması
- **Satır 42:** `public Event(String title, String description, String category, String location, LocalDateTime date, int capacity, double price, String organizerId, String status) {` - 9 parametreli tam constructor başlangıcı
- **Satır 43:** `this.title = title;` - title parametresini atar
- **Satır 44:** `this.description = description;` - description parametresini atar
- **Satır 45:** `this.category = category;` - category parametresini atar
- **Satır 46:** `this.location = location;` - location parametresini atar
- **Satır 47:** `this.date = date;` - date parametresini atar
- **Satır 48:** `this.capacity = capacity;` - capacity parametresini atar
- **Satır 49:** `this.price = price;` - price parametresini atar
- **Satır 50:** `this.organizerId = organizerId;` - organizerId parametresini atar
- **Satır 51:** `this.status = status != null ? status : "DRAFT";` - status parametresi null değilse kullan, null ise "DRAFT" ata (ternary operator kullanımı)
- **Satır 52:** `}` - Tam constructor kapanışı
- **Satır 53:** Boş satır
- **Satır 54:** `// --- GETTER METOTLARI (Veriyi okumak için) ---` - Getter metodları bölümü başlığı
- **Satır 55:** Boş satır
- **Satır 56:** `public String getId() {` - id değerini döndüren getter metodu
- **Satır 57:** `return id;` - id değişkenini döndürür
- **Satır 58:** `}` - getId metodunun kapanışı
- **Satır 59:** Boş satır
- **Satır 60:** `public String getTitle() {` - title değerini döndüren getter metodu
- **Satır 61:** `return title;` - title değişkenini döndürür
- **Satır 62:** `}` - getTitle metodunun kapanışı
- **Satır 63:** Boş satır
- **Satır 64:** `public String getDescription() {` - description değerini döndüren getter metodu
- **Satır 65:** `return description;` - description değişkenini döndürür
- **Satır 66:** `}` - getDescription metodunun kapanışı
- **Satır 67:** Boş satır
- **Satır 68:** `public String getCategory() {` - category değerini döndüren getter metodu
- **Satır 69:** `return category;` - category değişkenini döndürür
- **Satır 70:** `}` - getCategory metodunun kapanışı
- **Satır 71:** Boş satır
- **Satır 72:** `public String getLocation() {` - location değerini döndüren getter metodu
- **Satır 73:** `return location;` - location değişkenini döndürür
- **Satır 74:** `}` - getLocation metodunun kapanışı
- **Satır 75:** Boş satır
- **Satır 76:** `public LocalDateTime getDate() {` - date değerini döndüren getter metodu
- **Satır 77:** `return date;` - date değişkenini döndürür
- **Satır 78:** `}` - getDate metodunun kapanışı
- **Satır 79:** Boş satır
- **Satır 80:** `public int getCapacity() {` - capacity değerini döndüren getter metodu
- **Satır 81:** `return capacity;` - capacity değişkenini döndürür
- **Satır 82:** `}` - getCapacity metodunun kapanışı
- **Satır 83:** Boş satır
- **Satır 84:** `public double getPrice() {` - price değerini döndüren getter metodu
- **Satır 85:** `return price;` - price değişkenini döndürür
- **Satır 86:** `}` - getPrice metodunun kapanışı
- **Satır 87:** Boş satır
- **Satır 88:** `// --- SETTER METOTLARI (Veriyi değiştirmek için) ---` - Setter metodları bölümü başlığı
- **Satır 89:** Boş satır
- **Satır 90:** `public void setId(String id) {` - id değerini güncelleyen setter metodu
- **Satır 91:** `this.id = id;` - Parametre olarak gelen id değerini sınıf değişkenine atar
- **Satır 92:** `}` - setId metodunun kapanışı
- **Satır 93:** Boş satır
- **Satır 94:** `public void setTitle(String title) {` - title değerini güncelleyen setter metodu
- **Satır 95:** `this.title = title;` - Parametre olarak gelen title değerini sınıf değişkenine atar
- **Satır 96:** `}` - setTitle metodunun kapanışı
- **Satır 97:** Boş satır
- **Satır 98:** `public void setDescription(String description) {` - description değerini güncelleyen setter metodu
- **Satır 99:** `this.description = description;` - Parametre olarak gelen description değerini sınıf değişkenine atar
- **Satır 100:** `}` - setDescription metodunun kapanışı
- **Satır 101:** Boş satır
- **Satır 102:** `public void setCategory(String category) {` - category değerini güncelleyen setter metodu
- **Satır 103:** `this.category = category;` - Parametre olarak gelen category değerini sınıf değişkenine atar
- **Satır 104:** `}` - setCategory metodunun kapanışı
- **Satır 105:** Boş satır
- **Satır 106:** `public void setLocation(String location) {` - location değerini güncelleyen setter metodu
- **Satır 107:** `this.location = location;` - Parametre olarak gelen location değerini sınıf değişkenine atar
- **Satır 108:** `}` - setLocation metodunun kapanışı
- **Satır 109:** Boş satır
- **Satır 110:** `public void setDate(LocalDateTime date) {` - date değerini güncelleyen setter metodu
- **Satır 111:** `this.date = date;` - Parametre olarak gelen date değerini sınıf değişkenine atar
- **Satır 112:** `}` - setDate metodunun kapanışı
- **Satır 113:** Boş satır
- **Satır 114:** `public void setCapacity(int capacity) {` - capacity değerini güncelleyen setter metodu
- **Satır 115:** `this.capacity = capacity;` - Parametre olarak gelen capacity değerini sınıf değişkenine atar
- **Satır 116:** `}` - setCapacity metodunun kapanışı
- **Satır 117:** Boş satır
- **Satır 118:** `public void setPrice(double price) {` - price değerini güncelleyen setter metodu
- **Satır 119:** `this.price = price;` - Parametre olarak gelen price değerini sınıf değişkenine atar
- **Satır 120:** `}` - setPrice metodunun kapanışı
- **Satır 121:** Boş satır
- **Satır 122:** `public String getOrganizerId() {` - organizerId değerini döndüren getter metodu
- **Satır 123:** `return organizerId;` - organizerId değişkenini döndürür
- **Satır 124:** `}` - getOrganizerId metodunun kapanışı
- **Satır 125:** Boş satır
- **Satır 126:** `public void setOrganizerId(String organizerId) {` - organizerId değerini güncelleyen setter metodu
- **Satır 127:** `this.organizerId = organizerId;` - Parametre olarak gelen organizerId değerini sınıf değişkenine atar
- **Satır 128:** `}` - setOrganizerId metodunun kapanışı
- **Satır 129:** Boş satır
- **Satır 130:** `public String getStatus() {` - status değerini döndüren getter metodu
- **Satır 131:** `return status;` - status değişkenini döndürür
- **Satır 132:** `}` - getStatus metodunun kapanışı
- **Satır 133:** Boş satır
- **Satır 134:** `public void setStatus(String status) {` - status değerini güncelleyen setter metodu
- **Satır 135:** `this.status = status;` - Parametre olarak gelen status değerini sınıf değişkenine atar
- **Satır 136:** `}` - setStatus metodunun kapanışı
- **Satır 137:** `}` - Event sınıfının kapanışı

#### 12.2.3 EventRepository.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/repository/EventRepository.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.repository;` - Bu repository sınıfının repository paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.eventcatalog.domain.Event;` - Event domain entity'sini import eder
- **Satır 4:** `import org.springframework.data.mongodb.repository.MongoRepository;` - Spring Data MongoDB'nin MongoRepository interface'ini import eder, bu temel CRUD operasyonlarını sağlar
- **Satır 5:** `import org.springframework.stereotype.Repository;` - @Repository anotasyonunu kullanabilmek için gerekli import
- **Satır 6:** Boş satır
- **Satır 7:** `import java.util.List;` - Liste döndüren metodlar için List sınıfını import eder
- **Satır 8:** Boş satır
- **Satır 9:** `@Repository` - Bu interface'in Spring tarafından yönetilen bir repository bean'i olduğunu belirtir
- **Satır 10:** `public interface EventRepository extends MongoRepository<Event, String> {` - MongoRepository'yi extend eden repository interface tanımı. Event entity'si ile çalışır ve String tipinde ID kullanır
- **Satır 11:** Boş satır
- **Satır 12:** `// 1. Sadece Kategoriye göre arama yapan sihirli metot` - Spring Data'nın query derivation özelliğini açıklayan yorum
- **Satır 13:** `List<Event> findByCategory(String category);` - "category" alanına göre Event listesi döndüren metod. Spring Data MongoDB otomatik olarak bu metod için sorgu oluşturur
- **Satır 14:** Boş satır
- **Satır 15:** `// 2. Sadece Lokasyona göre arama yapan sihirli metot` - Lokasyon bazlı arama açıklaması
- **Satır 16:** `List<Event> findByLocation(String location);` - "location" alanına göre Event listesi döndüren metod
- **Satır 17:** Boş satır
- **Satır 18:** `// 3. Hem Kategori hem de Lokasyona göre (VE bağlacı ile) arama yapan metot` - İki kriter kombinasyonuyla arama açıklaması
- **Satır 19:** `List<Event> findByCategoryAndLocation(String category, String location);` - Hem kategori hem lokasyon kriterlerini birlikte kullanarak arama yapan metod
- **Satır 20:** `}` - EventRepository interface'inin kapanışı

#### 12.2.4 EventService.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/service/EventService.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.service;` - Bu service sınıfının service paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.eventcatalog.domain.Event;` - Event entity'sini import eder
- **Satır 4:** `import com.northstars.eventcatalog.repository.EventRepository;` - EventRepository'yi import eder
- **Satır 5:** `import org.springframework.stereotype.Service;` - @Service anotasyonunu kullanabilmek için gerekli import
- **Satır 6:** Boş satır
- **Satır 7:** `import java.util.List;` - Liste döndüren metodlar için List'i import eder
- **Satır 8:** `import java.util.Optional;` - Null-safety için Optional wrapper sınıfını import eder
- **Satır 9:** Boş satır
- **Satır 10:** `@Service` - Bu sınıfın Spring tarafından yönetilen bir service bean'i olduğunu belirtir
- **Satır 11:** `public class EventService {` - EventService sınıfının başlangıcı
- **Satır 12:** Boş satır
- **Satır 13:** `private final EventRepository eventRepository;` - EventRepository dependency'sini final olarak tanımlar (immutable)
- **Satır 14:** Boş satır
- **Satır 15:** `public EventService(EventRepository eventRepository) {` - Constructor injection ile EventRepository'yi enjekte eder
- **Satır 16:** `this.eventRepository = eventRepository;` - Enjekte edilen repository'yi sınıf değişkenine atar
- **Satır 17:** `}` - Constructor kapanışı
- **Satır 18:** Boş satır
- **Satır 19:** `// --- TEMEL CRUD İŞLEMLERİ ---` - CRUD operasyonları bölüm başlığı
- **Satır 20:** Boş satır
- **Satır 21:** `public List<Event> getAllEvents() {` - Tüm etkinlikleri getiren metod
- **Satır 22:** `return eventRepository.findAll();` - Repository'nin findAll metodunu çağırarak tüm Event kayıtlarını döndürür
- **Satır 23:** `}` - getAllEvents metodunun kapanışı
- **Satır 24:** Boş satır
- **Satır 25:** `public Optional<Event> getEventById(String id) {` - ID'ye göre tek bir etkinlik getiren metod, Optional ile sarılı
- **Satır 26:** `return eventRepository.findById(id);` - Repository'nin findById metoduyla etkinliği arar ve Optional olarak döndürür
- **Satır 27:** `}` - getEventById metodunun kapanışı
- **Satır 28:** Boş satır
- **Satır 29:** `public Event createEvent(Event event) {` - Yeni etkinlik oluşturan metod
- **Satır 30:** `// Varsayılan olarak etkinlik durumu belirtilmemişse eklenebilir` - Varsayılan durum ayarlama için yorum
- **Satır 31:** `// event.setStatus("DRAFT"); gibi (Opsiyonel)` - Örnek kod yorumu
- **Satır 32:** `return eventRepository.save(event);` - Event nesnesini MongoDB'ye kaydeder ve kaydedilen nesneyi döndürür
- **Satır 33:** `}` - createEvent metodunun kapanışı
- **Satır 34:** Boş satır
- **Satır 35:** `public Optional<Event> updateEvent(String id, Event updatedEvent) {` - Mevcut etkinliği güncelleyen metod
- **Satır 36:** `return eventRepository.findById(id)` - Önce etkinliği ID ile bulur
- **Satır 37:** `.map(existing -> {` - Eğer bulunursa map operasyonu ile güncelleme yapar
- **Satır 38:** `// Temel alanları güncelle` - Güncelleme işlemi açıklaması
- **Satır 39:** `existing.setTitle(updatedEvent.getTitle());` - Başlığı günceller
- **Satır 40:** `existing.setDescription(updatedEvent.getDescription());` - Açıklamayı günceller
- **Satır 41:** `existing.setLocation(updatedEvent.getLocation());` - Lokasyonu günceller
- **Satır 42:** `existing.setDate(updatedEvent.getDate());` - Tarihi günceller
- **Satır 43:** Boş satır
- **Satır 44:** `// Yeni alanları güncelle` - Ek alanlar güncellemesi açıklaması
- **Satır 45:** `existing.setCategory(updatedEvent.getCategory());` - Kategoriyi günceller
- **Satır 46:** `existing.setCapacity(updatedEvent.getCapacity());` - Kapasiteyi günceller
- **Satır 47:** `existing.setPrice(updatedEvent.getPrice());` - Fiyatı günceller
- **Satır 48:** Boş satır
- **Satır 49:** `// Status güncellemesi (Eğer request'te gelmişse)` - Status güncellemesi açıklaması
- **Satır 50:** `if (updatedEvent.getStatus() != null) {` - Status null değilse kontrol eder
- **Satır 51:** `existing.setStatus(updatedEvent.getStatus());` - Status'u günceller
- **Satır 52:** `}` - If bloğu kapanışı
- **Satır 53:** Boş satır
- **Satır 54:** `// NOT: organizerId SİLİNDİ.` - organizerId alanının kaldırıldığına dair not
- **Satır 55:** Boş satır
- **Satır 56:** `return eventRepository.save(existing);` - Güncellenmiş entity'yi kaydeder ve döndürür
- **Satır 57:** `});` - map operasyonu kapanışı
- **Satır 58:** `}` - updateEvent metodunun kapanışı
- **Satır 59:** Boş satır
- **Satır 60:** `public boolean deleteEventById(String id) {` - Etkinlik silme metodu, başarı durumunu boolean olarak döndürür
- **Satır 61:** `if (eventRepository.existsById(id)) {` - Önce etkinliğin var olup olmadığını kontrol eder
- **Satır 62:** `eventRepository.deleteById(id);` - Etkinliği siler
- **Satır 63:** `return true;` - Silme işlemi başarılı olduğunda true döndürür
- **Satır 64:** `}` - If bloğu kapanışı
- **Satır 65:** `return false;` - Etkinlik bulunamazsa false döndürür
- **Satır 66:** `}` - deleteEventById metodunun kapanışı
- **Satır 67:** Boş satır
- **Satır 68:** `// --- ARAMA VE FİLTRELEME (SEARCH) ---` - Arama operasyonları bölüm başlığı
- **Satır 69:** Boş satır
- **Satır 70:** `public List<Event> searchEvents(String category, String location) {` - Kategori ve/veya lokasyona göre arama yapan metod
- **Satır 71:** `if (category != null && !category.isBlank() && location != null && !location.isBlank()) {` - Hem kategori hem lokasyon dolu mu kontrol eder
- **Satır 72:** `return eventRepository.findByCategoryAndLocation(category, location);` - İkisine göre de arama yapar
- **Satır 73:** `} else if (category != null && !category.isBlank()) {` - Sadece kategori dolu mu kontrol eder
- **Satır 74:** `return eventRepository.findByCategory(category);` - Sadece kategoriye göre arama yapar
- **Satır 75:** `} else if (location != null && !location.isBlank()) {` - Sadece lokasyon dolu mu kontrol eder
- **Satır 76:** `return eventRepository.findByLocation(location);` - Sadece lokasyona göre arama yapar
- **Satır 77:** `} else {` - Hiçbir filtre belirtilmemişse
- **Satır 78:** `return eventRepository.findAll();` - Tüm etkinlikleri döndürür
- **Satır 79:** `}` - Else bloğu kapanışı
- **Satır 80:** `}` - searchEvents metodunun kapanışı
- **Satır 81:** Boş satır
- **Satır 82:** `// --- DURUM VE KAPASİTE YÖNETİMİ (GELİŞMİŞ ÖZELLİKLER) ---` - Gelişmiş özellikler bölüm başlığı
- **Satır 83:** Boş satır
- **Satır 84:** `// Etkinliği Yayına Al` - Publish işlemi açıklaması
- **Satır 85:** `public Optional<Event> publishEvent(String id) {` - Etkinliği PUBLISHED durumuna getiren metod
- **Satır 86:** `return eventRepository.findById(id)` - Etkinliği ID ile bulur
- **Satır 87:** `.map(existing -> {` - Bulunursa map operasyonu ile işlem yapar
- **Satır 88:** `existing.setStatus("PUBLISHED");` - Durumu PUBLISHED olarak günceller
- **Satır 89:** `return eventRepository.save(existing);` - Güncellenmiş entity'yi kaydeder
- **Satır 90:** `});` - map operasyonu kapanışı
- **Satır 91:** `}` - publishEvent metodunun kapanışı
- **Satır 92:** Boş satır
- **Satır 93:** `// Etkinliği İptal Et` - Cancel işlemi açıklaması
- **Satır 94:** `public Optional<Event> cancelEvent(String id) {` - Etkinliği CANCELED durumuna getiren metod
- **Satır 95:** `return eventRepository.findById(id)` - Etkinliği ID ile bulur
- **Satır 96:** `.map(existing -> {` - Bulunursa map operasyonu ile işlem yapar
- **Satır 97:** `existing.setStatus("CANCELED");` - Durumu CANCELED olarak günceller
- **Satır 98:** `return eventRepository.save(existing);` - Güncellenmiş entity'yi kaydeder
- **Satır 99:** `});` - map operasyonu kapanışı
- **Satır 100:** `}` - cancelEvent metodunun kapanışı
- **Satır 101:** Boş satır
- **Satır 102:** `// Kapasite Azalt (Bilet Satıldığında) - Booking Servisi Kullanacak` - Decrement işlemi açıklaması
- **Satır 103:** `public Optional<Event> decrementCapacity(String id) {` - Kapasiteyi 1 azaltan metod
- **Satır 104:** `return eventRepository.findById(id)` - Etkinliği ID ile bulur
- **Satır 105:** `.filter(event -> event.getCapacity() > 0)` - Kapasite 0'dan büyükse işleme devam eder (negatif kapasite önlenir)
- **Satır 106:** `.map(event -> {` - Filtreden geçerse map operasyonu ile işlem yapar
- **Satır 107:** `event.setCapacity(event.getCapacity() - 1);` - Kapasiteyi 1 azaltır
- **Satır 108:** `return eventRepository.save(event);` - Güncellenmiş entity'yi kaydeder
- **Satır 109:** `});` - map operasyonu kapanışı
- **Satır 110:** `}` - decrementCapacity metodunun kapanışı
- **Satır 111:** Boş satır
- **Satır 112:** `// Kapasite Artır (Bilet İptal Edildiğinde)` - Increment işlemi açıklaması
- **Satır 113:** `public Optional<Event> incrementCapacity(String id) {` - Kapasiteyi 1 artıran metod
- **Satır 114:** `return eventRepository.findById(id)` - Etkinliği ID ile bulur
- **Satır 115:** `.map(event -> {` - Bulunursa map operasyonu ile işlem yapar
- **Satır 116:** `event.setCapacity(event.getCapacity() + 1);` - Kapasiteyi 1 artırır
- **Satır 117:** `return eventRepository.save(event);` - Güncellenmiş entity'yi kaydeder
- **Satır 118:** `});` - map operasyonu kapanışı
- **Satır 119:** `}` - incrementCapacity metodunun kapanışı
- **Satır 120:** `}` - EventService sınıfının kapanışı

#### 12.2.5 EventCatalogController.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/web/EventCatalogController.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.web;` - Bu controller sınıfının web paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.eventcatalog.domain.Event;` - Event entity'sini import eder
- **Satır 4:** `import com.northstars.eventcatalog.dto.EventRequest;` - EventRequest DTO'sunu import eder
- **Satır 5:** `import com.northstars.eventcatalog.dto.EventResponse;` - EventResponse DTO'sunu import eder
- **Satır 6:** `import com.northstars.eventcatalog.mapper.EventMapper;` - EventMapper sınıfını import eder
- **Satır 7:** `import com.northstars.eventcatalog.service.EventService;` - EventService'i import eder
- **Satır 8:** `import jakarta.validation.Valid;` - @Valid anotasyonu için gerekli import (request validasyon)
- **Satır 9:** `import org.springframework.http.ResponseEntity;` - HTTP response dönmek için ResponseEntity'yi import eder
- **Satır 10:** `import org.springframework.web.bind.annotation.*;` - Tüm Spring Web anotasyonlarını import eder (@RestController, @GetMapping, vb.)
- **Satır 11:** Boş satır
- **Satır 12:** `import java.util.List;` - Liste döndüren metodlar için List'i import eder
- **Satır 13:** Boş satır
- **Satır 14:** `@RestController` - Bu sınıfın RESTful web servisi controller'ı olduğunu belirtir, tüm metodlar otomatik olarak JSON döndürür
- **Satır 15:** `@RequestMapping("/api/events")` - Bu controller'ın tüm endpoint'leri /api/events ile başlar
- **Satır 16:** `public class EventCatalogController {` - EventCatalogController sınıfının başlangıcı
- **Satır 17:** Boş satır
- **Satır 18:** `private final EventService eventService;` - EventService dependency'sini final olarak tanımlar
- **Satır 19:** `private final EventMapper eventMapper;` - EventMapper dependency'sini final olarak tanımlar
- **Satır 20:** Boş satır
- **Satır 21:** `public EventCatalogController(EventService eventService, EventMapper eventMapper) {` - Constructor injection ile dependency'leri enjekte eder
- **Satır 22:** `this.eventService = eventService;` - Enjekte edilen eventService'i sınıf değişkenine atar
- **Satır 23:** `this.eventMapper = eventMapper;` - Enjekte edilen eventMapper'ı sınıf değişkenine atar
- **Satır 24:** `}` - Constructor kapanışı
- **Satır 25:** Boş satır
- **Satır 26:** `// Health Check` - Sağlık kontrolü endpoint'i açıklaması
- **Satır 27:** `@GetMapping("/ping")` - GET /api/events/ping endpoint'ini tanımlar
- **Satır 28:** `public ResponseEntity<String> ping() {` - Ping metodunun başlangıcı, String döndürür
- **Satır 29:** `return ResponseEntity.ok("event-catalog-ok");` - HTTP 200 OK ile "event-catalog-ok" mesajı döndürür
- **Satır 30:** `}` - ping metodunun kapanışı
- **Satır 31:** Boş satır
- **Satır 32:** `// =========================================================` - Bölüm ayırıcı çizgi
- **Satır 33:** `// TEMEL CRUD ENDPOINT'LERİ` - CRUD işlemleri bölüm başlığı
- **Satır 34:** `// =========================================================` - Bölüm ayırıcı çizgi
- **Satır 35:** Boş satır
- **Satır 36:** `// 1. TÜM ETKİNLİKLERİ GETİR` - Tüm etkinlikleri listeleme işlemi açıklaması
- **Satır 37:** `@GetMapping` - GET /api/events endpoint'ini tanımlar (base path kullanılır)
- **Satır 38:** `public ResponseEntity<List<EventResponse>> getAll() {` - Tüm etkinlikleri getiren metodun başlangıcı
- **Satır 39:** `List<EventResponse> responses = eventService.getAllEvents()` - Service'ten tüm etkinlikleri alır
- **Satır 40:** `.stream()` - Event listesini stream'e çevirir (fonksiyonel programlama)
- **Satır 41:** `.map(eventMapper::toResponse)` - Her Event nesnesini EventResponse'a dönüştürür (mapper kullanarak)
- **Satır 42:** `.toList();` - Stream'i tekrar listeye çevirir
- **Satır 43:** `return ResponseEntity.ok(responses);` - HTTP 200 OK ile response listesini döndürür
- **Satır 44:** `}` - getAll metodunun kapanışı
- **Satır 45:** Boş satır
- **Satır 46:** `// 2. YENİ: ARAMA ENDPOINT'İ (SEARCH)` - Arama endpoint'i açıklaması
- **Satır 47:** `// Kullanım: /api/events/search?category=Music&location=Istanbul` - Örnek kullanım açıklaması
- **Satır 48:** `@GetMapping("/search")` - GET /api/events/search endpoint'ini tanımlar
- **Satır 49:** `public ResponseEntity<List<EventResponse>> search(` - Arama metodunun başlangıcı
- **Satır 50:** `@RequestParam(required = false) String category,` - Query parameter olarak category alır (opsiyonel)
- **Satır 51:** `@RequestParam(required = false) String location` - Query parameter olarak location alır (opsiyonel)
- **Satır 52:** `) {` - Parametre listesi kapanışı ve metod gövdesi başlangıcı
- **Satır 53:** `List<EventResponse> responses = eventService.searchEvents(category, location)` - Service'ten arama sonuçlarını alır
- **Satır 54:** `.stream()` - Sonuçları stream'e çevirir
- **Satır 55:** `.map(eventMapper::toResponse)` - Her Event'i EventResponse'a dönüştürür
- **Satır 56:** `.toList();` - Stream'i listeye çevirir
- **Satır 57:** `return ResponseEntity.ok(responses);` - HTTP 200 OK ile sonuçları döndürür
- **Satır 58:** `}` - search metodunun kapanışı
- **Satır 59:** Boş satır
- **Satır 60:** `// 3. ID'YE GÖRE GETİR` - ID'ye göre tekil etkinlik getirme açıklaması
- **Satır 61:** `@GetMapping("/{id}")` - GET /api/events/{id} endpoint'ini tanımlar (path variable ile)
- **Satır 62:** `public ResponseEntity<EventResponse> getById(@PathVariable String id) {` - ID ile getirme metodunun başlangıcı, path'ten id parametresini alır
- **Satır 63:** `return eventService.getEventById(id)` - Service'ten Optional<Event> döner
- **Satır 64:** `.map(event -> ResponseEntity.ok(eventMapper.toResponse(event)))` - Event bulunursa EventResponse'a çevirip HTTP 200 döndürür
- **Satır 65:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Event bulunamazsa HTTP 404 Not Found döndürür
- **Satır 66:** `}` - getById metodunun kapanışı
- **Satır 67:** Boş satır
- **Satır 68:** `// 4. OLUŞTUR` - Yeni etkinlik oluşturma açıklaması
- **Satır 69:** `@PostMapping` - POST /api/events endpoint'ini tanımlar
- **Satır 70:** `public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {` - Oluşturma metodunun başlangıcı, @Valid ile validasyon yapılır, @RequestBody ile JSON alınır
- **Satır 71:** `Event eventToSave = eventMapper.toDomain(request);` - EventRequest'i Event entity'sine dönüştürür
- **Satır 72:** `Event saved = eventService.createEvent(eventToSave);` - Service üzerinden etkinliği kaydeder
- **Satır 73:** `return ResponseEntity.status(201).body(eventMapper.toResponse(saved));` - HTTP 201 Created ile kaydedilen etkinliği döndürür
- **Satır 74:** `}` - create metodunun kapanışı
- **Satır 75:** Boş satır
- **Satır 76:** `// 5. GÜNCELLE` - Etkinlik güncelleme açıklaması
- **Satır 77:** `@PutMapping("/{id}")` - PUT /api/events/{id} endpoint'ini tanımlar
- **Satır 78:** `public ResponseEntity<EventResponse> update(` - Güncelleme metodunun başlangıcı
- **Satır 79:** `@PathVariable String id,` - Path'ten güncellenecek etkinliğin ID'sini alır
- **Satır 80:** `@Valid @RequestBody EventRequest request` - Request body'den güncellenmiş verileri alır, validasyon yapılır
- **Satır 81:** `) {` - Parametre listesi kapanışı ve metod gövdesi başlangıcı
- **Satır 82:** `Event eventUpdateInfo = eventMapper.toDomain(request);` - Request'i Event entity'sine dönüştürür
- **Satır 83:** `return eventService.updateEvent(id, eventUpdateInfo)` - Service'ten Optional<Event> döner
- **Satır 84:** `.map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))` - Güncelleme başarılıysa HTTP 200 ile güncellenmiş etkinliği döndürür
- **Satır 85:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Etkinlik bulunamazsa HTTP 404 döndürür
- **Satır 86:** `}` - update metodunun kapanışı
- **Satır 87:** Boş satır
- **Satır 88:** `// 6. SİL` - Etkinlik silme açıklaması
- **Satır 89:** `@DeleteMapping("/{id}")` - DELETE /api/events/{id} endpoint'ini tanımlar
- **Satır 90:** `public ResponseEntity<Void> delete(@PathVariable String id) {` - Silme metodunun başlangıcı, response body yok (Void)
- **Satır 91:** `boolean deleted = eventService.deleteEventById(id);` - Service'ten silme işlemini yapar, başarı durumunu boolean olarak alır
- **Satır 92:** `if (deleted) {` - Silme başarılıysa
- **Satır 93:** `return ResponseEntity.noContent().build();` - HTTP 204 No Content döndürür (başarılı silme)
- **Satır 94:** `} else {` - Silme başarısızsa (etkinlik bulunamadı)
- **Satır 95:** `return ResponseEntity.notFound().build();` - HTTP 404 Not Found döndürür
- **Satır 96:** `}` - if-else bloğu kapanışı
- **Satır 97:** `}` - delete metodunun kapanışı
- **Satır 98:** Boş satır
- **Satır 99:** `// =========================================================` - Bölüm ayırıcı çizgi
- **Satır 100:** `// GELİŞMİŞ ÖZELLİKLER (STATUS & CAPACITY)` - Gelişmiş özellikler bölüm başlığı
- **Satır 101:** `// =========================================================` - Bölüm ayırıcı çizgi
- **Satır 102:** Boş satır
- **Satır 103:** `// Etkinliği Yayına Al (Örn: Taslaktı, yayınlandı)` - Yayınlama işlemi açıklaması
- **Satır 104:** `@PatchMapping("/{id}/publish")` - PATCH /api/events/{id}/publish endpoint'ini tanımlar (kısmi güncelleme)
- **Satır 105:** `public ResponseEntity<EventResponse> publish(@PathVariable String id) {` - Yayınlama metodunun başlangıcı
- **Satır 106:** `return eventService.publishEvent(id)` - Service'ten yayınlama işlemini yapar, Optional döner
- **Satır 107:** `.map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))` - Başarılıysa HTTP 200 ile güncellenmiş etkinliği döndürür
- **Satır 108:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Etkinlik bulunamazsa HTTP 404 döndürür
- **Satır 109:** `}` - publish metodunun kapanışı
- **Satır 110:** Boş satır
- **Satır 111:** `// Etkinliği İptal Et` - İptal işlemi açıklaması
- **Satır 112:** `@PatchMapping("/{id}/cancel")` - PATCH /api/events/{id}/cancel endpoint'ini tanımlar
- **Satır 113:** `public ResponseEntity<EventResponse> cancel(@PathVariable String id) {` - İptal metodunun başlangıcı
- **Satır 114:** `return eventService.cancelEvent(id)` - Service'ten iptal işlemini yapar
- **Satır 115:** `.map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))` - Başarılıysa HTTP 200 ile güncellenmiş etkinliği döndürür
- **Satır 116:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Etkinlik bulunamazsa HTTP 404 döndürür
- **Satır 117:** `}` - cancel metodunun kapanışı
- **Satır 118:** Boş satır
- **Satır 119:** `// KAPASİTE YÖNETİMİ (Booking Service Burayı Çağıracak)` - Kapasite yönetimi açıklaması
- **Satır 120:** `// Normal kullanıcıların burayı çağırmaması için URL'e "internal" ekledik.` - Internal endpoint açıklaması
- **Satır 121:** `// İleride burayı Spring Security ile sadece diğer servislere açabiliriz.` - Gelecek güvenlik planı açıklaması
- **Satır 122:** Boş satır
- **Satır 123:** `@PostMapping("/internal/{id}/decrement-capacity")` - POST /api/events/internal/{id}/decrement-capacity endpoint'ini tanımlar (kapasite azaltma)
- **Satır 124:** `public ResponseEntity<EventResponse> decrementCapacity(@PathVariable String id) {` - Kapasite azaltma metodunun başlangıcı
- **Satır 125:** `return eventService.decrementCapacity(id)` - Service'ten kapasite azaltma işlemini yapar
- **Satır 126:** `.map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))` - Başarılıysa HTTP 200 ile güncellenmiş etkinliği döndürür
- **Satır 127:** `.orElseGet(() -> ResponseEntity.badRequest().build());` - Başarısızsa (kapasite 0 ise) HTTP 400 Bad Request döndürür
- **Satır 128:** `}` - decrementCapacity metodunun kapanışı
- **Satır 129:** Boş satır
- **Satır 130:** `@PostMapping("/internal/{id}/increment-capacity")` - POST /api/events/internal/{id}/increment-capacity endpoint'ini tanımlar (kapasite artırma)
- **Satır 131:** `public ResponseEntity<EventResponse> incrementCapacity(@PathVariable String id) {` - Kapasite artırma metodunun başlangıcı
- **Satır 132:** `return eventService.incrementCapacity(id)` - Service'ten kapasite artırma işlemini yapar
- **Satır 133:** `.map(saved -> ResponseEntity.ok(eventMapper.toResponse(saved)))` - Başarılıysa HTTP 200 ile güncellenmiş etkinliği döndürür
- **Satır 134:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Etkinlik bulunamazsa HTTP 404 döndürür
- **Satır 135:** `}` - incrementCapacity metodunun kapanışı
- **Satır 136:** `}` - EventCatalogController sınıfının kapanışı

#### 12.2.6 EventRequest.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/dto/EventRequest.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.dto;` - Bu DTO sınıfının dto paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import jakarta.validation.constraints.*; // Doğrulama anotasyonları buradan geliyor` - Jakarta Validation API'den tüm constraint anotasyonlarını import eder (@NotBlank, @NotNull, @Future, @Min)
- **Satır 4:** `import java.time.LocalDateTime;` - Tarih-saat için LocalDateTime sınıfını import eder
- **Satır 5:** Boş satır
- **Satır 6:** `public class EventRequest {` - EventRequest DTO sınıfının başlangıcı
- **Satır 7:** Boş satır
- **Satır 8:** `// @NotBlank: Boş ("") veya null olamaz, sadece boşluk ("   ") olamaz.` - @NotBlank anotasyonunun açıklaması
- **Satır 9:** `@NotBlank(message = "Etkinlik başlığı boş olamaz.")` - title alanı için validasyon kuralı, boş geçilemez, hata mesajı Türkçe
- **Satır 10:** `private String title;` - Etkinlik başlığı alanı
- **Satır 11:** Boş satır
- **Satır 12:** `@NotBlank(message = "Açıklama boş olamaz.")` - description alanı için validasyon kuralı
- **Satır 13:** `private String description;` - Etkinlik açıklaması alanı
- **Satır 14:** Boş satır
- **Satır 15:** `@NotBlank(message = "Lokasyon bilgisi zorunludur.")` - location alanı için validasyon kuralı
- **Satır 16:** `private String location;` - Etkinlik lokasyonu alanı
- **Satır 17:** Boş satır
- **Satır 18:** `// @NotNull: Tarih nesnesi null olamaz.` - @NotNull anotasyonunun açıklaması
- **Satır 19:** `// @Future: Tarih bugünden ileri bir tarih olmalıdır. (Geçmişe etkinlik eklenemez)` - @Future anotasyonunun açıklaması
- **Satır 20:** `@NotNull(message = "Tarih boş olamaz.")` - date alanı için null kontrolü
- **Satır 21:** `@Future(message = "Etkinlik tarihi gelecekte olmalıdır.")` - date alanı için gelecek tarih kontrolü
- **Satır 22:** `private LocalDateTime date;` - Etkinlik tarihi ve saati alanı
- **Satır 23:** Boş satır
- **Satır 24:** `@NotBlank(message = "Kategori seçilmelidir.")` - category alanı için validasyon kuralı
- **Satır 25:** `private String category;` - Etkinlik kategorisi alanı (Müzik, Tiyatro, Spor, vb.)
- **Satır 26:** Boş satır
- **Satır 27:** `// @Min(1): Kapasite en az 1 olmalıdır.` - @Min anotasyonunun açıklaması
- **Satır 28:** `@Min(value = 1, message = "Kapasite en az 1 olmalıdır.")` - capacity alanı için minimum değer kontrolü
- **Satır 29:** `private int capacity;` - Etkinlik kapasitesi alanı
- **Satır 30:** Boş satır
- **Satır 31:** `// @Min(0): Fiyat negatif olamaz (0 olabilir, ücretsiz etkinlikler için).` - Fiyat validasyonu açıklaması
- **Satır 32:** `@Min(value = 0, message = "Fiyat negatif olamaz.")` - price alanı için minimum değer kontrolü (0 veya pozitif)
- **Satır 33:** `private double price;` - Etkinlik fiyatı alanı
- **Satır 34:** Boş satır
- **Satır 35:** `// --- CONSTRUCTORS (Aynı kalıyor) ---` - Constructor bölümü başlığı
- **Satır 36:** `public EventRequest() {` - Parametresiz (default) constructor, Spring ve Jackson için gerekli
- **Satır 37:** `}` - Default constructor kapanışı
- **Satır 38:** Boş satır
- **Satır 39:** `public EventRequest(String title, String description, String location, LocalDateTime date, String category, int capacity, double price) {` - Tüm alanları alan parametreli constructor
- **Satır 40:** `this.title = title;` - title parametresini sınıf değişkenine atar
- **Satır 41:** `this.description = description;` - description parametresini sınıf değişkenine atar
- **Satır 42:** `this.location = location;` - location parametresini sınıf değişkenine atar
- **Satır 43:** `this.date = date;` - date parametresini sınıf değişkenine atar
- **Satır 44:** `this.category = category;` - category parametresini sınıf değişkenine atar
- **Satır 45:** `this.capacity = capacity;` - capacity parametresini sınıf değişkenine atar
- **Satır 46:** `this.price = price;` - price parametresini sınıf değişkenine atar
- **Satır 47:** `}` - Parametreli constructor kapanışı
- **Satır 48:** Boş satır
- **Satır 49:** `// --- GETTER & SETTER (Aynı kalıyor) ---` - Getter/Setter bölümü başlığı
- **Satır 50:** `public String getTitle() { return title; }` - title getter metodu
- **Satır 51:** `public void setTitle(String title) { this.title = title; }` - title setter metodu
- **Satır 52:** Boş satır
- **Satır 53:** `public String getDescription() { return description; }` - description getter metodu
- **Satır 54:** `public void setDescription(String description) { this.description = description; }` - description setter metodu
- **Satır 55:** Boş satır
- **Satır 56:** `public String getLocation() { return location; }` - location getter metodu
- **Satır 57:** `public void setLocation(String location) { this.location = location; }` - location setter metodu
- **Satır 58:** Boş satır
- **Satır 59:** `public LocalDateTime getDate() { return date; }` - date getter metodu
- **Satır 60:** `public void setDate(LocalDateTime date) { this.date = date; }` - date setter metodu
- **Satır 61:** Boş satır
- **Satır 62:** `public String getCategory() { return category; }` - category getter metodu
- **Satır 63:** `public void setCategory(String category) { this.category = category; }` - category setter metodu
- **Satır 64:** Boş satır
- **Satır 65:** `public int getCapacity() { return capacity; }` - capacity getter metodu
- **Satır 66:** `public void setCapacity(int capacity) { this.capacity = capacity; }` - capacity setter metodu
- **Satır 67:** Boş satır
- **Satır 68:** `public double getPrice() { return price; }` - price getter metodu
- **Satır 69:** `public void setPrice(double price) { this.price = price; }` - price setter metodu
- **Satır 70:** `}` - EventRequest sınıfının kapanışı

#### 12.2.7 EventResponse.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/dto/EventResponse.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.dto;` - Bu DTO sınıfının dto paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import java.time.LocalDateTime; // Düzeltme: LocalDate yerine LocalDateTime` - LocalDateTime import açıklaması, eskiden LocalDate kullanılıyordu
- **Satır 4:** Boş satır
- **Satır 5:** `public class EventResponse {` - EventResponse DTO sınıfının başlangıcı
- **Satır 6:** Boş satır
- **Satır 7:** `// --- MEVCUT ALANLAR ---` - Mevcut alanlar bölüm başlığı
- **Satır 8:** `private String id;` - MongoDB'deki ObjectId (String olarak döndürülür)
- **Satır 9:** `private String title;` - Etkinlik başlığı
- **Satır 10:** `private String description;` - Etkinlik açıklaması
- **Satır 11:** `private String location;` - Etkinlik lokasyonu
- **Satır 12:** `private LocalDateTime date; // TİP GÜNCELLENDİ: Tarih + Saat` - Etkinlik tarih ve saati, tip değişikliği açıklaması
- **Satır 13:** Boş satır
- **Satır 14:** `// --- YENİ EKLENEN ALANLAR (Sistem Tasarımına Uygun) ---` - Yeni eklenen alanlar bölüm başlığı
- **Satır 15:** `private String category;    // Kategori bilgisi artık dönülecek` - Kategori alanı açıklaması
- **Satır 16:** `private int capacity;       // Kalan kontenjan vs. için önemli` - Kapasite alanı açıklaması
- **Satır 17:** `private double price;       // Fiyat bilgisi` - Fiyat alanı açıklaması
- **Satır 18:** `private String organizerId; // Organizatör ID'si` - Organizatör ID alanı açıklaması
- **Satır 19:** `private String status;      // DRAFT, PUBLISHED, CANCELED` - Etkinlik durumu alanı açıklaması
- **Satır 20:** Boş satır
- **Satır 21:** `// 1. Boş Constructor` - Default constructor açıklaması
- **Satır 22:** `public EventResponse() {` - Parametresiz constructor, Jackson için gerekli (JSON serializasyon)
- **Satır 23:** `}` - Default constructor kapanışı
- **Satır 24:** Boş satır
- **Satır 25:** `// 2. Dolu Constructor (Tüm alanları kapsayacak şekilde güncellendi)` - Kısmi parametreli constructor açıklaması
- **Satır 26:** `public EventResponse(String id, String title, String description, String category, String location, LocalDateTime date, int capacity, double price) {` - 8 parametreli constructor (organizerId ve status hariç)
- **Satır 27:** `this.id = id;` - id parametresini sınıf değişkenine atar
- **Satır 28:** `this.title = title;` - title parametresini sınıf değişkenine atar
- **Satır 29:** `this.description = description;` - description parametresini sınıf değişkenine atar
- **Satır 30:** `this.category = category;` - category parametresini sınıf değişkenine atar
- **Satır 31:** `this.location = location;` - location parametresini sınıf değişkenine atar
- **Satır 32:** `this.date = date;` - date parametresini sınıf değişkenine atar
- **Satır 33:** `this.capacity = capacity;` - capacity parametresini sınıf değişkenine atar
- **Satır 34:** `this.price = price;` - price parametresini sınıf değişkenine atar
- **Satır 35:** `}` - 8 parametreli constructor kapanışı
- **Satır 36:** Boş satır
- **Satır 37:** `// 3. Tam Constructor (organizerId ve status dahil)` - Tam constructor açıklaması
- **Satır 38:** `public EventResponse(String id, String title, String description, String category, String location, LocalDateTime date, int capacity, double price, String organizerId, String status) {` - 10 parametreli tam constructor
- **Satır 39:** `this.id = id;` - id parametresini sınıf değişkenine atar
- **Satır 40:** `this.title = title;` - title parametresini sınıf değişkenine atar
- **Satır 41:** `this.description = description;` - description parametresini sınıf değişkenine atar
- **Satır 42:** `this.category = category;` - category parametresini sınıf değişkenine atar
- **Satır 43:** `this.location = location;` - location parametresini sınıf değişkenine atar
- **Satır 44:** `this.date = date;` - date parametresini sınıf değişkenine atar
- **Satır 45:** `this.capacity = capacity;` - capacity parametresini sınıf değişkenine atar
- **Satır 46:** `this.price = price;` - price parametresini sınıf değişkenine atar
- **Satır 47:** `this.organizerId = organizerId;` - organizerId parametresini sınıf değişkenine atar
- **Satır 48:** `this.status = status;` - status parametresini sınıf değişkenine atar
- **Satır 49:** `}` - Tam constructor kapanışı
- **Satır 50:** Boş satır
- **Satır 51:** `// --- GETTER VE SETTER METOTLARI ---` - Getter/Setter bölümü başlığı
- **Satır 52:** Boş satır
- **Satır 53:** `public String getId() {` - id getter metodu
- **Satır 54:** `return id;` - id değerini döndürür
- **Satır 55:** `}` - getId metodunun kapanışı
- **Satır 56:** `public void setId(String id) {` - id setter metodu
- **Satır 57:** `this.id = id;` - id değerini set eder
- **Satır 58:** `}` - setId metodunun kapanışı
- **Satır 59:** Boş satır
- **Satır 60:** `public String getTitle() {` - title getter metodu
- **Satır 61:** `return title;` - title değerini döndürür
- **Satır 62:** `}` - getTitle metodunun kapanışı
- **Satır 63:** `public void setTitle(String title) {` - title setter metodu
- **Satır 64:** `this.title = title;` - title değerini set eder
- **Satır 65:** `}` - setTitle metodunun kapanışı
- **Satır 66:** Boş satır
- **Satır 67:** `public String getDescription() {` - description getter metodu
- **Satır 68:** `return description;` - description değerini döndürür
- **Satır 69:** `}` - getDescription metodunun kapanışı
- **Satır 70:** `public void setDescription(String description) {` - description setter metodu
- **Satır 71:** `this.description = description;` - description değerini set eder
- **Satır 72:** `}` - setDescription metodunun kapanışı
- **Satır 73:** Boş satır
- **Satır 74:** `public String getCategory() { // Yeni Getter` - category getter metodu (yeni eklenen)
- **Satır 75:** `return category;` - category değerini döndürür
- **Satır 76:** `}` - getCategory metodunun kapanışı
- **Satır 77:** `public void setCategory(String category) { // Yeni Setter` - category setter metodu (yeni eklenen)
- **Satır 78:** `this.category = category;` - category değerini set eder
- **Satır 79:** `}` - setCategory metodunun kapanışı
- **Satır 80:** Boş satır
- **Satır 81:** `public String getLocation() {` - location getter metodu
- **Satır 82:** `return location;` - location değerini döndürür
- **Satır 83:** `}` - getLocation metodunun kapanışı
- **Satır 84:** `public void setLocation(String location) {` - location setter metodu
- **Satır 85:** `this.location = location;` - location değerini set eder
- **Satır 86:** `}` - setLocation metodunun kapanışı
- **Satır 87:** Boş satır
- **Satır 88:** `public LocalDateTime getDate() { // Tipi LocalDateTime oldu` - date getter metodu, tip değişikliği açıklaması
- **Satır 89:** `return date;` - date değerini döndürür
- **Satır 90:** `}` - getDate metodunun kapanışı
- **Satır 91:** `public void setDate(LocalDateTime date) { // Tipi LocalDateTime oldu` - date setter metodu, tip değişikliği açıklaması
- **Satır 92:** `this.date = date;` - date değerini set eder
- **Satır 93:** `}` - setDate metodunun kapanışı
- **Satır 94:** Boş satır
- **Satır 95:** `public int getCapacity() { // Yeni Getter` - capacity getter metodu (yeni eklenen)
- **Satır 96:** `return capacity;` - capacity değerini döndürür
- **Satır 97:** `}` - getCapacity metodunun kapanışı
- **Satır 98:** `public void setCapacity(int capacity) { // Yeni Setter` - capacity setter metodu (yeni eklenen)
- **Satır 99:** `this.capacity = capacity;` - capacity değerini set eder
- **Satır 100:** `}` - setCapacity metodunun kapanışı
- **Satır 101:** Boş satır
- **Satır 102:** `public double getPrice() { // Yeni Getter` - price getter metodu (yeni eklenen)
- **Satır 103:** `return price;` - price değerini döndürür
- **Satır 104:** `}` - getPrice metodunun kapanışı
- **Satır 105:** `public void setPrice(double price) { // Yeni Setter` - price setter metodu (yeni eklenen)
- **Satır 106:** `this.price = price;` - price değerini set eder
- **Satır 107:** `}` - setPrice metodunun kapanışı
- **Satır 108:** Boş satır
- **Satır 109:** `public String getOrganizerId() {` - organizerId getter metodu
- **Satır 110:** `return organizerId;` - organizerId değerini döndürür
- **Satır 111:** `}` - getOrganizerId metodunun kapanışı
- **Satır 112:** `public void setOrganizerId(String organizerId) {` - organizerId setter metodu
- **Satır 113:** `this.organizerId = organizerId;` - organizerId değerini set eder
- **Satır 114:** `}` - setOrganizerId metodunun kapanışı
- **Satır 115:** Boş satır
- **Satır 116:** `public String getStatus() {` - status getter metodu
- **Satır 117:** `return status;` - status değerini döndürür
- **Satır 118:** `}` - getStatus metodunun kapanışı
- **Satır 119:** `public void setStatus(String status) {` - status setter metodu
- **Satır 120:** `this.status = status;` - status değerini set eder
- **Satır 121:** `}` - setStatus metodunun kapanışı
- **Satır 122:** `}` - EventResponse sınıfının kapanışı

#### 12.2.8 EventMapper.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/mapper/EventMapper.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.mapper;` - Bu mapper sınıfının mapper paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.eventcatalog.domain.Event;` - Event entity'sini import eder
- **Satır 4:** `import com.northstars.eventcatalog.dto.EventRequest;` - EventRequest DTO'sunu import eder
- **Satır 5:** `import com.northstars.eventcatalog.dto.EventResponse;` - EventResponse DTO'sunu import eder
- **Satır 6:** `import org.springframework.stereotype.Component;` - @Component anotasyonu için gerekli import
- **Satır 7:** Boş satır
- **Satır 8:** `@Component // Bu anotasyon sayesinde Spring bu sınıfı tanır ve Controller'a enjekte edebilir.` - Spring bean olarak tanımlanma açıklaması
- **Satır 9:** `public class EventMapper {` - EventMapper sınıfının başlangıcı
- **Satır 10:** Boş satır
- **Satır 11:** `// Domain (Veritabanı Nesnesi) -> Response (Kullanıcıya giden)` - toResponse metodunun amacı açıklaması
- **Satır 12:** `public EventResponse toResponse(Event event) {` - Event entity'sini EventResponse DTO'suna dönüştüren metodun başlangıcı
- **Satır 13:** `if (event == null) {` - Event nesnesi null ise kontrol eder
- **Satır 14:** `return null;` - Null ise null döndürür (güvenli dönüşüm)
- **Satır 15:** `}` - if bloğu kapanışı
- **Satır 16:** `return new EventResponse(` - Yeni EventResponse nesnesi oluşturur
- **Satır 17:** `event.getId(),` - Event'in ID'sini response'a kopyalar
- **Satır 18:** `event.getTitle(),` - Event'in başlığını response'a kopyalar
- **Satır 19:** `event.getDescription(),` - Event'in açıklamasını response'a kopyalar
- **Satır 20:** `event.getCategory(),` - Event'in kategorisini response'a kopyalar
- **Satır 21:** `event.getLocation(),` - Event'in lokasyonunu response'a kopyalar
- **Satır 22:** `event.getDate(),` - Event'in tarihini response'a kopyalar
- **Satır 23:** `event.getCapacity(),` - Event'in kapasitesini response'a kopyalar
- **Satır 24:** `event.getPrice()` - Event'in fiyatını response'a kopyalar (son parametre, virgül yok)
- **Satır 25:** `);` - EventResponse constructor çağrısı kapanışı
- **Satır 26:** `}` - toResponse metodunun kapanışı
- **Satır 27:** Boş satır
- **Satır 28:** `// Request (Kullanıcıdan gelen) -> Domain (Veritabanı Nesnesi)` - toDomain metodunun amacı açıklaması
- **Satır 29:** `public Event toDomain(EventRequest request) {` - EventRequest DTO'sunu Event entity'sine dönüştüren metodun başlangıcı
- **Satır 30:** `if (request == null) {` - Request nesnesi null ise kontrol eder
- **Satır 31:** `return null;` - Null ise null döndürür (güvenli dönüşüm)
- **Satır 32:** `}` - if bloğu kapanışı
- **Satır 33:** `return new Event(` - Yeni Event nesnesi oluşturur
- **Satır 34:** `request.getTitle(),` - Request'in başlığını Event'e kopyalar
- **Satır 35:** `request.getDescription(),` - Request'in açıklamasını Event'e kopyalar
- **Satır 36:** `request.getCategory(),` - Request'in kategorisini Event'e kopyalar
- **Satır 37:** `request.getLocation(),` - Request'in lokasyonunu Event'e kopyalar
- **Satır 38:** `request.getDate(),` - Request'in tarihini Event'e kopyalar
- **Satır 39:** `request.getCapacity(),` - Request'in kapasitesini Event'e kopyalar
- **Satır 40:** `request.getPrice()` - Request'in fiyatını Event'e kopyalar (son parametre, virgül yok)
- **Satır 41:** `);` - Event constructor çağrısı kapanışı
- **Satır 42:** `}` - toDomain metodunun kapanışı
- **Satır 43:** `}` - EventMapper sınıfının kapanışı

#### 12.2.9 EventDataSeeder.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/config/EventDataSeeder.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.config;` - Bu seeder sınıfının config paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.eventcatalog.domain.Event;` - Event entity'sini import eder
- **Satır 4:** `import com.northstars.eventcatalog.repository.EventRepository;` - EventRepository'yi import eder
- **Satır 5:** `import org.springframework.boot.CommandLineRunner;` - Uygulama başladığında otomatik çalışan interface'i import eder
- **Satır 6:** `import org.springframework.stereotype.Component;` - @Component anotasyonu için gerekli import
- **Satır 7:** Boş satır
- **Satır 8:** `import java.time.LocalDateTime;` - Tarih-saat işlemleri için LocalDateTime'ı import eder
- **Satır 9:** `import java.util.ArrayList;` - ArrayList koleksiyonunu import eder
- **Satır 10:** `import java.util.List;` - List interface'ini import eder
- **Satır 11:** Boş satır
- **Satır 12:** `@Component` - Bu sınıfın Spring bean'i olduğunu belirtir, otomatik olarak çalıştırılır
- **Satır 13:** `public class EventDataSeeder implements CommandLineRunner {` - EventDataSeeder sınıfı, CommandLineRunner interface'ini implement eder (run metodu zorunlu)
- **Satır 14:** Boş satır
- **Satır 15:** `private final EventRepository eventRepository;` - EventRepository dependency'sini final olarak tanımlar
- **Satır 16:** Boş satır
- **Satır 17:** `public EventDataSeeder(EventRepository eventRepository) {` - Constructor injection ile EventRepository'yi enjekte eder
- **Satır 18:** `this.eventRepository = eventRepository;` - Enjekte edilen repository'yi sınıf değişkenine atar
- **Satır 19:** `}` - Constructor kapanışı
- **Satır 20:** Boş satır
- **Satır 21:** `@Override` - CommandLineRunner interface'inden gelen run metodunu override eder
- **Satır 22:** `public void run(String... args) throws Exception {` - Uygulama başladığında otomatik çalışan metod
- **Satır 23:** `// Veritabanı doluysa ekleme yapma` - Duplicate data engellemek için kontrol açıklaması
- **Satır 24:** `if (eventRepository.count() > 0) {` - Veritabanında kayıt var mı kontrol eder
- **Satır 25:** `return;` - Kayıt varsa seeding işlemini atlar
- **Satır 26:** `}` - if bloğu kapanışı
- **Satır 27:** Boş satır
- **Satır 28:** `System.out.println("⏳ Veritabanı boş, etkinlik verileri yükleniyor...");` - Konsola bilgilendirme mesajı yazdırır
- **Satır 29:** Boş satır
- **Satır 30:** `List<Event> events = new ArrayList<>();` - Etkinlikleri tutacak boş liste oluşturur
- **Satır 31:** `LocalDateTime now = LocalDateTime.now();` - Şu anki tarih-saati alır (etkinlik tarihleri buna göre hesaplanacak)
- **Satır 32:** Boş satır
- **Satır 33:** `// --- KATEGORİ: MÜZİK ---` - Müzik kategorisi etkinlikleri bölüm başlığı
- **Satır 34:** `events.add(createEvent("Tarkan - Harbiye Açıkhava", "Megastar ile unutulmaz bir yaz akşamı.", "İstanbul", now.plusDays(10), "Müzik", 5000, 1500.0));` - Tarkan konseri etkinliği oluşturur ve listeye ekler (10 gün sonra)
- **Satır 35:** `events.add(createEvent("Fazıl Say Piyano Resitali", "Dünyaca ünlü piyanistten klasik eserler.", "Ankara", now.plusDays(15), "Müzik", 1200, 800.0));` - Fazıl Say resitali etkinliği (15 gün sonra)
- **Satır 36:** `events.add(createEvent("Electronica Festivali", "Sabaha kadar sürecek elektronik müzik şöleni.", "İstanbul", now.plusDays(20), "Müzik", 8000, 600.0));` - Elektronik müzik festivali (20 gün sonra)
- **Satır 37:** `events.add(createEvent("Duman Konseri", "Rock müziğin efsane grubu sahnede.", "İzmir", now.plusDays(5), "Müzik", 3000, 450.0));` - Duman rock konseri (5 gün sonra)
- **Satır 38:** `events.add(createEvent("Caz ve Şarap Gecesi", "Rahatlatıcı caz müzik eşliğinde tadım.", "Bursa", now.plusDays(8), "Müzik", 150, 1200.0));` - Caz müzik etkinliği (8 gün sonra)
- **Satır 39:** `events.add(createEvent("Sertab Erener Senfonik", "Senfoni orkestrası eşliğinde.", "İstanbul", now.plusDays(25), "Müzik", 2500, 900.0));` - Sertab Erener senfonik konseri (25 gün sonra)
- **Satır 40:** `events.add(createEvent("90'lar Türkçe Pop Partisi", "Eski günlere dönüş.", "Antalya", now.plusDays(2), "Müzik", 500, 300.0));` - 90'lar pop partisi (2 gün sonra)
- **Satır 41:** `events.add(createEvent("Athena Gökhan", "Ska ve Punk rock enerjisi.", "İstanbul", now.plusDays(30), "Müzik", 4000, 550.0));` - Athena konseri (30 gün sonra)
- **Satır 42:** `events.add(createEvent("Pazar Sabahı Klasikleri", "Vivaldi ile güne başla.", "Online", now.plusDays(7), "Müzik", 10000, 50.0));` - Online klasik müzik etkinliği (7 gün sonra)
- **Satır 43:** `events.add(createEvent("Alternatif Rock Gecesi", "Genç grupler sahne alıyor.", "Ankara", now.plusDays(12), "Müzik", 300, 200.0));` - Alternatif rock konseri (12 gün sonra)
- **Satır 44:** Boş satır
- **Satır 45:** `// --- KATEGORİ: TİYATRO ---` - Tiyatro kategorisi etkinlikleri bölüm başlığı
- **Satır 46:** `events.add(createEvent("Hamlet - Modern Uyarlama", "Shakespeare klasiğine modern bir bakış.", "İstanbul", now.plusDays(3), "Tiyatro", 400, 250.0));` - Hamlet oyunu (3 gün sonra)
- **Satır 47:** `events.add(createEvent("Zengin Mutfağı", "Şener Şen efsanesi sahnede.", "İstanbul", now.plusDays(40), "Tiyatro", 600, 750.0));` - Zengin Mutfağı oyunu (40 gün sonra)
- **Satır 48:** `events.add(createEvent("Cimri", "Moliere'in ölümsüz eseri.", "Bursa", now.plusDays(18), "Tiyatro", 500, 180.0));` - Cimri oyunu (18 gün sonra)
- **Satır 49:** `events.add(createEvent("Kel Şarkıcı", "Absürd tiyatronun en iyi örneği.", "İzmir", now.plusDays(22), "Tiyatro", 250, 150.0));` - Kel Şarkıcı oyunu (22 gün sonra)
- **Satır 50:** `events.add(createEvent("Alice Müzikali", "Görsel bir şölen.", "İstanbul", now.plusDays(60), "Tiyatro", 2000, 1200.0));` - Alice müzikali (60 gün sonra)
- **Satır 51:** `events.add(createEvent("Tek Kişilik Dev Kadro", "Kahkaha dolu stand-up gösterisi.", "Ankara", now.plusDays(6), "Tiyatro", 700, 350.0));` - Stand-up gösterisi (6 gün sonra)
- **Satır 52:** `events.add(createEvent("Küçük Prens", "Çocuklar ve yetişkinler için.", "Antalya", now.plusDays(9), "Tiyatro", 300, 100.0));` - Küçük Prens oyunu (9 gün sonra)
- **Satır 53:** `events.add(createEvent("Kral Lear", "Dramatik bir başyapıt.", "İstanbul", now.plusDays(35), "Tiyatro", 550, 400.0));` - Kral Lear oyunu (35 gün sonra)
- **Satır 54:** `events.add(createEvent("Doğaçlama Tiyatro Ligi", "Seyirci katılımıyla interaktif komedi.", "İzmir", now.plusDays(14), "Tiyatro", 200, 120.0));` - İnteraktif tiyatro (14 gün sonra)
- **Satır 55:** `events.add(createEvent("Operadaki Hayalet", "Müzikal tiyatro klasiği.", "İstanbul", now.plusDays(90), "Tiyatro", 1500, 2000.0));` - Operadaki Hayalet müzikali (90 gün sonra)
- **Satır 56:** Boş satır
- **Satır 57:** `// --- KATEGORİ: TEKNOLOJİ & EĞİTİM ---` - Teknoloji ve eğitim kategorisi etkinlikleri bölüm başlığı
- **Satır 58:** `events.add(createEvent("Java Spring Boot Kampı", "Microservis mimarisine giriş.", "Online", now.plusDays(5), "Teknoloji", 100, 0.0));` - Ücretsiz Java eğitimi (5 gün sonra)
- **Satır 59:** `events.add(createEvent("Yapay Zeka Zirvesi 2025", "Geleceğin teknolojileri konuşuluyor.", "İstanbul", now.plusDays(45), "Konferans", 1500, 2500.0));` - AI zirvesi (45 gün sonra)
- **Satır 60:** `events.add(createEvent("React & Frontend Dünyası", "Modern web geliştirme teknikleri.", "Online", now.plusDays(10), "Teknoloji", 200, 50.0));` - React eğitimi (10 gün sonra)
- **Satır 61:** `events.add(createEvent("Blockchain ve Kripto", "Finansın geleceği.", "İstanbul", now.plusDays(28), "Konferans", 800, 1000.0));` - Blockchain konferansı (28 gün sonra)
- **Satır 62:** `events.add(createEvent("Fotoğrafçılık Atölyesi", "Temel fotoğrafçılık eğitimi.", "Bursa", now.plusDays(7), "Eğitim", 20, 500.0));` - Fotoğrafçılık atölyesi (7 gün sonra)
- **Satır 63:** `events.add(createEvent("Seramik Yapımı Atölyesi", "Kendi kupanı kendin yap.", "İzmir", now.plusDays(3), "Sanat", 15, 800.0));` - Seramik atölyesi (3 gün sonra)
- **Satır 64:** `events.add(createEvent("Mobil Oyun Geliştirme", "Unity ile oyun yapımı.", "Ankara", now.plusDays(30), "Teknoloji", 50, 200.0));` - Unity oyun geliştirme eğitimi (30 gün sonra)
- **Satır 65:** `events.add(createEvent("Siber Güvenlik Zirvesi", "Hackers & Defenders.", "Antalya", now.plusDays(50), "Konferans", 600, 1500.0));` - Siber güvenlik zirvesi (50 gün sonra)
- **Satır 66:** `events.add(createEvent("İtalyan Mutfağı Kursu", "Pizza ve Makarna yapımı.", "İstanbul", now.plusDays(12), "Eğitim", 10, 2500.0));` - İtalyan mutfağı eğitimi (12 gün sonra)
- **Satır 67:** `events.add(createEvent("Girişimcilik 101", "Start-up nasıl kurulur?", "Online", now.plusDays(2), "Konferans", 5000, 0.0));` - Ücretsiz girişimcilik konferansı (2 gün sonra)
- **Satır 68:** Boş satır
- **Satır 69:** `// --- KATEGORİ: SPOR ---` - Spor kategorisi etkinlikleri bölüm başlığı
- **Satır 70:** `events.add(createEvent("İstanbul Maratonu", "Kıtalararası koşu deneyimi.", "İstanbul", now.plusDays(120), "Spor", 50000, 300.0));` - İstanbul maratonu (120 gün sonra)
- **Satır 71:** `events.add(createEvent("Yoga ve Meditasyon Kampı", "Doğayla iç içe huzur.", "Antalya", now.plusDays(25), "Spor", 50, 5000.0));` - Yoga kampı (25 gün sonra)
- **Satır 72:** `events.add(createEvent("Fenerbahçe - Galatasaray", "Heyecan dolu derbi maçı.", "İstanbul", now.plusDays(15), "Spor", 52000, 1000.0));` - Derbi maçı (15 gün sonra)
- **Satır 73:** `events.add(createEvent("Belgrad Ormanı Yürüyüşü", "Hafta sonu temiz hava.", "İstanbul", now.plusDays(4), "Spor", 100, 50.0));` - Doğa yürüyüşü (4 gün sonra)
- **Satır 74:** `events.add(createEvent("Kapadokya Balon Turu", "Eşsiz manzarada uçuş.", "Nevşehir", now.plusDays(20), "Spor", 40, 4000.0));` - Balon turu (20 gün sonra)
- **Satır 75:** `events.add(createEvent("Crossfit Turnuvası", "Gücünü test et.", "İzmir", now.plusDays(35), "Spor", 200, 150.0));` - Crossfit turnuvası (35 gün sonra)
- **Satır 76:** `events.add(createEvent("Tenis Başlangıç Dersi", "Profesyonel eğitmenlerle.", "Ankara", now.plusDays(8), "Spor", 10, 600.0));` - Tenis dersi (8 gün sonra)
- **Satır 77:** `events.add(createEvent("Yamaç Paraşütü", "Ölüdeniz manzarası.", "Fethiye", now.plusDays(60), "Spor", 20, 2500.0));` - Yamaç paraşütü (60 gün sonra)
- **Satır 78:** `events.add(createEvent("Gece Bisiklet Turu", "Şehri pedallayarak keşfet.", "Bursa", now.plusDays(6), "Spor", 100, 0.0));` - Ücretsiz bisiklet turu (6 gün sonra)
- **Satır 79:** `events.add(createEvent("Formula 1 İstanbul GP", "Hız tutkunları için.", "İstanbul", now.plusDays(200), "Spor", 80000, 3000.0));` - F1 yarışı (200 gün sonra)
- **Satır 80:** Boş satır
- **Satır 81:** `// --- KATEGORİ: SANAT & KÜLTÜR ---` - Sanat ve kültür kategorisi etkinlikleri bölüm başlığı
- **Satır 82:** `events.add(createEvent("Modern Sanat Sergisi", "Çağdaş sanatçıların eserleri.", "İstanbul", now.plusDays(1), "Sanat", 1000, 100.0));` - Sanat sergisi (1 gün sonra)
- **Satır 83:** `events.add(createEvent("Heykel Sempozyumu", "Taşa şekil verenler.", "Bursa", now.plusDays(40), "Sanat", 500, 0.0));` - Ücretsiz heykel sempozyumu (40 gün sonra)
- **Satır 84:** `events.add(createEvent("Bağımsız Filmler Festivali", "Sinema severler buluşuyor.", "Ankara", now.plusDays(18), "Sanat", 300, 120.0));` - Film festivali (18 gün sonra)
- **Satır 85:** `events.add(createEvent("Sahaflar Festivali", "Eski kitap kokusu.", "İstanbul", now.plusDays(10), "Sanat", 5000, 0.0));` - Ücretsiz kitap festivali (10 gün sonra)
- **Satır 86:** `events.add(createEvent("Gaziantep Gastronomi", "Yöresel lezzetler.", "Gaziantep", now.plusDays(30), "Sanat", 2000, 200.0));` - Gastronomi etkinliği (30 gün sonra)
- **Satır 87:** `events.add(createEvent("Antika Pazarı", "Geçmişten günümüze.", "Ankara", now.plusDays(5), "Sanat", 1000, 0.0));` - Ücretsiz antika pazarı (5 gün sonra)
- **Satır 88:** `events.add(createEvent("Dijital Işık Gösterisi", "Işık ve ses enstalasyonu.", "İstanbul", now.plusDays(22), "Sanat", 400, 300.0));` - Işık gösterisi (22 gün sonra)
- **Satır 89:** `events.add(createEvent("Çömlek Festivali", "Toprağın sanata dönüşümü.", "Nevşehir", now.plusDays(55), "Sanat", 1000, 50.0));` - Çömlek festivali (55 gün sonra)
- **Satır 90:** `events.add(createEvent("Kahve Festivali", "Dünyadan kahve çekirdekleri.", "İstanbul", now.plusDays(14), "Sanat", 3000, 250.0));` - Kahve festivali (14 gün sonra)
- **Satır 91:** `events.add(createEvent("Edebiyat Söyleşileri", "Ünlü yazarlarla buluşma.", "İzmir", now.plusDays(16), "Sanat", 200, 0.0));` - Ücretsiz edebiyat söyleşileri (16 gün sonra)
- **Satır 92:** Boş satır
- **Satır 93:** `// Hepsini kaydet` - Toplu kaydetme işlemi açıklaması
- **Satır 94:** `eventRepository.saveAll(events);` - Tüm etkinlikleri MongoDB'ye toplu olarak kaydeder (batch insert)
- **Satır 95:** `System.out.println("🚀 Etkinlik verileri başarıyla yüklendi!");` - Konsola başarı mesajı yazdırır
- **Satır 96:** `}` - run metodunun kapanışı
- **Satır 97:** Boş satır
- **Satır 98:** `private Event createEvent(String title, String description, String location, LocalDateTime date, String category, Integer capacity, Double price) {` - Yardımcı metod: Parametrelerden Event nesnesi oluşturur
- **Satır 99:** `Event event = new Event();` - Yeni boş Event nesnesi oluşturur
- **Satır 100:** `event.setTitle(title);` - Başlığı set eder
- **Satır 101:** `event.setDescription(description);` - Açıklamayı set eder
- **Satır 102:** `event.setLocation(location);` - Lokasyonu set eder
- **Satır 103:** `event.setDate(date);` - Tarihi set eder
- **Satır 104:** `event.setCategory(category);` - Kategoriyi set eder
- **Satır 105:** `event.setCapacity(capacity);` - Kapasiteyi set eder
- **Satır 106:** `event.setPrice(price);` - Fiyatı set eder
- **Satır 107:** `event.setStatus("PUBLISHED");` - Tüm seed data'lar otomatik olarak PUBLISHED durumunda oluşturulur
- **Satır 108:** `return event;` - Oluşturulan Event nesnesini döndürür
- **Satır 109:** `}` - createEvent metodunun kapanışı
- **Satır 110:** `}` - EventDataSeeder sınıfının kapanışı

#### 12.2.10 GlobalExceptionHandler.java

**Dosya Yolu:** `services/event-catalog-service/src/main/java/com/northstars/eventcatalog/exception/GlobalExceptionHandler.java`

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.eventcatalog.exception;` - Bu exception handler sınıfının exception paketi altında olduğunu belirtir
- **Satır 2:** Boş satır
- **Satır 3:** `import org.springframework.http.HttpStatus;` - HTTP durum kodları için HttpStatus enum'ını import eder
- **Satır 4:** `import org.springframework.http.ResponseEntity;` - HTTP response döndürmek için ResponseEntity'yi import eder
- **Satır 5:** `import org.springframework.validation.FieldError;` - Validasyon hatalarındaki alan bilgisi için FieldError'u import eder
- **Satır 6:** `import org.springframework.web.bind.MethodArgumentNotValidException;` - @Valid validasyon hatası exception'ını import eder
- **Satır 7:** `import org.springframework.web.bind.annotation.ExceptionHandler;` - Exception yakalama için @ExceptionHandler anotasyonunu import eder
- **Satır 8:** `import org.springframework.web.bind.annotation.RestControllerAdvice;` - Global exception handler için @RestControllerAdvice anotasyonunu import eder
- **Satır 9:** Boş satır
- **Satır 10:** `import java.util.HashMap;` - Hata mesajlarını tutmak için HashMap'i import eder
- **Satır 11:** `import java.util.Map;` - Map interface'ini import eder
- **Satır 12:** Boş satır
- **Satır 13:** `@RestControllerAdvice` - Bu sınıfın tüm REST controller'larda meydana gelen exception'ları yakalayan global handler olduğunu belirtir
- **Satır 14:** `public class GlobalExceptionHandler {` - GlobalExceptionHandler sınıfının başlangıcı
- **Satır 15:** Boş satır
- **Satır 16:** `// 1. VALIDATION HATALARINI YAKALA (Örn: Boş başlık, negatif fiyat)` - Validasyon hatası yakalama açıklaması
- **Satır 17:** `@ExceptionHandler(MethodArgumentNotValidException.class)` - @Valid ile yapılan validasyonlarda hata olursa bu metodu çalıştırır
- **Satır 18:** `public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {` - Validasyon hatası handler metodunun başlangıcı
- **Satır 19:** `Map<String, String> errors = new HashMap<>();` - Hataları tutacak boş Map oluşturur (alan adı -> hata mesajı)
- **Satır 20:** Boş satır
- **Satır 21:** `// Hata veren her alanı (field) ve mesajını listeye ekle` - Loop açıklaması
- **Satır 22:** `for (FieldError error : ex.getBindingResult().getFieldErrors()) {` - Tüm validasyon hatalarını döngü ile gezer
- **Satır 23:** `errors.put(error.getField(), error.getDefaultMessage());` - Her hatanın alan adını key, hata mesajını value olarak Map'e ekler
- **Satır 24:** `}` - for döngüsü kapanışı
- **Satır 25:** Boş satır
- **Satır 26:** `// Kullanıcıya 400 (Bad Request) koduyla temiz listeyi dön` - Response açıklaması
- **Satır 27:** `return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);` - HTTP 400 Bad Request ile hata Map'ini JSON olarak döndürür
- **Satır 28:** `}` - handleValidationErrors metodunun kapanışı
- **Satır 29:** Boş satır
- **Satır 30:** `// 2. BEKLENMEYEN HATALARI YAKALA (Örn: Veritabanı koptu, NullPointerException)` - Genel exception yakalama açıklaması
- **Satır 31:** `@ExceptionHandler(Exception.class)` - Tüm yakalanmamış exception'ları yakalar (catch-all handler)
- **Satır 32:** `public ResponseEntity<Map<String, String>> handleGeneralErrors(Exception ex) {` - Genel hata handler metodunun başlangıcı
- **Satır 33:** `Map<String, String> errorResponse = new HashMap<>();` - Hata response'u için boş Map oluşturur
- **Satır 34:** `errorResponse.put("error", "Beklenmeyen bir hata oluştu.");` - Kullanıcı dostu genel hata mesajı ekler
- **Satır 35:** `errorResponse.put("details", ex.getMessage());` - Exception'ın detay mesajını ekler (debugging için)
- **Satır 36:** Boş satır
- **Satır 37:** `// Kullanıcıya 500 (Internal Server Error) dön` - Response açıklaması
- **Satır 38:** `return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);` - HTTP 500 Internal Server Error ile hata bilgisini JSON olarak döndürür
- **Satır 39:** `}` - handleGeneralErrors metodunun kapanışı
- **Satır 40:** `}` - GlobalExceptionHandler sınıfının kapanışı

### 12.3 Booking Service - Satır Satır Açıklama

Booking Service, rezervasyon yönetimi ve Redis ile seat hold mekanizmasını içerir.

---

#### 12.3.1 BookingServiceApplication.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/BookingServiceApplication.java`

**Açıklama:** Booking Service'in Spring Boot uygulamasını başlatan ana sınıf. Feign client, async ve scheduling özellikleri aktif edilir.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking;` - Sınıfın bulunduğu Java paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import org.springframework.boot.SpringApplication;` - Spring Boot uygulamasını başlatan sınıfı import eder
- **Satır 4:** `import org.springframework.boot.autoconfigure.SpringBootApplication;` - Spring Boot otomatik konfigürasyon annotation'ını import eder
- **Satır 5:** `import org.springframework.cloud.openfeign.EnableFeignClients;` - Feign Client'ları aktif eden annotation'ı import eder
- **Satır 6:** `import org.springframework.scheduling.annotation.EnableAsync;` - Asenkron method çalıştırmayı aktif eden annotation'ı import eder
- **Satır 7:** `import org.springframework.scheduling.annotation.EnableScheduling;` - Scheduled task'ları aktif eden annotation'ı import eder
- **Satır 8:** Boş satır
- **Satır 9:** `@SpringBootApplication` - Bu sınıfın Spring Boot başlangıç noktası olduğunu işaretler (component scan, auto-configuration ve property loading'i aktif eder)
- **Satır 10:** `@EnableFeignClients` - Feign declarative HTTP client'larını aktif eder (EventCatalogServiceClient ve PaymentServiceClient için gerekli)
- **Satır 11:** `@EnableAsync` - @Async annotation'lı metodların asenkron çalışmasını sağlar
- **Satır 12:** `@EnableScheduling` - @Scheduled annotation'lı metodların belirli aralıklarla çalışmasını sağlar (ileride expired booking'leri temizlemek için kullanılabilir)
- **Satır 13:** `public class BookingServiceApplication {` - BookingServiceApplication sınıfının başlangıcı
- **Satır 14:** `public static void main(String[] args) {` - Java uygulamasının giriş noktası olan main metodu
- **Satır 15:** `SpringApplication.run(BookingServiceApplication.class, args);` - Spring Boot uygulamasını başlatır, embedded Tomcat'i başlatır ve Spring context'i yükler
- **Satır 16:** `}` - main metodunun kapanışı
- **Satır 17:** `}` - BookingServiceApplication sınıfının kapanışı
- **Satır 18:** Boş satır

---

#### 12.3.2 Booking.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/domain/Booking.java`

**Açıklama:** Rezervasyon entity sınıfı. PostgreSQL'deki "bookings" tablosuna karşılık gelir ve bir rezervasyonun tüm bilgilerini tutar (kullanıcı, event, durum, ödeme ID, zaman damgaları).

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.domain;` - Entity sınıflarının bulunduğu domain paketi
- **Satır 2:** Boş satır
- **Satır 3:** `import jakarta.persistence.*;` - JPA annotation'ları için gerekli import (Entity, Table, Id, Column, GeneratedValue vs.)
- **Satır 4:** `import java.time.LocalDateTime;` - Tarih/zaman bilgisi için LocalDateTime sınıfını import eder
- **Satır 5:** `import java.util.UUID;` - UUID (Universally Unique Identifier) sınıfını import eder, booking ID ve user ID için kullanılır
- **Satır 6:** Boş satır
- **Satır 7:** `@Entity` - Bu sınıfın bir JPA entity olduğunu, veritabanı tablosuna karşılık geldiğini belirtir
- **Satır 8:** `@Table(name = "bookings")` - Bu entity'nin veritabanında "bookings" adlı tabloya map edildiğini belirtir
- **Satır 9:** `public class Booking {` - Booking entity sınıfının başlangıcı
- **Satır 10:** Boş satır
- **Satır 11:** `@Id` - Bu field'ın primary key olduğunu belirtir
- **Satır 12:** `@GeneratedValue(strategy = GenerationType.UUID)` - ID'nin otomatik olarak UUID formatında generate edileceğini belirtir
- **Satır 13:** `private UUID id;` - Rezervasyonun benzersiz ID'si (primary key)
- **Satır 14:** Boş satır
- **Satır 15:** `@Column(name = "user_id", nullable = false)` - user_id kolonu, boş olamaz
- **Satır 16:** `private UUID userId;` - Rezervasyonu yapan kullanıcının ID'si
- **Satır 17:** Boş satır
- **Satır 18:** `@Column(name = "event_id", nullable = false, length = 64)` - event_id kolonu, boş olamaz, maksimum 64 karakter
- **Satır 19:** `private String eventId;` - Rezervasyonun yapıldığı event'in ID'si (Event Catalog Service'teki event'e referans)
- **Satır 20:** Boş satır
- **Satır 21:** `@Column(length = 32, nullable = false)` - status kolonu, maksimum 32 karakter, boş olamaz
- **Satır 22:** `private String status = "PENDING"; // PENDING, CONFIRMED, CANCELED, EXPIRED` - Rezervasyonun durumu, default olarak PENDING (beklemede)
- **Satır 23:** Boş satır
- **Satır 24:** `@Column(name = "payment_id")` - payment_id kolonu (opsiyonel, null olabilir)
- **Satır 25:** `private UUID paymentId;` - Bu rezervasyona ait ödeme ID'si (Payment Service'ten dönen ödeme kaydı)
- **Satır 26:** Boş satır
- **Satır 27:** `@Column(name = "created_at", nullable = false)` - created_at kolonu, boş olamaz
- **Satır 28:** `private LocalDateTime createdAt;` - Rezervasyonun oluşturulma zamanı
- **Satır 29:** Boş satır
- **Satır 30:** `@Column(name = "updated_at")` - updated_at kolonu (opsiyonel)
- **Satır 31:** `private LocalDateTime updatedAt;` - Rezervasyonun son güncellenme zamanı
- **Satır 32:** Boş satır
- **Satır 33:** `// Default constructor for JPA` - JPA'nın entity oluşturabilmesi için default constructor gerekli
- **Satır 34:** `public Booking() {` - Parametresiz constructor (JPA tarafından kullanılır)
- **Satır 35:** `this.createdAt = LocalDateTime.now();` - Nesne oluşturulduğunda createdAt'i şimdiki zamanla otomatik set eder
- **Satır 36:** `}` - Default constructor kapanışı
- **Satır 37:** Boş satır
- **Satır 38:** `// Constructor for creating new booking` - Yeni rezervasyon oluştururken kullanılan constructor
- **Satır 39:** `public Booking(UUID userId, String eventId) {` - userId ve eventId parametreli constructor
- **Satır 40:** `this.userId = userId;` - Kullanıcı ID'sini set eder
- **Satır 41:** `this.eventId = eventId;` - Event ID'sini set eder
- **Satır 42:** `this.status = "PENDING";` - Yeni rezervasyon her zaman PENDING durumunda başlar
- **Satır 43:** `this.createdAt = LocalDateTime.now();` - Oluşturulma zamanını şimdiki zaman olarak set eder
- **Satır 44:** `}` - Constructor kapanışı
- **Satır 45:** Boş satır
- **Satır 46:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 47:** `public UUID getId() {` - id getter metodu
- **Satır 48:** `return id;` - id değerini döndür
- **Satır 49:** `}` - getId metodunun kapanışı
- **Satır 50:** Boş satır
- **Satır 51:** `public void setId(UUID id) {` - id setter metodu
- **Satır 52:** `this.id = id;` - id değerini set et
- **Satır 53:** `}` - setId metodunun kapanışı
- **Satır 54:** Boş satır
- **Satır 55:** `public UUID getUserId() {` - userId getter metodu
- **Satır 56:** `return userId;` - userId değerini döndür
- **Satır 57:** `}` - getUserId metodunun kapanışı
- **Satır 58:** Boş satır
- **Satır 59:** `public void setUserId(UUID userId) {` - userId setter metodu
- **Satır 60:** `this.userId = userId;` - userId değerini set et
- **Satır 61:** `}` - setUserId metodunun kapanışı
- **Satır 62:** Boş satır
- **Satır 63:** `public String getEventId() {` - eventId getter metodu
- **Satır 64:** `return eventId;` - eventId değerini döndür
- **Satır 65:** `}` - getEventId metodunun kapanışı
- **Satır 66:** Boş satır
- **Satır 67:** `public void setEventId(String eventId) {` - eventId setter metodu
- **Satır 68:** `this.eventId = eventId;` - eventId değerini set et
- **Satır 69:** `}` - setEventId metodunun kapanışı
- **Satır 70:** Boş satır
- **Satır 71:** `public String getStatus() {` - status getter metodu
- **Satır 72:** `return status;` - status değerini döndür
- **Satır 73:** `}` - getStatus metodunun kapanışı
- **Satır 74:** Boş satır
- **Satır 75:** `public void setStatus(String status) {` - status setter metodu
- **Satır 76:** `this.status = status;` - status değerini set et
- **Satır 77:** `this.updatedAt = LocalDateTime.now();` - Status değiştiğinde updatedAt'i otomatik güncelle (audit trail için önemli)
- **Satır 78:** `}` - setStatus metodunun kapanışı
- **Satır 79:** Boş satır
- **Satır 80:** `public UUID getPaymentId() {` - paymentId getter metodu
- **Satır 81:** `return paymentId;` - paymentId değerini döndür
- **Satır 82:** `}` - getPaymentId metodunun kapanışı
- **Satır 83:** Boş satır
- **Satır 84:** `public void setPaymentId(UUID paymentId) {` - paymentId setter metodu
- **Satır 85:** `this.paymentId = paymentId;` - paymentId değerini set et
- **Satır 86:** `}` - setPaymentId metodunun kapanışı
- **Satır 87:** Boş satır
- **Satır 88:** `public LocalDateTime getCreatedAt() {` - createdAt getter metodu
- **Satır 89:** `return createdAt;` - createdAt değerini döndür
- **Satır 90:** `}` - getCreatedAt metodunun kapanışı
- **Satır 91:** Boş satır
- **Satır 92:** `public void setCreatedAt(LocalDateTime createdAt) {` - createdAt setter metodu
- **Satır 93:** `this.createdAt = createdAt;` - createdAt değerini set et
- **Satır 94:** `}` - setCreatedAt metodunun kapanışı
- **Satır 95:** Boş satır
- **Satır 96:** `public LocalDateTime getUpdatedAt() {` - updatedAt getter metodu
- **Satır 97:** `return updatedAt;` - updatedAt değerini döndür
- **Satır 98:** `}` - getUpdatedAt metodunun kapanışı
- **Satır 99:** Boş satır
- **Satır 100:** `public void setUpdatedAt(LocalDateTime updatedAt) {` - updatedAt setter metodu
- **Satır 101:** `this.updatedAt = updatedAt;` - updatedAt değerini set et
- **Satır 102:** `}` - setUpdatedAt metodunun kapanışı
- **Satır 103:** `}` - Booking sınıfının kapanışı
- **Satır 104:** Boş satır

---

#### 12.3.3 BookingRepository.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/repository/BookingRepository.java`

**Açıklama:** Booking entity'si için Spring Data JPA repository interface'i. Veritabanı sorgularını otomatik generate eder.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.repository;` - Repository interface'lerinin bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.booking.domain.Booking;` - Booking entity sınıfını import eder
- **Satır 4:** `import org.springframework.data.jpa.repository.JpaRepository;` - Spring Data JPA'nın temel repository interface'ini import eder
- **Satır 5:** `import org.springframework.stereotype.Repository;` - @Repository annotation'ını import eder
- **Satır 6:** Boş satır
- **Satır 7:** `import java.util.List;` - List collection'ını import eder
- **Satır 8:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 9:** Boş satır
- **Satır 10:** `@Repository` - Bu interface'in bir Spring repository bean'i olduğunu işaretler (exception translation için)
- **Satır 11:** `public interface BookingRepository extends JpaRepository<Booking, UUID> {` - BookingRepository interface'i, JpaRepository'den extend eder (Booking entity'si için, primary key tipi UUID)
- **Satır 12:** Boş satır
- **Satır 13:** `// Find all bookings for a user` - Bir kullanıcının tüm rezervasyonlarını bul
- **Satır 14:** `List<Booking> findByUserId(UUID userId);` - userId'ye göre tüm Booking'leri bulur (Spring Data JPA metod isminden sorguyu otomatik oluşturur: WHERE user_id = ?)
- **Satır 15:** Boş satır
- **Satır 16:** `// Find all bookings for an event` - Bir event için yapılan tüm rezervasyonları bul
- **Satır 17:** `List<Booking> findByEventId(String eventId);` - eventId'ye göre tüm Booking'leri bulur (WHERE event_id = ?)
- **Satır 18:** Boş satır
- **Satır 19:** `// Find all bookings by status` - Belirli bir statüdeki tüm rezervasyonları bul
- **Satır 20:** `List<Booking> findByStatus(String status);` - status'e göre tüm Booking'leri bulur (WHERE status = ?)
- **Satır 21:** Boş satır
- **Satır 22:** `// Find bookings for a user and event` - Bir kullanıcının belirli bir event için yaptığı rezervasyonları bul
- **Satır 23:** `List<Booking> findByUserIdAndEventId(UUID userId, String eventId);` - userId ve eventId'ye göre Booking'leri bulur (WHERE user_id = ? AND event_id = ?)
- **Satır 24:** Boş satır
- **Satır 25:** `// Check if a user already has a booking for an event` - Kullanıcının bir event için aktif rezervasyonu var mı kontrol et
- **Satır 26:** `boolean existsByUserIdAndEventIdAndStatusNot(UUID userId, String eventId, String status);` - Kullanıcının belirli bir event için, belirli bir status hariç rezervasyonu var mı kontrol eder (WHERE user_id = ? AND event_id = ? AND status != ?) - Duplicate booking kontrolü için kullanılır
- **Satır 27:** Boş satır
- **Satır 28:** `// Count confirmed bookings for an event (for capacity calculation)` - Bir event için onaylanmış rezervasyon sayısını say (kapasite hesabı için)
- **Satır 29:** `long countByEventIdAndStatus(String eventId, String status);` - eventId ve status'e göre Booking sayısını döndürür (SELECT COUNT(*) WHERE event_id = ? AND status = ?)
- **Satır 30:** `}` - BookingRepository interface'inin kapanışı
- **Satır 31:** Boş satır

---

#### 12.3.4 BookingService.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/service/BookingService.java`

**Açıklama:** Booking Service'in core business logic'i. Rezervasyon oluşturma, onaylama, iptal etme işlemlerini yönetir. Redis ile seat hold, Event Catalog Service ile kapasite kontrolü, Payment Service ile ödeme doğrulama yapar.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.service;` - Service sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.booking.client.EventCatalogServiceClient;` - Event Catalog Service ile iletişim kuran Feign client'ı import eder
- **Satır 4:** `import com.northstars.booking.client.PaymentServiceClient;` - Payment Service ile iletişim kuran Feign client'ı import eder
- **Satır 5:** `import com.northstars.booking.domain.Booking;` - Booking entity sınıfını import eder
- **Satır 6:** `import com.northstars.booking.dto.BookingRequest;` - Booking oluşturma request DTO'sunu import eder
- **Satır 7:** `import com.northstars.booking.dto.BookingResponse;` - Booking response DTO'sunu import eder
- **Satır 8:** `import com.northstars.booking.dto.EventResponse;` - Event Catalog Service'ten dönen event bilgisi DTO'sunu import eder
- **Satır 9:** `import com.northstars.booking.dto.PaymentCallbackRequest;` - Payment Service'ten gelen callback request DTO'sunu import eder
- **Satır 10:** `import com.northstars.booking.dto.PaymentResponse;` - Payment Service'ten dönen ödeme bilgisi DTO'sunu import eder
- **Satır 11:** `import com.northstars.booking.repository.BookingRepository;` - BookingRepository'yi import eder
- **Satır 12:** `import org.slf4j.Logger;` - SLF4J Logger interface'ini import eder (logging için)
- **Satır 13:** `import org.slf4j.LoggerFactory;` - Logger instance oluşturmak için LoggerFactory'yi import eder
- **Satır 14:** `import org.springframework.beans.factory.annotation.Value;` - application.properties'ten değer okumak için @Value annotation'ını import eder
- **Satır 15:** `import org.springframework.data.redis.core.StringRedisTemplate;` - Redis işlemleri için StringRedisTemplate'i import eder
- **Satır 16:** `import org.springframework.stereotype.Service;` - @Service annotation'ını import eder
- **Satır 17:** `import org.springframework.transaction.annotation.Transactional;` - Veritabanı transaction yönetimi için @Transactional annotation'ını import eder
- **Satır 18:** Boş satır
- **Satır 19:** `import java.time.Duration;` - Redis TTL için Duration sınıfını import eder
- **Satır 20:** `import java.util.List;` - List collection'ını import eder
- **Satır 21:** `import java.util.Optional;` - Optional wrapper sınıfını import eder (null-safe return için)
- **Satır 22:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 23:** `import java.util.stream.Collectors;` - Stream API'si için Collectors utility'sini import eder
- **Satır 24:** Boş satır
- **Satır 25:** `@Service` - Bu sınıfın Spring service bean'i olduğunu işaretler
- **Satır 26:** `public class BookingService {` - BookingService sınıfının başlangıcı
- **Satır 27:** Boş satır
- **Satır 28:** `private static final Logger logger = LoggerFactory.getLogger(BookingService.class);` - Bu sınıf için SLF4J logger instance'ı oluşturur
- **Satır 29:** `private static final String HOLD_KEY_PREFIX = "hold:";` - Redis'te seat hold key'leri için prefix (örnek: hold:evt-001:user-uuid)
- **Satır 30:** Boş satır
- **Satır 31:** `@Value("${booking.seat-hold-ttl-minutes:10}")` - application.properties'ten booking.seat-hold-ttl-minutes değerini okur, yoksa default 10 kullanır
- **Satır 32:** `private int seatHoldTtlMinutes;` - Seat hold'un kaç dakika geçerli olacağı (TTL - Time To Live)
- **Satır 33:** Boş satır
- **Satır 34:** `@Value("${booking.capacity-check-enabled:true}")` - application.properties'ten kapasite kontrolünün açık olup olmadığını okur, yoksa default true
- **Satır 35:** `private boolean capacityCheckEnabled;` - Kapasite kontrolünün aktif olup olmadığı (test/geliştirme için kapatılabilir)
- **Satır 36:** Boş satır
- **Satır 37:** `private final BookingRepository bookingRepository;` - Veritabanı işlemleri için BookingRepository dependency'si
- **Satır 38:** `private final EventCatalogServiceClient eventCatalogClient;` - Event Catalog Service ile HTTP iletişimi için Feign client
- **Satır 39:** `private final PaymentServiceClient paymentServiceClient;` - Payment Service ile HTTP iletişimi için Feign client
- **Satır 40:** `private final StringRedisTemplate redisTemplate;` - Redis işlemleri için Spring template
- **Satır 41:** Boş satır
- **Satır 42:** `public BookingService(BookingRepository bookingRepository,` - Constructor dependency injection başlangıcı
- **Satır 43:** `EventCatalogServiceClient eventCatalogClient,` - EventCatalogServiceClient dependency'si
- **Satır 44:** `PaymentServiceClient paymentServiceClient,` - PaymentServiceClient dependency'si
- **Satır 45:** `StringRedisTemplate redisTemplate) {` - StringRedisTemplate dependency'si
- **Satır 46:** `this.bookingRepository = bookingRepository;` - bookingRepository'yi instance variable'a ata
- **Satır 47:** `this.eventCatalogClient = eventCatalogClient;` - eventCatalogClient'ı instance variable'a ata
- **Satır 48:** `this.paymentServiceClient = paymentServiceClient;` - paymentServiceClient'ı instance variable'a ata
- **Satır 49:** `this.redisTemplate = redisTemplate;` - redisTemplate'i instance variable'a ata
- **Satır 50:** `}` - Constructor kapanışı
- **Satır 51:** Boş satır
- **Satır 52:** `/**` - JavaDoc başlangıcı
- **Satır 53:** `* Create a new booking` - Yeni rezervasyon oluştur
- **Satır 54:** `* Validates event, creates seat hold in Redis, saves booking as PENDING` - Event'i validate eder, Redis'te seat hold oluşturur, booking'i PENDING olarak kaydeder
- **Satır 55:** `*/` - JavaDoc kapanışı
- **Satır 56:** `@Transactional` - Bu metodu transaction içinde çalıştır (hata olursa tüm database işlemleri rollback edilir)
- **Satır 57:** `public BookingResponse createBooking(BookingRequest request) {` - Yeni booking oluşturma metodu, BookingRequest alır, BookingResponse döndürür
- **Satır 58:** `logger.info("Creating booking for event: {}, user: {}", request.getEventId(), request.getUserId());` - Booking oluşturma işlemini log'a yaz
- **Satır 59:** Boş satır
- **Satır 60:** `if (request.getUserId() == null || request.getEventId() == null || request.getEventId().isBlank()) {` - Zorunlu alanların (userId ve eventId) dolu olup olmadığını kontrol et
- **Satır 61:** `throw new IllegalArgumentException("userId and eventId must be provided");` - Eksik alan varsa exception fırlat
- **Satır 62:** `}` - Validation if bloğu kapanışı
- **Satır 63:** Boş satır
- **Satır 64:** `// Validate event exists and is PUBLISHED` - Event'in var olup olmadığını ve PUBLISHED durumunda olup olmadığını kontrol et
- **Satır 65:** `EventResponse event;` - Event bilgisini tutacak değişken
- **Satır 66:** `try {` - Try bloğu başlangıcı (Event Catalog Service çağrısı başarısız olabilir)
- **Satır 67:** `event = eventCatalogClient.getEventById(request.getEventId());` - Feign client ile Event Catalog Service'ten event bilgisini al
- **Satır 68:** `if (!"PUBLISHED".equals(event.getStatus())) {` - Event'in status'ü PUBLISHED mı kontrol et
- **Satır 69:** `throw new IllegalStateException("Event is not published");` - Event PUBLISHED değilse exception fırlat
- **Satır 70:** `}` - Status kontrolü if bloğu kapanışı
- **Satır 71:** `if (event.getCapacity() <= 0) {` - Event'in kapasitesi sıfır veya negatif mi kontrol et
- **Satır 72:** `throw new IllegalStateException("Event is at full capacity");` - Kapasite yoksa exception fırlat
- **Satır 73:** `}` - Kapasite kontrolü if bloğu kapanışı
- **Satır 74:** `} catch (Exception e) {` - Event Catalog Service çağrısı veya validation hatalarını yakala
- **Satır 75:** `logger.error("Failed to validate event: {}", e.getMessage());` - Hata mesajını log'a yaz
- **Satır 76:** `throw new IllegalArgumentException("Invalid event or event not available");` - Kullanıcıya anlaşılır hata mesajı ile exception fırlat
- **Satır 77:** `}` - Try-catch bloğu kapanışı
- **Satır 78:** Boş satır
- **Satır 79:** `// Prevent duplicate active bookings for the same user and event` - Aynı kullanıcının aynı event için birden fazla aktif booking'i olmasını engelle
- **Satır 80:** `boolean alreadyBooked = bookingRepository.existsByUserIdAndEventIdAndStatusNot(` - Kullanıcının bu event için CANCELED olmayan bir booking'i var mı kontrol et
- **Satır 81:** `request.getUserId(),` - Kullanıcı ID'si parametresi
- **Satır 82:** `request.getEventId(),` - Event ID'si parametresi
- **Satır 83:** `"CANCELED"` - CANCELED status'ü hariç tut (iptal edilmiş booking varsa tekrar rezervasyon yapılabilir)
- **Satır 84:** `);` - Repository metod çağrısının kapanışı
- **Satır 85:** `if (alreadyBooked) {` - Kullanıcının aktif booking'i varsa
- **Satır 86:** `throw new IllegalStateException("User already has an active booking for this event");` - Duplicate booking hatası fırlat
- **Satır 87:** `}` - Duplicate kontrolü if bloğu kapanışı
- **Satır 88:** Boş satır
- **Satır 89:** `// Optional capacity check based on existing confirmed bookings` - Mevcut onaylanmış booking'lere göre opsiyonel kapasite kontrolü
- **Satır 90:** `if (capacityCheckEnabled) {` - Kapasite kontrolü aktifse
- **Satır 91:** `long confirmedCount = bookingRepository.countByEventIdAndStatus(request.getEventId(), "CONFIRMED");` - Bu event için CONFIRMED durumundaki booking sayısını say
- **Satır 92:** `if (confirmedCount >= event.getCapacity()) {` - Onaylanmış booking sayısı event kapasitesine eşit veya büyükse
- **Satır 93:** `throw new IllegalStateException("Event capacity reached");` - Kapasite dolu hatası fırlat
- **Satır 94:** `}` - Kapasite karşılaştırması if bloğu kapanışı
- **Satır 95:** `}` - Capacity check if bloğu kapanışı
- **Satır 96:** Boş satır
- **Satır 97:** `// Create seat hold in Redis` - Redis'te geçici seat hold (koltuk tutma) oluştur
- **Satır 98:** `String holdKey = HOLD_KEY_PREFIX + request.getEventId() + ":" + request.getUserId();` - Redis key'i oluştur (örnek: hold:evt-001:user-uuid)
- **Satır 99:** `try {` - Redis işlemi try bloğu (Redis erişilemezse uygulama çalışmaya devam edebilmeli)
- **Satır 100:** `redisTemplate.opsForValue().set(holdKey, "1", Duration.ofMinutes(seatHoldTtlMinutes));` - Redis'e key-value çiftini TTL (expire süresi) ile birlikte yaz (10 dakika sonra otomatik silinir)
- **Satır 101:** `logger.info("Created seat hold: {}", holdKey);` - Seat hold oluşturulduğunu log'a yaz
- **Satır 102:** `} catch (Exception e) {` - Redis hatalarını yakala
- **Satır 103:** `logger.warn("Failed to create Redis seat hold: {}", e.getMessage());` - Redis hatası oluştuğunda warning log'u yaz
- **Satır 104:** `// Continue without Redis for demo purposes` - Demo amaçlı Redis olmadan devam et (production'da farklı strateji kullanılmalı)
- **Satır 105:** `}` - Redis try-catch bloğu kapanışı
- **Satır 106:** Boş satır
- **Satır 107:** `// Create booking` - Booking entity'si oluştur
- **Satır 108:** `Booking booking = new Booking(request.getUserId(), request.getEventId());` - Yeni Booking instance'ı oluştur (status otomatik PENDING olur)
- **Satır 109:** `Booking savedBooking = bookingRepository.save(booking);` - Booking'i PostgreSQL'e kaydet ve kaydedilen entity'yi al (ID otomatik generate edilir)
- **Satır 110:** Boş satır
- **Satır 111:** `logger.info("Booking created: {}", savedBooking.getId());` - Booking başarıyla oluşturulduğunu log'a yaz
- **Satır 112:** `return toResponse(savedBooking);` - Booking entity'sini BookingResponse DTO'suna çevir ve döndür
- **Satır 113:** `}` - createBooking metodunun kapanışı
- **Satır 114:** Boş satır
- **Satır 115:** `/**` - JavaDoc başlangıcı
- **Satır 116:** `* Get booking by ID` - ID'ye göre booking getir
- **Satır 117:** `*/` - JavaDoc kapanışı
- **Satır 118:** `public Optional<BookingResponse> getBookingById(UUID bookingId) {` - Booking ID'si ile booking getir, Optional döndür (bulunamazsa empty)
- **Satır 119:** `return bookingRepository.findById(bookingId)` - Repository'den booking'i bul
- **Satır 120:** `.map(this::toResponse);` - Bulunan Booking entity'sini BookingResponse'a map et (Java 8 Stream API)
- **Satır 121:** `}` - getBookingById metodunun kapanışı
- **Satır 122:** Boş satır
- **Satır 123:** `/**` - JavaDoc başlangıcı
- **Satır 124:** `* Get all bookings for a user` - Bir kullanıcının tüm booking'lerini getir
- **Satır 125:** `*/` - JavaDoc kapanışı
- **Satır 126:** `public List<BookingResponse> getBookingsByUserId(UUID userId) {` - Kullanıcı ID'sine göre tüm booking'leri getir
- **Satır 127:** `return bookingRepository.findByUserId(userId)` - Repository'den kullanıcının tüm booking'lerini bul
- **Satır 128:** `.stream()` - List'i Stream'e çevir
- **Satır 129:** `.map(this::toResponse)` - Her Booking entity'sini BookingResponse'a map et
- **Satır 130:** `.collect(Collectors.toList());` - Stream'i tekrar List'e çevir
- **Satır 131:** `}` - getBookingsByUserId metodunun kapanışı
- **Satır 132:** Boş satır
- **Satır 133:** `/**` - JavaDoc başlangıcı
- **Satır 134:** `* Confirm booking after successful payment` - Başarılı ödeme sonrası booking'i onayla
- **Satır 135:** `*/` - JavaDoc kapanışı
- **Satır 136:** `@Transactional` - Bu metodu transaction içinde çalıştır
- **Satır 137:** `public Optional<BookingResponse> confirmBooking(UUID bookingId) {` - Booking onaylama metodu, Optional<BookingResponse> döndürür
- **Satır 138:** `logger.info("Confirming booking: {}", bookingId);` - Booking onaylama işlemini log'a yaz
- **Satır 139:** Boş satır
- **Satır 140:** `return bookingRepository.findById(bookingId)` - Booking'i ID'ye göre bul
- **Satır 141:** `.filter(booking -> "PENDING".equals(booking.getStatus()))` - Sadece PENDING durumundaki booking'leri filtrele (CONFIRMED veya CANCELED olanlar tekrar onaylanamaz)
- **Satır 142:** `.map(booking -> {` - PENDING booking varsa, onaylama işlemlerini yap (lambda fonksiyon başlangıcı)
- **Satır 143:** `// Verify payment (if payment ID is set)` - Ödeme ID'si varsa ödemeyi doğrula
- **Satır 144:** `if (booking.getPaymentId() != null) {` - Booking'e ödeme ID'si atanmışsa
- **Satır 145:** `try {` - Payment Service çağrısı try bloğu
- **Satır 146:** `PaymentResponse payment = paymentServiceClient.getPaymentById(booking.getPaymentId());` - Feign client ile Payment Service'ten ödeme bilgisini al
- **Satır 147:** `if (!"SUCCEEDED".equals(payment.getStatus())) {` - Ödeme durumu SUCCEEDED değilse
- **Satır 148:** `throw new IllegalStateException("Payment not successful");` - Ödeme başarısız exception'ı fırlat
- **Satır 149:** `}` - Payment status kontrolü if bloğu kapanışı
- **Satır 150:** `} catch (Exception e) {` - Payment Service hata yakalama
- **Satır 151:** `logger.error("Failed to verify payment: {}", e.getMessage());` - Ödeme doğrulama hatasını log'a yaz
- **Satır 152:** `throw new IllegalStateException("Cannot confirm booking without successful payment");` - Ödeme doğrulanamadığında exception fırlat
- **Satır 153:** `}` - Payment verification try-catch bloğu kapanışı
- **Satır 154:** `}` - Payment ID kontrolü if bloğu kapanışı
- **Satır 155:** Boş satır
- **Satır 156:** `// Decrement event capacity` - Event kapasitesini 1 azalt
- **Satır 157:** `try {` - Event Catalog Service çağrısı try bloğu
- **Satır 158:** `eventCatalogClient.decrementCapacity(booking.getEventId());` - Feign client ile Event Catalog Service'e kapasite azaltma isteği gönder
- **Satır 159:** `} catch (Exception e) {` - Event Catalog Service hatası yakalama
- **Satır 160:** `logger.error("Failed to decrement capacity: {}", e.getMessage());` - Kapasite azaltma hatasını log'a yaz
- **Satır 161:** `// Continue for demo purposes` - Demo amaçlı hata olsa da devam et (production'da farklı strateji kullanılmalı, compensating transaction gerekebilir)
- **Satır 162:** `}` - Capacity decrement try-catch bloğu kapanışı
- **Satır 163:** Boş satır
- **Satır 164:** `// Release seat hold from Redis` - Redis'teki seat hold'u sil
- **Satır 165:** `String holdKey = HOLD_KEY_PREFIX + booking.getEventId() + ":" + booking.getUserId();` - Redis key'ini oluştur
- **Satır 166:** `try {` - Redis işlemi try bloğu
- **Satır 167:** `redisTemplate.delete(holdKey);` - Redis'ten key'i sil (artık seat hold gerekmez, booking onaylandı)
- **Satır 168:** `logger.info("Released seat hold: {}", holdKey);` - Seat hold silindiğini log'a yaz
- **Satır 169:** `} catch (Exception e) {` - Redis hatası yakalama
- **Satır 170:** `logger.warn("Failed to release Redis seat hold: {}", e.getMessage());` - Redis hatası oluştuğunda warning log'u yaz
- **Satır 171:** `}` - Redis try-catch bloğu kapanışı
- **Satır 172:** Boş satır
- **Satır 173:** `// Update booking status` - Booking durumunu güncelle
- **Satır 174:** `booking.setStatus("CONFIRMED");` - Status'ü CONFIRMED yap (setStatus metodu otomatik updatedAt'i günceller)
- **Satır 175:** `Booking savedBooking = bookingRepository.save(booking);` - Güncellenmiş booking'i veritabanına kaydet
- **Satır 176:** Boş satır
- **Satır 177:** `logger.info("Booking confirmed: {}", bookingId);` - Booking başarıyla onaylandığını log'a yaz
- **Satır 178:** `return toResponse(savedBooking);` - Booking entity'sini BookingResponse'a çevir ve döndür
- **Satır 179:** `});` - map lambda fonksiyonunun kapanışı
- **Satır 180:** `}` - confirmBooking metodunun kapanışı
- **Satır 181:** Boş satır
- **Satır 182:** `/**` - JavaDoc başlangıcı
- **Satır 183:** `* Cancel booking` - Booking'i iptal et
- **Satır 184:** `*/` - JavaDoc kapanışı
- **Satır 185:** `@Transactional` - Bu metodu transaction içinde çalıştır
- **Satır 186:** `public Optional<BookingResponse> cancelBooking(UUID bookingId) {` - Booking iptal etme metodu, Optional<BookingResponse> döndürür
- **Satır 187:** `logger.info("Canceling booking: {}", bookingId);` - Booking iptal işlemini log'a yaz
- **Satır 188:** Boş satır
- **Satır 189:** `return bookingRepository.findById(bookingId)` - Booking'i ID'ye göre bul
- **Satır 190:** `.filter(booking -> !"CANCELED".equals(booking.getStatus()))` - Sadece CANCELED olmayan booking'leri filtrele (zaten iptal edilmiş booking tekrar iptal edilemez)
- **Satır 191:** `.map(booking -> {` - Iptal edilebilir booking varsa, iptal işlemlerini yap (lambda fonksiyon başlangıcı)
- **Satır 192:** `// If confirmed, increment event capacity` - Booking CONFIRMED durumdaysa, event kapasitesini geri ver
- **Satır 193:** `if ("CONFIRMED".equals(booking.getStatus())) {` - Booking onaylanmış durumdaysa
- **Satır 194:** `try {` - Event Catalog Service çağrısı try bloğu
- **Satır 195:** `eventCatalogClient.incrementCapacity(booking.getEventId());` - Feign client ile Event Catalog Service'e kapasite artırma isteği gönder (iptal edilen seat tekrar kullanıma açılır)
- **Satır 196:** `} catch (Exception e) {` - Event Catalog Service hatası yakalama
- **Satır 197:** `logger.error("Failed to increment capacity: {}", e.getMessage());` - Kapasite artırma hatasını log'a yaz
- **Satır 198:** `}` - Capacity increment try-catch bloğu kapanışı
- **Satır 199:** `}` - CONFIRMED kontrolü if bloğu kapanışı
- **Satır 200:** Boş satır
- **Satır 201:** `// Release seat hold from Redis` - Redis'teki seat hold'u sil
- **Satır 202:** `String holdKey = HOLD_KEY_PREFIX + booking.getEventId() + ":" + booking.getUserId();` - Redis key'ini oluştur
- **Satır 203:** `try {` - Redis işlemi try bloğu
- **Satır 204:** `redisTemplate.delete(holdKey);` - Redis'ten key'i sil (iptal edildiği için seat hold gerekmez)
- **Satır 205:** `} catch (Exception e) {` - Redis hatası yakalama
- **Satır 206:** `logger.warn("Failed to release Redis seat hold: {}", e.getMessage());` - Redis hatası oluştuğunda warning log'u yaz
- **Satır 207:** `}` - Redis try-catch bloğu kapanışı
- **Satır 208:** Boş satır
- **Satır 209:** `// Update booking status` - Booking durumunu güncelle
- **Satır 210:** `booking.setStatus("CANCELED");` - Status'ü CANCELED yap
- **Satır 211:** `Booking savedBooking = bookingRepository.save(booking);` - Güncellenmiş booking'i veritabanına kaydet
- **Satır 212:** Boş satır
- **Satır 213:** `logger.info("Booking canceled: {}", bookingId);` - Booking başarıyla iptal edildiğini log'a yaz
- **Satır 214:** `return toResponse(savedBooking);` - Booking entity'sini BookingResponse'a çevir ve döndür
- **Satır 215:** `});` - map lambda fonksiyonunun kapanışı
- **Satır 216:** `}` - cancelBooking metodunun kapanışı
- **Satır 217:** Boş satır
- **Satır 218:** `/**` - JavaDoc başlangıcı
- **Satır 219:** `* Handle payment callback from Payment Service` - Payment Service'ten gelen payment callback'ini işle
- **Satır 220:** `* Called asynchronously when payment is processed` - Ödeme işlendiğinde asenkron olarak çağrılır
- **Satır 221:** `*/` - JavaDoc kapanışı
- **Satır 222:** `@Transactional` - Bu metodu transaction içinde çalıştır
- **Satır 223:** `public void handlePaymentCallback(UUID bookingId, PaymentCallbackRequest callback) {` - Payment callback handler metodu, void döndürür (asenkron notification)
- **Satır 224:** `logger.info("Handling payment callback for booking: {}, status: {}", bookingId, callback.getStatus());` - Callback işlemini log'a yaz
- **Satır 225:** Boş satır
- **Satır 226:** `bookingRepository.findById(bookingId)` - Booking'i ID'ye göre bul
- **Satır 227:** `.filter(booking -> "PENDING".equals(booking.getStatus()))` - Sadece PENDING durumundaki booking'leri filtrele
- **Satır 228:** `.ifPresent(booking -> {` - PENDING booking varsa, callback işlemlerini yap (ifPresent ile Optional handling)
- **Satır 229:** `booking.setPaymentId(callback.getPaymentId());` - Payment Service'ten gelen payment ID'sini booking'e ata
- **Satır 230:** Boş satır
- **Satır 231:** `if ("SUCCEEDED".equals(callback.getStatus())) {` - Ödeme başarılı ise
- **Satır 232:** `// Auto-confirm on successful payment` - Başarılı ödeme sonrası otomatik onay
- **Satır 233:** `booking.setStatus("CONFIRMED");` - Status'ü CONFIRMED yap
- **Satır 234:** Boş satır
- **Satır 235:** `// Decrement event capacity` - Event kapasitesini 1 azalt
- **Satır 236:** `try {` - Event Catalog Service çağrısı try bloğu
- **Satır 237:** `eventCatalogClient.decrementCapacity(booking.getEventId());` - Feign client ile kapasite azaltma isteği gönder
- **Satır 238:** `} catch (Exception e) {` - Event Catalog Service hatası yakalama
- **Satır 239:** `logger.error("Failed to decrement capacity: {}", e.getMessage());` - Hata log'u
- **Satır 240:** `}` - Try-catch bloğu kapanışı
- **Satır 241:** Boş satır
- **Satır 242:** `// Release seat hold` - Seat hold'u sil
- **Satır 243:** `String holdKey = HOLD_KEY_PREFIX + booking.getEventId() + ":" + booking.getUserId();` - Redis key'ini oluştur
- **Satır 244:** `try {` - Redis işlemi try bloğu
- **Satır 245:** `redisTemplate.delete(holdKey);` - Redis'ten key'i sil
- **Satır 246:** `} catch (Exception e) {` - Redis hatası yakalama
- **Satır 247:** `logger.warn("Failed to release Redis seat hold: {}", e.getMessage());` - Warning log'u
- **Satır 248:** `}` - Redis try-catch bloğu kapanışı
- **Satır 249:** Boş satır
- **Satır 250:** `logger.info("Booking auto-confirmed after payment: {}", bookingId);` - Otomatik onay başarılı log'u
- **Satır 251:** `}` - SUCCEEDED kontrolü if bloğu kapanışı
- **Satır 252:** Boş satır
- **Satır 253:** `bookingRepository.save(booking);` - Güncellenmiş booking'i veritabanına kaydet
- **Satır 254:** `});` - ifPresent lambda fonksiyonunun kapanışı
- **Satır 255:** `}` - handlePaymentCallback metodunun kapanışı
- **Satır 256:** Boş satır
- **Satır 257:** `/**` - JavaDoc başlangıcı
- **Satır 258:** `* Convert Booking entity to BookingResponse DTO` - Booking entity'sini BookingResponse DTO'suna çevir
- **Satır 259:** `*/` - JavaDoc kapanışı
- **Satır 260:** `private BookingResponse toResponse(Booking booking) {` - Entity'den DTO'ya dönüşüm metodu (private helper metod)
- **Satır 261:** `return new BookingResponse(` - Yeni BookingResponse instance'ı oluştur
- **Satır 262:** `booking.getId(),` - Booking ID'sini aktar
- **Satır 263:** `booking.getUserId(),` - User ID'sini aktar
- **Satır 264:** `booking.getEventId(),` - Event ID'sini aktar
- **Satır 265:** `booking.getStatus(),` - Status'ü aktar
- **Satır 266:** `booking.getPaymentId(),` - Payment ID'sini aktar
- **Satır 267:** `booking.getCreatedAt()` - Created at timestamp'ini aktar
- **Satır 268:** `);` - Constructor çağrısının kapanışı
- **Satır 269:** `}` - toResponse metodunun kapanışı
- **Satır 270:** `}` - BookingService sınıfının kapanışı
- **Satır 271:** Boş satır

---

#### 12.3.5 BookingController.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/web/BookingController.java`

**Açıklama:** Booking Service'in REST API controller'ı. HTTP endpoint'lerini tanımlar, request/response işlemlerini yönetir ve BookingService'e delegate eder.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.web;` - Web/controller sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.booking.dto.BookingRequest;` - BookingRequest DTO'sunu import eder
- **Satır 4:** `import com.northstars.booking.dto.BookingResponse;` - BookingResponse DTO'sunu import eder
- **Satır 5:** `import com.northstars.booking.dto.PaymentCallbackRequest;` - PaymentCallbackRequest DTO'sunu import eder
- **Satır 6:** `import com.northstars.booking.service.BookingService;` - BookingService business logic sınıfını import eder
- **Satır 7:** `import jakarta.validation.Valid;` - @Valid annotation'ını import eder (Bean Validation için)
- **Satır 8:** `import org.springframework.http.ResponseEntity;` - HTTP response wrapper'ını import eder
- **Satır 9:** `import org.springframework.web.bind.annotation.*;` - Spring MVC annotation'larını import eder (RestController, GetMapping, PostMapping, RequestBody, PathVariable vs.)
- **Satır 10:** Boş satır
- **Satır 11:** `import java.util.List;` - List collection'ını import eder
- **Satır 12:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 13:** Boş satır
- **Satır 14:** `@RestController` - Bu sınıfın REST controller olduğunu işaretler (@Controller + @ResponseBody birleşimi)
- **Satır 15:** `@RequestMapping("/bookings")` - Bu controller'daki tüm endpoint'lerin base path'i /bookings
- **Satır 16:** `public class BookingController {` - BookingController sınıfının başlangıcı
- **Satır 17:** Boş satır
- **Satır 18:** `private final BookingService bookingService;` - Business logic için BookingService dependency'si
- **Satır 19:** Boş satır
- **Satır 20:** `public BookingController(BookingService bookingService) {` - Constructor dependency injection
- **Satır 21:** `this.bookingService = bookingService;` - bookingService'i instance variable'a ata
- **Satır 22:** `}` - Constructor kapanışı
- **Satır 23:** Boş satır
- **Satır 24:** `// =========================================================` - Section separator comment
- **Satır 25:** `// Health Check Endpoint` - Health check endpoint açıklaması
- **Satır 26:** `// =========================================================` - Section separator comment
- **Satır 27:** `@GetMapping("/ping")` - GET /bookings/ping endpoint'i
- **Satır 28:** `public ResponseEntity<String> ping() {` - Health check metodu, String döndürür
- **Satır 29:** `return ResponseEntity.ok("booking-ok");` - HTTP 200 OK ile "booking-ok" mesajı döndür (Gateway ve Eureka için health check)
- **Satır 30:** `}` - ping metodunun kapanışı
- **Satır 31:** Boş satır
- **Satır 32:** `// =========================================================` - Section separator comment
- **Satır 33:** `// Booking Endpoints (per System Design Draft Section 6.3)` - Booking endpoint'leri açıklaması (Sistem Tasarım Dokümanı bölüm 6.3'e göre)
- **Satır 34:** `// =========================================================` - Section separator comment
- **Satır 35:** Boş satır
- **Satır 36:** `/**` - JavaDoc başlangıcı
- **Satır 37:** `* Create a new booking` - Yeni booking oluştur
- **Satır 38:** `* POST /bookings` - HTTP metod ve path
- **Satır 39:** `* Request: { "eventId": "evt-001", "userId": "uuid" }` - Request body örneği
- **Satır 40:** `* Response 201: booking details with status PENDING` - Response açıklaması
- **Satır 41:** `*/` - JavaDoc kapanışı
- **Satır 42:** `@PostMapping` - POST /bookings endpoint'i (base path /bookings'e eklenir)
- **Satır 43:** `public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {` - Booking oluşturma metodu, @Valid ile request validation, @RequestBody ile JSON'dan BookingRequest'e dönüşüm
- **Satır 44:** `try {` - Try bloğu başlangıcı (business logic exception'larını yakalamak için)
- **Satır 45:** `BookingResponse response = bookingService.createBooking(request);` - BookingService'e delegate et, BookingResponse al
- **Satır 46:** `return ResponseEntity.status(201).body(response);` - HTTP 201 Created ile booking bilgisini döndür
- **Satır 47:** `} catch (IllegalArgumentException | IllegalStateException e) {` - Validation veya business logic hatalarını yakala
- **Satır 48:** `return ResponseEntity.badRequest().body(null);` - HTTP 400 Bad Request döndür (hata detayları production'da body'de olmalı)
- **Satır 49:** `}` - Try-catch bloğu kapanışı
- **Satır 50:** `}` - createBooking metodunun kapanışı
- **Satır 51:** Boş satır
- **Satır 52:** `/**` - JavaDoc başlangıcı
- **Satır 53:** `* Get booking by ID` - ID'ye göre booking getir
- **Satır 54:** `* GET /bookings/{id}` - HTTP metod ve path
- **Satır 55:** `*/` - JavaDoc kapanışı
- **Satır 56:** `@GetMapping("/{id}")` - GET /bookings/{id} endpoint'i, {id} path variable
- **Satır 57:** `public ResponseEntity<BookingResponse> getBookingById(@PathVariable UUID id) {` - Booking getirme metodu, @PathVariable ile URL'den id'yi al
- **Satır 58:** `return bookingService.getBookingById(id)` - BookingService'ten booking'i getir (Optional döner)
- **Satır 59:** `.map(ResponseEntity::ok)` - Optional içinde booking varsa, HTTP 200 OK ile wrap et
- **Satır 60:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Optional boşsa, HTTP 404 Not Found döndür
- **Satır 61:** `}` - getBookingById metodunun kapanışı
- **Satır 62:** Boş satır
- **Satır 63:** `/**` - JavaDoc başlangıcı
- **Satır 64:** `* Get bookings for a user` - Bir kullanıcının booking'lerini getir
- **Satır 65:** `* GET /bookings?userId=...` - HTTP metod ve query parameter örneği
- **Satır 66:** `*/` - JavaDoc kapanışı
- **Satır 67:** `@GetMapping` - GET /bookings endpoint'i (query parameter ile)
- **Satır 68:** `public ResponseEntity<List<BookingResponse>> getBookingsByUser(@RequestParam UUID userId) {` - Kullanıcı booking'lerini getirme metodu, @RequestParam ile query parameter'dan userId'yi al
- **Satır 69:** `List<BookingResponse> bookings = bookingService.getBookingsByUserId(userId);` - BookingService'ten kullanıcının tüm booking'lerini getir
- **Satır 70:** `return ResponseEntity.ok(bookings);` - HTTP 200 OK ile booking listesini döndür
- **Satır 71:** `}` - getBookingsByUser metodunun kapanışı
- **Satır 72:** Boş satır
- **Satır 73:** `/**` - JavaDoc başlangıcı
- **Satır 74:** `* Confirm booking after payment` - Ödeme sonrası booking'i onayla
- **Satır 75:** `* POST /bookings/{id}/confirm` - HTTP metod ve path
- **Satır 76:** `*/` - JavaDoc kapanışı
- **Satır 77:** `@PostMapping("/{id}/confirm")` - POST /bookings/{id}/confirm endpoint'i
- **Satır 78:** `public ResponseEntity<BookingResponse> confirmBooking(@PathVariable UUID id) {` - Booking onaylama metodu, @PathVariable ile URL'den id'yi al
- **Satır 79:** `return bookingService.confirmBooking(id)` - BookingService'ten booking onaylama işlemi (Optional döner)
- **Satır 80:** `.map(ResponseEntity::ok)` - Onaylama başarılıysa, HTTP 200 OK ile güncellenmiş booking'i döndür
- **Satır 81:** `.orElseGet(() -> ResponseEntity.badRequest().build());` - Onaylama başarısızsa (booking bulunamadı veya PENDING değil), HTTP 400 Bad Request döndür
- **Satır 82:** `}` - confirmBooking metodunun kapanışı
- **Satır 83:** Boş satır
- **Satır 84:** `/**` - JavaDoc başlangıcı
- **Satır 85:** `* Cancel booking` - Booking'i iptal et
- **Satır 86:** `* POST /bookings/{id}/cancel` - HTTP metod ve path
- **Satır 87:** `*/` - JavaDoc kapanışı
- **Satır 88:** `@PostMapping("/{id}/cancel")` - POST /bookings/{id}/cancel endpoint'i
- **Satır 89:** `public ResponseEntity<BookingResponse> cancelBooking(@PathVariable UUID id) {` - Booking iptal etme metodu, @PathVariable ile URL'den id'yi al
- **Satır 90:** `return bookingService.cancelBooking(id)` - BookingService'ten booking iptal işlemi (Optional döner)
- **Satır 91:** `.map(ResponseEntity::ok)` - Iptal başarılıysa, HTTP 200 OK ile güncellenmiş booking'i döndür
- **Satır 92:** `.orElseGet(() -> ResponseEntity.notFound().build());` - Iptal başarısızsa (booking bulunamadı veya zaten CANCELED), HTTP 404 Not Found döndür
- **Satır 93:** `}` - cancelBooking metodunun kapanışı
- **Satır 94:** Boş satır
- **Satır 95:** `// =========================================================` - Section separator comment
- **Satır 96:** `// Internal Endpoints (for inter-service communication)` - Servisler arası iletişim endpoint'leri
- **Satır 97:** `// =========================================================` - Section separator comment
- **Satır 98:** Boş satır
- **Satır 99:** `/**` - JavaDoc başlangıcı
- **Satır 100:** `* Payment callback endpoint` - Payment callback endpoint'i
- **Satır 101:** `* POST /bookings/internal/{bookingId}/payment-callback` - HTTP metod ve path
- **Satır 102:** `* Called by Payment Service to notify payment status` - Payment Service tarafından ödeme durumunu bildirmek için çağrılır
- **Satır 103:** `*/` - JavaDoc kapanışı
- **Satır 104:** `@PostMapping("/internal/{bookingId}/payment-callback")` - POST /bookings/internal/{bookingId}/payment-callback endpoint'i (internal prefix ile dış kullanıcılardan ayırt edilir)
- **Satır 105:** `public ResponseEntity<Void> paymentCallback(` - Payment callback metodu, Void döndürür (acknowledgment için)
- **Satır 106:** `@PathVariable UUID bookingId,` - URL'den booking ID'sini al
- **Satır 107:** `@RequestBody PaymentCallbackRequest callback) {` - Request body'den payment callback bilgisini al
- **Satır 108:** `try {` - Try bloğu başlangıcı
- **Satır 109:** `bookingService.handlePaymentCallback(bookingId, callback);` - BookingService'e callback'i işlemesi için delegate et
- **Satır 110:** `return ResponseEntity.ok().build();` - HTTP 200 OK döndür (body yok, sadece acknowledgment)
- **Satır 111:** `} catch (Exception e) {` - Callback işleme hatalarını yakala
- **Satır 112:** `return ResponseEntity.badRequest().build();` - HTTP 400 Bad Request döndür
- **Satır 113:** `}` - Try-catch bloğu kapanışı
- **Satır 114:** `}` - paymentCallback metodunun kapanışı
- **Satır 115:** `}` - BookingController sınıfının kapanışı
- **Satır 116:** Boş satır

---

#### 12.3.6 BookingRequest.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/dto/BookingRequest.java`

**Açıklama:** Yeni booking oluşturma isteği için kullanılan DTO (Data Transfer Object). Client'tan gelen JSON request body'sini bu sınıfa map edilir. Bean Validation annotation'ları ile input validasyonu yapılır.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.dto;` - DTO sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import jakarta.validation.constraints.NotBlank;` - @NotBlank validation annotation'ını import eder (String boş veya sadece whitespace olamaz)
- **Satır 4:** `import jakarta.validation.constraints.NotNull;` - @NotNull validation annotation'ını import eder (değer null olamaz)
- **Satır 5:** Boş satır
- **Satır 6:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 7:** Boş satır
- **Satır 8:** `public class BookingRequest {` - BookingRequest DTO sınıfının başlangıcı
- **Satır 9:** Boş satır
- **Satır 10:** `@NotBlank` - eventId field'ı boş olamaz ve whitespace'den ibaret olamaz
- **Satır 11:** `private String eventId;` - Rezervasyon yapılacak event'in ID'si
- **Satır 12:** Boş satır
- **Satır 13:** `// İleride JWT'den alınabilir, şimdilik body'den zorunlu alıyoruz` - Gelecekte JWT token'dan user ID çıkarılabilir, şimdilik request body'den gönderilmesi zorunlu
- **Satır 14:** `@NotNull` - userId field'ı null olamaz
- **Satır 15:** `private UUID userId;` - Rezervasyonu yapan kullanıcının ID'si
- **Satır 16:** Boş satır
- **Satır 17:** `// Default constructor` - Default constructor açıklaması
- **Satır 18:** `public BookingRequest() {` - Parametresiz constructor (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 19:** `}` - Default constructor kapanışı
- **Satır 20:** Boş satır
- **Satır 21:** `// Full constructor` - Tüm parametreli constructor açıklaması
- **Satır 22:** `public BookingRequest(String eventId, UUID userId) {` - eventId ve userId parametreli constructor (test veya manuel nesne oluşturma için kullanışlı)
- **Satır 23:** `this.eventId = eventId;` - eventId'yi set et
- **Satır 24:** `this.userId = userId;` - userId'yi set et
- **Satır 25:** `}` - Full constructor kapanışı
- **Satır 26:** Boş satır
- **Satır 27:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 28:** `public String getEventId() {` - eventId getter metodu
- **Satır 29:** `return eventId;` - eventId değerini döndür
- **Satır 30:** `}` - getEventId metodunun kapanışı
- **Satır 31:** Boş satır
- **Satır 32:** `public void setEventId(String eventId) {` - eventId setter metodu (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 33:** `this.eventId = eventId;` - eventId değerini set et
- **Satır 34:** `}` - setEventId metodunun kapanışı
- **Satır 35:** Boş satır
- **Satır 36:** `public UUID getUserId() {` - userId getter metodu
- **Satır 37:** `return userId;` - userId değerini döndür
- **Satır 38:** `}` - getUserId metodunun kapanışı
- **Satır 39:** Boş satır
- **Satır 40:** `public void setUserId(UUID userId) {` - userId setter metodu (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 41:** `this.userId = userId;` - userId değerini set et
- **Satır 42:** `}` - setUserId metodunun kapanışı
- **Satır 43:** `}` - BookingRequest sınıfının kapanışı
- **Satır 44:** Boş satır

---

#### 12.3.7 BookingResponse.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/dto/BookingResponse.java`

**Açıklama:** Booking bilgilerini client'a döndürmek için kullanılan DTO (Data Transfer Object). Service katmanından controller'a ve oradan client'a JSON olarak dönüştürülür.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.dto;` - DTO sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import java.time.LocalDateTime;` - Tarih/zaman bilgisi için LocalDateTime sınıfını import eder
- **Satır 4:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 5:** Boş satır
- **Satır 6:** `public class BookingResponse {` - BookingResponse DTO sınıfının başlangıcı
- **Satır 7:** Boş satır
- **Satır 8:** `private UUID id;` - Booking'in benzersiz ID'si (primary key)
- **Satır 9:** `private UUID userId;` - Rezervasyonu yapan kullanıcının ID'si
- **Satır 10:** `private String eventId;` - Rezervasyonun yapıldığı event'in ID'si
- **Satır 11:** `private String status;` - Booking durumu (PENDING, CONFIRMED, CANCELED, EXPIRED)
- **Satır 12:** `private UUID paymentId;` - İlgili ödeme kaydının ID'si (opsiyonel, ödeme yapılmamışsa null)
- **Satır 13:** `private LocalDateTime createdAt;` - Booking'in oluşturulma zamanı
- **Satır 14:** Boş satır
- **Satır 15:** `// Default constructor` - Default constructor açıklaması
- **Satır 16:** `public BookingResponse() {` - Parametresiz constructor (JSON serialization için Jackson tarafından kullanılır)
- **Satır 17:** `}` - Default constructor kapanışı
- **Satır 18:** Boş satır
- **Satır 19:** `// Full constructor` - Tüm parametreli constructor açıklaması
- **Satır 20:** `public BookingResponse(UUID id, UUID userId, String eventId, String status,` - Constructor başlangıcı (6 parametre - 1. satır)
- **Satır 21:** `UUID paymentId, LocalDateTime createdAt) {` - Constructor başlangıcı (2. satır - son 2 parametre)
- **Satır 22:** `this.id = id;` - id'yi set et
- **Satır 23:** `this.userId = userId;` - userId'yi set et
- **Satır 24:** `this.eventId = eventId;` - eventId'yi set et
- **Satır 25:** `this.status = status;` - status'u set et
- **Satır 26:** `this.paymentId = paymentId;` - paymentId'yi set et
- **Satır 27:** `this.createdAt = createdAt;` - createdAt'i set et
- **Satır 28:** `}` - Full constructor kapanışı
- **Satır 29:** Boş satır
- **Satır 30:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 31:** `public UUID getId() {` - id getter metodu
- **Satır 32:** `return id;` - id değerini döndür
- **Satır 33:** `}` - getId metodunun kapanışı
- **Satır 34:** Boş satır
- **Satır 35:** `public void setId(UUID id) {` - id setter metodu
- **Satır 36:** `this.id = id;` - id değerini set et
- **Satır 37:** `}` - setId metodunun kapanışı
- **Satır 38:** Boş satır
- **Satır 39:** `public UUID getUserId() {` - userId getter metodu
- **Satır 40:** `return userId;` - userId değerini döndür
- **Satır 41:** `}` - getUserId metodunun kapanışı
- **Satır 42:** Boş satır
- **Satır 43:** `public void setUserId(UUID userId) {` - userId setter metodu
- **Satır 44:** `this.userId = userId;` - userId değerini set et
- **Satır 45:** `}` - setUserId metodunun kapanışı
- **Satır 46:** Boş satır
- **Satır 47:** `public String getEventId() {` - eventId getter metodu
- **Satır 48:** `return eventId;` - eventId değerini döndür
- **Satır 49:** `}` - getEventId metodunun kapanışı
- **Satır 50:** Boş satır
- **Satır 51:** `public void setEventId(String eventId) {` - eventId setter metodu
- **Satır 52:** `this.eventId = eventId;` - eventId değerini set et
- **Satır 53:** `}` - setEventId metodunun kapanışı
- **Satır 54:** Boş satır
- **Satır 55:** `public String getStatus() {` - status getter metodu
- **Satır 56:** `return status;` - status değerini döndür
- **Satır 57:** `}` - getStatus metodunun kapanışı
- **Satır 58:** Boş satır
- **Satır 59:** `public void setStatus(String status) {` - status setter metodu
- **Satır 60:** `this.status = status;` - status değerini set et
- **Satır 61:** `}` - setStatus metodunun kapanışı
- **Satır 62:** Boş satır
- **Satır 63:** `public UUID getPaymentId() {` - paymentId getter metodu
- **Satır 64:** `return paymentId;` - paymentId değerini döndür
- **Satır 65:** `}` - getPaymentId metodunun kapanışı
- **Satır 66:** Boş satır
- **Satır 67:** `public void setPaymentId(UUID paymentId) {` - paymentId setter metodu
- **Satır 68:** `this.paymentId = paymentId;` - paymentId değerini set et
- **Satır 69:** `}` - setPaymentId metodunun kapanışı
- **Satır 70:** Boş satır
- **Satır 71:** `public LocalDateTime getCreatedAt() {` - createdAt getter metodu
- **Satır 72:** `return createdAt;` - createdAt değerini döndür
- **Satır 73:** `}` - getCreatedAt metodunun kapanışı
- **Satır 74:** Boş satır
- **Satır 75:** `public void setCreatedAt(LocalDateTime createdAt) {` - createdAt setter metodu
- **Satır 76:** `this.createdAt = createdAt;` - createdAt değerini set et
- **Satır 77:** `}` - setCreatedAt metodunun kapanışı
- **Satır 78:** `}` - BookingResponse sınıfının kapanışı
- **Satır 79:** Boş satır

---

#### 12.3.8 EventCatalogServiceClient.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/client/EventCatalogServiceClient.java`

**Açıklama:** Booking Service'ten Event Catalog Service'e HTTP çağrıları yapmak için kullanılan Spring Cloud OpenFeign declarative client interface'i. Feign, interface metodlarını otomatik olarak HTTP request'lerine çevirir.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.client;` - Feign client interface'lerinin bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.booking.dto.EventResponse;` - Event Catalog Service'ten dönen event bilgisi DTO'sunu import eder
- **Satır 4:** `import org.springframework.cloud.openfeign.FeignClient;` - @FeignClient annotation'ını import eder
- **Satır 5:** `import org.springframework.web.bind.annotation.GetMapping;` - @GetMapping annotation'ını import eder (HTTP GET request için)
- **Satır 6:** `import org.springframework.web.bind.annotation.PathVariable;` - @PathVariable annotation'ını import eder (URL path parametresi için)
- **Satır 7:** `import org.springframework.web.bind.annotation.PostMapping;` - @PostMapping annotation'ını import eder (HTTP POST request için)
- **Satır 8:** Boş satır
- **Satır 9:** `/**` - JavaDoc başlangıcı
- **Satır 10:** `* Feign client for communicating with Event Catalog Service` - Event Catalog Service ile iletişim kuran Feign client açıklaması
- **Satır 11:** `* Used to validate events and manage capacity` - Event doğrulama ve kapasite yönetimi için kullanıldığını belirtir
- **Satır 12:** `*/` - JavaDoc kapanışı
- **Satır 13:** `@FeignClient(name = "event-catalog-service", url = "${spring.cloud.openfeign.client.config.event-catalog-service.url:}")` - Feign client configuration: service adı "event-catalog-service" (Eureka'da bu isimle kayıtlı), url application.properties'ten okunur, boşsa Eureka'dan load balancing ile discover edilir
- **Satır 14:** `public interface EventCatalogServiceClient {` - EventCatalogServiceClient interface'inin başlangıcı
- **Satır 15:** Boş satır
- **Satır 16:** `/**` - JavaDoc başlangıcı
- **Satır 17:** `* Get event by ID` - Event ID'sine göre event bilgisi al
- **Satır 18:** `* Used to validate event exists and is published` - Event'in var olup olmadığını ve published durumunda olup olmadığını doğrulamak için kullanılır
- **Satır 19:** `*/` - JavaDoc kapanışı
- **Satır 20:** `@GetMapping("/events/{id}")` - HTTP GET /events/{id} endpoint'ine request gönderir (Event Catalog Service'in endpoint'i)
- **Satır 21:** `EventResponse getEventById(@PathVariable("id") String eventId);` - URL path'inden id parametresini alır ve EventResponse döndürür (Feign bu metodu otomatik implement eder)
- **Satır 22:** Boş satır
- **Satır 23:** `/**` - JavaDoc başlangıcı
- **Satır 24:** `* Decrement event capacity` - Event kapasitesini 1 azalt
- **Satır 25:** `* Called when a booking is confirmed` - Bir rezervasyon onaylandığında çağrılır
- **Satır 26:** `*/` - JavaDoc kapanışı
- **Satır 27:** `@PostMapping("/events/internal/{id}/decrement-capacity")` - HTTP POST /events/internal/{id}/decrement-capacity endpoint'ine request gönderir (internal endpoint, sadece servisler arası iletişim için)
- **Satır 28:** `EventResponse decrementCapacity(@PathVariable("id") String eventId);` - URL path'inden id parametresini alır, kapasiteyi azaltır ve güncellenmiş EventResponse döndürür
- **Satır 29:** Boş satır
- **Satır 30:** `/**` - JavaDoc başlangıcı
- **Satır 31:** `* Increment event capacity` - Event kapasitesini 1 artır
- **Satır 32:** `* Called when a booking is canceled` - Bir rezervasyon iptal edildiğinde çağrılır
- **Satır 33:** `*/` - JavaDoc kapanışı
- **Satır 34:** `@PostMapping("/events/internal/{id}/increment-capacity")` - HTTP POST /events/internal/{id}/increment-capacity endpoint'ine request gönderir
- **Satır 35:** `EventResponse incrementCapacity(@PathVariable("id") String eventId);` - URL path'inden id parametresini alır, kapasiteyi artırır ve güncellenmiş EventResponse döndürür
- **Satır 36:** `}` - EventCatalogServiceClient interface'inin kapanışı
- **Satır 37:** Boş satır

---

#### 12.3.9 PaymentServiceClient.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/client/PaymentServiceClient.java`

**Açıklama:** Booking Service'ten Payment Service'e HTTP çağrıları yapmak için kullanılan Spring Cloud OpenFeign declarative client interface'i. Ödeme durumunu sorgular.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.client;` - Feign client interface'lerinin bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import com.northstars.booking.dto.PaymentResponse;` - Payment Service'ten dönen ödeme bilgisi DTO'sunu import eder
- **Satır 4:** `import org.springframework.cloud.openfeign.FeignClient;` - @FeignClient annotation'ını import eder
- **Satır 5:** `import org.springframework.web.bind.annotation.GetMapping;` - @GetMapping annotation'ını import eder (HTTP GET request için)
- **Satır 6:** `import org.springframework.web.bind.annotation.PathVariable;` - @PathVariable annotation'ını import eder (URL path parametresi için)
- **Satır 7:** Boş satır
- **Satır 8:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 9:** Boş satır
- **Satır 10:** `/**` - JavaDoc başlangıcı
- **Satır 11:** `* Feign client for communicating with Payment Service` - Payment Service ile iletişim kuran Feign client açıklaması
- **Satır 12:** `* Used to verify payment status` - Ödeme durumunu doğrulamak için kullanıldığını belirtir
- **Satır 13:** `*/` - JavaDoc kapanışı
- **Satır 14:** `@FeignClient(name = "payment-service", url = "${spring.cloud.openfeign.client.config.payment-service.url:}")` - Feign client configuration: service adı "payment-service" (Eureka'da bu isimle kayıtlı), url application.properties'ten okunur, boşsa Eureka'dan load balancing ile discover edilir
- **Satır 15:** `public interface PaymentServiceClient {` - PaymentServiceClient interface'inin başlangıcı
- **Satır 16:** Boş satır
- **Satır 17:** `/**` - JavaDoc başlangıcı
- **Satır 18:** `* Get payment by ID` - Payment ID'sine göre ödeme bilgisi al
- **Satır 19:** `* Used to verify payment status during booking confirmation` - Booking onaylama sırasında ödeme durumunu doğrulamak için kullanılır
- **Satır 20:** `*/` - JavaDoc kapanışı
- **Satır 21:** `@GetMapping("/payments/{id}")` - HTTP GET /payments/{id} endpoint'ine request gönderir (Payment Service'in endpoint'i)
- **Satır 22:** `PaymentResponse getPaymentById(@PathVariable("id") UUID paymentId);` - URL path'inden id parametresini alır ve PaymentResponse döndürür
- **Satır 23:** Boş satır
- **Satır 24:** `/**` - JavaDoc başlangıcı
- **Satır 25:** `* Get payment by booking ID` - Booking ID'sine göre ödeme bilgisi al
- **Satır 26:** `* Alternative way to find payment for a booking` - Bir rezervasyon için ödeme bulmanın alternatif yolu
- **Satır 27:** `*/` - JavaDoc kapanışı
- **Satır 28:** `@GetMapping("/payments/booking/{bookingId}")` - HTTP GET /payments/booking/{bookingId} endpoint'ine request gönderir
- **Satır 29:** `PaymentResponse getPaymentByBookingId(@PathVariable("bookingId") UUID bookingId);` - URL path'inden bookingId parametresini alır ve ilgili PaymentResponse döndürür
- **Satır 30:** `}` - PaymentServiceClient interface'inin kapanışı
- **Satır 31:** Boş satır

---

#### 12.3.10 EventResponse.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/dto/EventResponse.java`

**Açıklama:** Event Catalog Service'ten alınan event bilgilerini Booking Service içinde kullanmak için DTO sınıfı. Event Catalog Service'teki EventResponse ile aynı yapıdadır (inter-service communication için duplicate DTO).

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.dto;` - DTO sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import java.time.LocalDateTime;` - Tarih/zaman bilgisi için LocalDateTime sınıfını import eder
- **Satır 4:** Boş satır
- **Satır 5:** `/**` - JavaDoc başlangıcı
- **Satır 6:** `* DTO for receiving event data from Event Catalog Service` - Event Catalog Service'ten event verisi almak için kullanılan DTO açıklaması
- **Satır 7:** `*/` - JavaDoc kapanışı
- **Satır 8:** `public class EventResponse {` - EventResponse DTO sınıfının başlangıcı
- **Satır 9:** Boş satır
- **Satır 10:** `private String id;` - Event'in benzersiz ID'si (MongoDB'deki _id field'ı)
- **Satır 11:** `private String title;` - Event başlığı
- **Satır 12:** `private String description;` - Event açıklaması
- **Satır 13:** `private String category;` - Event kategorisi (Music, Sports, Technology, vb.)
- **Satır 14:** `private String location;` - Event lokasyonu (şehir/mekan)
- **Satır 15:** `private LocalDateTime date;` - Event tarihi ve saati
- **Satır 16:** `private int capacity;` - Event kapasitesi (kalan yer sayısı)
- **Satır 17:** `private double price;` - Event fiyatı (bilet ücreti)
- **Satır 18:** `private String organizerId;` - Event'i organize eden kullanıcının ID'si
- **Satır 19:** `private String status;` - Event durumu (DRAFT, PUBLISHED, CANCELED)
- **Satır 20:** Boş satır
- **Satır 21:** `// Default constructor` - Default constructor açıklaması
- **Satır 22:** `public EventResponse() {` - Parametresiz constructor (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 23:** `}` - Default constructor kapanışı
- **Satır 24:** Boş satır
- **Satır 25:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 26:** `public String getId() {` - id getter metodu
- **Satır 27:** `return id;` - id değerini döndür
- **Satır 28:** `}` - getId metodunun kapanışı
- **Satır 29:** Boş satır
- **Satır 30:** `public void setId(String id) {` - id setter metodu
- **Satır 31:** `this.id = id;` - id değerini set et
- **Satır 32:** `}` - setId metodunun kapanışı
- **Satır 33:** Boş satır
- **Satır 34:** `public String getTitle() {` - title getter metodu
- **Satır 35:** `return title;` - title değerini döndür
- **Satır 36:** `}` - getTitle metodunun kapanışı
- **Satır 37:** Boş satır
- **Satır 38:** `public void setTitle(String title) {` - title setter metodu
- **Satır 39:** `this.title = title;` - title değerini set et
- **Satır 40:** `}` - setTitle metodunun kapanışı
- **Satır 41:** Boş satır
- **Satır 42:** `public String getDescription() {` - description getter metodu
- **Satır 43:** `return description;` - description değerini döndür
- **Satır 44:** `}` - getDescription metodunun kapanışı
- **Satır 45:** Boş satır
- **Satır 46:** `public void setDescription(String description) {` - description setter metodu
- **Satır 47:** `this.description = description;` - description değerini set et
- **Satır 48:** `}` - setDescription metodunun kapanışı
- **Satır 49:** Boş satır
- **Satır 50:** `public String getCategory() {` - category getter metodu
- **Satır 51:** `return category;` - category değerini döndür
- **Satır 52:** `}` - getCategory metodunun kapanışı
- **Satır 53:** Boş satır
- **Satır 54:** `public void setCategory(String category) {` - category setter metodu
- **Satır 55:** `this.category = category;` - category değerini set et
- **Satır 56:** `}` - setCategory metodunun kapanışı
- **Satır 57:** Boş satır
- **Satır 58:** `public String getLocation() {` - location getter metodu
- **Satır 59:** `return location;` - location değerini döndür
- **Satır 60:** `}` - getLocation metodunun kapanışı
- **Satır 61:** Boş satır
- **Satır 62:** `public void setLocation(String location) {` - location setter metodu
- **Satır 63:** `this.location = location;` - location değerini set et
- **Satır 64:** `}` - setLocation metodunun kapanışı
- **Satır 65:** Boş satır
- **Satır 66:** `public LocalDateTime getDate() {` - date getter metodu
- **Satır 67:** `return date;` - date değerini döndür
- **Satır 68:** `}` - getDate metodunun kapanışı
- **Satır 69:** Boş satır
- **Satır 70:** `public void setDate(LocalDateTime date) {` - date setter metodu
- **Satır 71:** `this.date = date;` - date değerini set et
- **Satır 72:** `}` - setDate metodunun kapanışı
- **Satır 73:** Boş satır
- **Satır 74:** `public int getCapacity() {` - capacity getter metodu
- **Satır 75:** `return capacity;` - capacity değerini döndür
- **Satır 76:** `}` - getCapacity metodunun kapanışı
- **Satır 77:** Boş satır
- **Satır 78:** `public void setCapacity(int capacity) {` - capacity setter metodu
- **Satır 79:** `this.capacity = capacity;` - capacity değerini set et
- **Satır 80:** `}` - setCapacity metodunun kapanışı
- **Satır 81:** Boş satır
- **Satır 82:** `public double getPrice() {` - price getter metodu
- **Satır 83:** `return price;` - price değerini döndür
- **Satır 84:** `}` - getPrice metodunun kapanışı
- **Satır 85:** Boş satır
- **Satır 86:** `public void setPrice(double price) {` - price setter metodu
- **Satır 87:** `this.price = price;` - price değerini set et
- **Satır 88:** `}` - setPrice metodunun kapanışı
- **Satır 89:** Boş satır
- **Satır 90:** `public String getOrganizerId() {` - organizerId getter metodu
- **Satır 91:** `return organizerId;` - organizerId değerini döndür
- **Satır 92:** `}` - getOrganizerId metodunun kapanışı
- **Satır 93:** Boş satır
- **Satır 94:** `public void setOrganizerId(String organizerId) {` - organizerId setter metodu
- **Satır 95:** `this.organizerId = organizerId;` - organizerId değerini set et
- **Satır 96:** `}` - setOrganizerId metodunun kapanışı
- **Satır 97:** Boş satır
- **Satır 98:** `public String getStatus() {` - status getter metodu
- **Satır 99:** `return status;` - status değerini döndür
- **Satır 100:** `}` - getStatus metodunun kapanışı
- **Satır 101:** Boş satır
- **Satır 102:** `public void setStatus(String status) {` - status setter metodu
- **Satır 103:** `this.status = status;` - status değerini set et
- **Satır 104:** `}` - setStatus metodunun kapanışı
- **Satır 105:** `}` - EventResponse sınıfının kapanışı
- **Satır 106:** Boş satır

---

#### 12.3.11 PaymentResponse.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/dto/PaymentResponse.java`

**Açıklama:** Payment Service'ten alınan ödeme bilgilerini Booking Service içinde kullanmak için DTO sınıfı. Payment Service'teki PaymentResponse ile aynı yapıdadır (inter-service communication için duplicate DTO).

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.dto;` - DTO sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import java.math.BigDecimal;` - Para birimi için hassas ondalık hesaplama yapan BigDecimal sınıfını import eder (double kullanımından daha güvenli)
- **Satır 4:** `import java.time.LocalDateTime;` - Tarih/zaman bilgisi için LocalDateTime sınıfını import eder
- **Satır 5:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 6:** Boş satır
- **Satır 7:** `/**` - JavaDoc başlangıcı
- **Satır 8:** `* DTO for receiving payment data from Payment Service` - Payment Service'ten ödeme verisi almak için kullanılan DTO açıklaması
- **Satır 9:** `*/` - JavaDoc kapanışı
- **Satır 10:** `public class PaymentResponse {` - PaymentResponse DTO sınıfının başlangıcı
- **Satır 11:** Boş satır
- **Satır 12:** `private UUID id;` - Payment'in benzersiz ID'si (primary key)
- **Satır 13:** `private UUID bookingId;` - Bu ödemenin ilişkili olduğu booking'in ID'si
- **Satır 14:** `private BigDecimal amount;` - Ödeme tutarı (para birimi için hassas hesaplama)
- **Satır 15:** `private String currency;` - Para birimi (örn: TRY, USD, EUR)
- **Satır 16:** `private String status;` - Ödeme durumu (PENDING, COMPLETED, FAILED)
- **Satır 17:** `private String providerRef;` - Ödeme sağlayıcısının referans numarası (opsiyonel, gerçek ödeme gateway'i kullanıldığında doldurulur)
- **Satır 18:** `private LocalDateTime createdAt;` - Ödeme kaydının oluşturulma zamanı
- **Satır 19:** Boş satır
- **Satır 20:** `// Default constructor` - Default constructor açıklaması
- **Satır 21:** `public PaymentResponse() {` - Parametresiz constructor (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 22:** `}` - Default constructor kapanışı
- **Satır 23:** Boş satır
- **Satır 24:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 25:** `public UUID getId() {` - id getter metodu
- **Satır 26:** `return id;` - id değerini döndür
- **Satır 27:** `}` - getId metodunun kapanışı
- **Satır 28:** Boş satır
- **Satır 29:** `public void setId(UUID id) {` - id setter metodu
- **Satır 30:** `this.id = id;` - id değerini set et
- **Satır 31:** `}` - setId metodunun kapanışı
- **Satır 32:** Boş satır
- **Satır 33:** `public UUID getBookingId() {` - bookingId getter metodu
- **Satır 34:** `return bookingId;` - bookingId değerini döndür
- **Satır 35:** `}` - getBookingId metodunun kapanışı
- **Satır 36:** Boş satır
- **Satır 37:** `public void setBookingId(UUID bookingId) {` - bookingId setter metodu
- **Satır 38:** `this.bookingId = bookingId;` - bookingId değerini set et
- **Satır 39:** `}` - setBookingId metodunun kapanışı
- **Satır 40:** Boş satır
- **Satır 41:** `public BigDecimal getAmount() {` - amount getter metodu
- **Satır 42:** `return amount;` - amount değerini döndür
- **Satır 43:** `}` - getAmount metodunun kapanışı
- **Satır 44:** Boş satır
- **Satır 45:** `public void setAmount(BigDecimal amount) {` - amount setter metodu
- **Satır 46:** `this.amount = amount;` - amount değerini set et
- **Satır 47:** `}` - setAmount metodunun kapanışı
- **Satır 48:** Boş satır
- **Satır 49:** `public String getCurrency() {` - currency getter metodu
- **Satır 50:** `return currency;` - currency değerini döndür
- **Satır 51:** `}` - getCurrency metodunun kapanışı
- **Satır 52:** Boş satır
- **Satır 53:** `public void setCurrency(String currency) {` - currency setter metodu
- **Satır 54:** `this.currency = currency;` - currency değerini set et
- **Satır 55:** `}` - setCurrency metodunun kapanışı
- **Satır 56:** Boş satır
- **Satır 57:** `public String getStatus() {` - status getter metodu
- **Satır 58:** `return status;` - status değerini döndür
- **Satır 59:** `}` - getStatus metodunun kapanışı
- **Satır 60:** Boş satır
- **Satır 61:** `public void setStatus(String status) {` - status setter metodu
- **Satır 62:** `this.status = status;` - status değerini set et
- **Satır 63:** `}` - setStatus metodunun kapanışı
- **Satır 64:** Boş satır
- **Satır 65:** `public String getProviderRef() {` - providerRef getter metodu
- **Satır 66:** `return providerRef;` - providerRef değerini döndür
- **Satır 67:** `}` - getProviderRef metodunun kapanışı
- **Satır 68:** Boş satır
- **Satır 69:** `public void setProviderRef(String providerRef) {` - providerRef setter metodu
- **Satır 70:** `this.providerRef = providerRef;` - providerRef değerini set et
- **Satır 71:** `}` - setProviderRef metodunun kapanışı
- **Satır 72:** Boş satır
- **Satır 73:** `public LocalDateTime getCreatedAt() {` - createdAt getter metodu
- **Satır 74:** `return createdAt;` - createdAt değerini döndür
- **Satır 75:** `}` - getCreatedAt metodunun kapanışı
- **Satır 76:** Boş satır
- **Satır 77:** `public void setCreatedAt(LocalDateTime createdAt) {` - createdAt setter metodu
- **Satır 78:** `this.createdAt = createdAt;` - createdAt değerini set et
- **Satır 79:** `}` - setCreatedAt metodunun kapanışı
- **Satır 80:** `}` - PaymentResponse sınıfının kapanışı
- **Satır 81:** Boş satır

---

#### 12.3.12 PaymentCallbackRequest.java

**Dosya Yolu:** `services/booking-service/src/main/java/com/northstars/booking/dto/PaymentCallbackRequest.java`

**Açıklama:** Payment Service'ten Booking Service'e webhook callback çağrısı yapıldığında gönderilen DTO. Asenkron ödeme sonucunu (başarılı/başarısız) bildirir.

**Satır Satır Açıklama:**

- **Satır 1:** `package com.northstars.booking.dto;` - DTO sınıflarının bulunduğu paket
- **Satır 2:** Boş satır
- **Satır 3:** `import java.util.UUID;` - UUID sınıfını import eder
- **Satır 4:** Boş satır
- **Satır 5:** `/**` - JavaDoc başlangıcı
- **Satır 6:** `* DTO for receiving payment callbacks from Payment Service` - Payment Service'ten ödeme callback'leri almak için kullanılan DTO açıklaması
- **Satır 7:** `*/` - JavaDoc kapanışı
- **Satır 8:** `public class PaymentCallbackRequest {` - PaymentCallbackRequest DTO sınıfının başlangıcı
- **Satır 9:** Boş satır
- **Satır 10:** `private UUID paymentId;` - Callback'in ilişkili olduğu payment'in ID'si
- **Satır 11:** `private String status; // SUCCEEDED or FAILED` - Ödeme sonucu durumu (SUCCEEDED veya FAILED), Payment Service tarafından asenkron olarak bildirilir
- **Satır 12:** Boş satır
- **Satır 13:** `// Default constructor` - Default constructor açıklaması
- **Satır 14:** `public PaymentCallbackRequest() {` - Parametresiz constructor (JSON deserialization için Jackson tarafından kullanılır)
- **Satır 15:** `}` - Default constructor kapanışı
- **Satır 16:** Boş satır
- **Satır 17:** `// Full constructor` - Tüm parametreli constructor açıklaması
- **Satır 18:** `public PaymentCallbackRequest(UUID paymentId, String status) {` - paymentId ve status parametreli constructor (manuel nesne oluşturma ve test için kullanışlı)
- **Satır 19:** `this.paymentId = paymentId;` - paymentId'yi set et
- **Satır 20:** `this.status = status;` - status'u set et
- **Satır 21:** `}` - Full constructor kapanışı
- **Satır 22:** Boş satır
- **Satır 23:** `// Getters and Setters` - Getter ve setter metodlarının başlangıcı
- **Satır 24:** `public UUID getPaymentId() {` - paymentId getter metodu
- **Satır 25:** `return paymentId;` - paymentId değerini döndür
- **Satır 26:** `}` - getPaymentId metodunun kapanışı
- **Satır 27:** Boş satır
- **Satır 28:** `public void setPaymentId(UUID paymentId) {` - paymentId setter metodu
- **Satır 29:** `this.paymentId = paymentId;` - paymentId değerini set et
- **Satır 30:** `}` - setPaymentId metodunun kapanışı
- **Satır 31:** Boş satır
- **Satır 32:** `public String getStatus() {` - status getter metodu
- **Satır 33:** `return status;` - status değerini döndür
- **Satır 34:** `}` - getStatus metodunun kapanışı
- **Satır 35:** Boş satır
- **Satır 36:** `public void setStatus(String status) {` - status setter metodu
- **Satır 37:** `this.status = status;` - status değerini set et
- **Satır 38:** `}` - setStatus metodunun kapanışı
- **Satır 39:** `}` - PaymentCallbackRequest sınıfının kapanışı
- **Satır 40:** Boş satır

---

**Özet:** Booking Service, rezervasyon yaşam döngüsünü yönetir (oluşturma, onaylama, iptal). Redis ile geçici seat hold mekanizması, Event Catalog Service ile kapasite senkronizasyonu ve Payment Service ile ödeme doğrulama işlemlerini koordine eder. Mikroservis mimarisinde servisler arası iletişimin (Feign Client, webhook callback) ve distributed transaction yönetiminin önemli bir örneğidir.

### 12.4 Payment Service - Detaylı Kod Açıklamaları

Payment Service, ödeme işlemlerini yöneten mikroservistir. Stub (sahte) modda çalışarak gerçek ödeme entegrasyonunu simüle eder ve asenkron callback mekanizması ile Booking Service'e ödeme sonuçlarını bildirir.

#### 12.4.1 PaymentServiceApplication.java (Ana Uygulama Sınıfı)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/PaymentServiceApplication.java`

```java
package com.northstars.payment;
```
- **Satır 1:** Payment Service için ana package tanımı

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
```
- **Satır 3-6:** Gerekli Spring Boot import'ları
  - `SpringApplication`: Uygulamayı başlatmak için
  - `SpringBootApplication`: Spring Boot otomatik konfigürasyonu için
  - `EnableFeignClients`: Feign HTTP client'larını aktifleştirmek için
  - `EnableAsync`: Asenkron metod çalıştırma için (@Async desteği)

```java
@SpringBootApplication
@EnableFeignClients
@EnableAsync
public class PaymentServiceApplication {
```
- **Satır 8-11:** Ana uygulama sınıfı ve annotation'lar
  - `@SpringBootApplication`: Spring Boot otomatik konfigürasyonunu aktifleştirir
  - `@EnableFeignClients`: BookingServiceClient gibi Feign client'ları kullanmamızı sağlar
  - `@EnableAsync`: `sendPaymentCallbackAsync()` gibi async metod çalıştırmayı aktifleştirir

```java
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
```
- **Satır 12-14:** Main metod
  - Spring Boot uygulamasını başlatır
  - Embedded Tomcat server'ı başlatır
  - PostgreSQL bağlantısı kurar
  - Eureka'ya kayıt olur

---

#### 12.4.2 Payment.java (Domain Entity - 117 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/domain/Payment.java`

```java
package com.northstars.payment.domain;
```
- **Satır 1:** Domain entities için package tanımı

```java
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
```
- **Satır 3-6:** Gerekli import'lar
  - `jakarta.persistence.*`: JPA annotation'ları (@Entity, @Table, vb.)
  - `BigDecimal`: Para miktarları için hassas sayı tipi
  - `LocalDateTime`: Zaman damgaları için
  - `UUID`: Benzersiz ID'ler için

```java
@Entity
@Table(name = "payments")
public class Payment {
```
- **Satır 8-10:** Entity tanımı
  - `@Entity`: Bu sınıfın bir JPA entity olduğunu belirtir
  - `@Table(name = "payments")`: PostgreSQL'de "payments" tablosuna map'lenir
  - Payment class: Ödeme kayıtlarını temsil eder

```java
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
```
- **Satır 12-14:** Primary key alanı
  - `@Id`: Bu alanın primary key olduğunu belirtir
  - `@GeneratedValue(strategy = GenerationType.UUID)`: PostgreSQL UUID otomatik üretir
  - `id`: Ödemenin benzersiz tanımlayıcısı

```java
    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;
```
- **Satır 16-17:** Booking referansı
  - `@Column`: Veritabanı kolon ayarları
  - `name = "booking_id"`: Snake_case kolon adı
  - `nullable = false`: NULL olamaz (zorunlu)
  - `bookingId`: Hangi rezervasyon için ödeme yapıldığı

```java
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
```
- **Satır 19-20:** Ödeme tutarı
  - `precision = 10`: Toplam 10 basamak
  - `scale = 2`: 2 ondalık basamak (örn: 12345678.90)
  - `BigDecimal`: Para için float kullanılmaz (hassasiyet kaybı olur)
  - `amount`: Ödeme miktarı

```java
    @Column(length = 3, nullable = false)
    private String currency = "TRY";
```
- **Satır 22-23:** Para birimi
  - `length = 3`: ISO 4217 para birimi kodu (USD, EUR, TRY)
  - `nullable = false`: Zorunlu alan
  - Default değer "TRY" (Türk Lirası)

```java
    @Column(length = 32, nullable = false)
    private String status = "PENDING"; // PENDING, SUCCEEDED, FAILED, REFUNDED
```
- **Satır 25-26:** Ödeme durumu
  - `length = 32`: Maksimum 32 karakter
  - Default değer "PENDING" (beklemede)
  - Olası değerler: PENDING, SUCCEEDED, FAILED, REFUNDED
  - Ödeme yaşam döngüsünü takip eder

```java
    @Column(name = "provider_ref")
    private String providerRef; // External payment provider reference
```
- **Satır 28-29:** Dış ödeme sağlayıcı referansı
  - Örneğin: Stripe transaction ID, PayPal order ID
  - Stub modda: "STUB-xxxxx" formatında
  - Gerçek entegrasyonda: İletişim gateway'den gelen referans

```java
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
```
- **Satır 31-32:** Oluşturulma zamanı
  - `nullable = false`: Zorunlu alan
  - Constructor'da otomatik set edilir

```java
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
```
- **Satır 34-35:** Güncellenme zamanı
  - NULL olabilir (ilk oluşturulduğunda henüz güncellenmemiştir)
  - Status değiştiğinde set edilir

```java
    // Default constructor for JPA
    public Payment() {
        this.createdAt = LocalDateTime.now();
    }
```
- **Satır 37-40:** Parametresiz constructor
  - JPA'nın entity'leri oluşturabilmesi için zorunlu
  - `createdAt`'i mevcut zamana set eder

```java
    // Constructor for creating new payment
    public Payment(UUID bookingId, BigDecimal amount, String currency) {
        this.bookingId = bookingId;
        this.amount = amount;
        this.currency = currency != null ? currency : "TRY";
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }
```
- **Satır 42-48:** Parametreli constructor
  - Yeni ödeme oluştururken kullanılır
  - `bookingId`: Hangi rezervasyon için
  - `amount`: Ne kadar
  - `currency`: Hangi para birimi (null ise TRY)
  - Status otomatik olarak "PENDING" başlar
  - Oluşturulma zamanı set edilir

```java
    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
```
- **Satır 50-56:** ID getter/setter
  - `getId()`: Payment ID'sini döndürür
  - `setId()`: ID'yi set eder (normalde database tarafından set edilir)

```java
    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }
```
- **Satır 58-63:** BookingId getter/setter
  - Hangi rezervasyona ait olduğunu okur/yazar

```java
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
```
- **Satır 65-70:** Amount getter/setter
  - Ödeme tutarını okur/yazar

```java
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
```
- **Satır 72-77:** Currency getter/setter
  - Para birimini okur/yazar

```java
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
```
- **Satır 79-85:** Status getter/setter
  - `getStatus()`: Mevcut durumu döndürür
  - `setStatus()`: Durumu değiştirir ve `updatedAt`'i günceller
  - Status değiştiğinde zaman damgası otomatik güncellenir

```java
    public String getProviderRef() {
        return providerRef;
    }

    public void setProviderRef(String providerRef) {
        this.providerRef = providerRef;
    }
```
- **Satır 87-92:** ProviderRef getter/setter
  - Dış sağlayıcı referansını okur/yazar

```java
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
```
- **Satır 94-99:** CreatedAt getter/setter
  - Oluşturulma zamanını okur/yazar

```java
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
```
- **Satır 101-107:** UpdatedAt getter/setter
  - Güncellenme zamanını okur/yazar

---

#### 12.4.3 PaymentRepository.java (Data Access Layer - 26 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/repository/PaymentRepository.java`

```java
package com.northstars.payment.repository;
```
- **Satır 1:** Repository katmanı için package

```java
import com.northstars.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
```
- **Satır 3-9:** Gerekli import'lar
  - `Payment`: Entity sınıfımız
  - `JpaRepository`: Spring Data JPA temel interface
  - `Repository`: Spring stereotype annotation
  - `List`, `Optional`, `UUID`: Dönüş tipleri için

```java
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
```
- **Satır 11-12:** Repository interface tanımı
  - `@Repository`: Spring bean olarak işaretler
  - `extends JpaRepository<Payment, UUID>`:
    - `Payment`: Entity tipi
    - `UUID`: Primary key tipi
  - Temel CRUD işlemleri otomatik gelir (save, findById, findAll, delete, vb.)

```java
    // Find payment by booking ID
    Optional<Payment> findByBookingId(UUID bookingId);
```
- **Satır 14-15:** Booking ID'ye göre ödeme bulma
  - Spring Data JPA metod isimlerinden otomatik sorgu üretir
  - SQL: `SELECT * FROM payments WHERE booking_id = ?`
  - `Optional`: Bulunamazsa empty döner (NullPointerException önler)
  - Kullanım: Belirli bir rezervasyonun ödemesini bulmak için

```java
    // Find all payments for a booking
    List<Payment> findAllByBookingId(UUID bookingId);
```
- **Satır 17-18:** Bir booking'in tüm ödemeleri
  - Bir rezervasyon için birden fazla ödeme olabilir (başarısız denemeler)
  - SQL: `SELECT * FROM payments WHERE booking_id = ?`
  - `List`: Tüm sonuçları döndürür

```java
    // Find payments by status
    List<Payment> findByStatus(String status);
```
- **Satır 20-21:** Duruma göre ödemeleri bulma
  - SQL: `SELECT * FROM payments WHERE status = ?`
  - Örneğin: Tüm "PENDING" ödemeleri bulmak için
  - Admin dashboard veya raporlama için kullanılabilir

```java
    // Check if a payment exists for a booking
    boolean existsByBookingId(UUID bookingId);
}
```
- **Satır 23-25:** Booking için ödeme var mı kontrolü
  - SQL: `SELECT COUNT(*) > 0 FROM payments WHERE booking_id = ?`
  - `boolean`: true/false döner
  - Performanslı: Tüm kayıt çekmek yerine sadece varlık kontrolü
  - Kullanım: Rezervasyon için ödeme yapılmış mı kontrol etmek

---

#### 12.4.4 PaymentService.java (Business Logic - 164 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/service/PaymentService.java`

```java
package com.northstars.payment.service;
```
- **Satır 1:** Service katmanı package'ı

```java
import com.northstars.payment.client.BookingServiceClient;
import com.northstars.payment.domain.Payment;
import com.northstars.payment.dto.PaymentCallbackRequest;
import com.northstars.payment.dto.PaymentRequest;
import com.northstars.payment.dto.PaymentResponse;
import com.northstars.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
```
- **Satır 3-17:** Import'lar
  - Kendi projemizden: Client, Domain, DTOs, Repository
  - Spring: Service, Value, Async, Transactional
  - Logging: SLF4J Logger
  - Java: Optional, UUID

```java
@Service
public class PaymentService {
```
- **Satır 19-20:** Service sınıfı tanımı
  - `@Service`: Spring bean olarak işaretler
  - İş mantığını içerir

```java
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
```
- **Satır 22:** Logger instance
  - SLF4J logger: Log mesajları için
  - Class bazlı logger (PaymentService logları)

```java
    private final PaymentRepository paymentRepository;
    private final BookingServiceClient bookingServiceClient;
```
- **Satır 24-25:** Dependency injection alanları
  - `paymentRepository`: Database işlemleri için
  - `bookingServiceClient`: Booking Service'e callback göndermek için
  - `final`: Immutable, constructor'da set edilir

```java
    @Value("${payment.provider.type:stub}")
    private String providerType;
```
- **Satır 27-28:** Provider tipi konfigürasyonu
  - `@Value`: application.yml'den değer okur
  - `payment.provider.type`: Hangi ödeme sağlayıcı (stub, stripe, paypal)
  - `:stub`: Default değer (config yoksa stub kullan)
  - Stub mod: Gerçek ödeme yapmaz, simüle eder

```java
    @Value("${payment.provider.callback-retry-max-attempts:3}")
    private int maxRetryAttempts;
```
- **Satır 30-31:** Callback retry ayarı
  - Callback başarısız olursa kaç kez deneyeceğiz
  - Default: 3 deneme

```java
    @Value("${payment.provider.callback-retry-delay-ms:1000}")
    private long retryDelayMs;
```
- **Satır 33-34:** Retry gecikme süresi
  - Denemeler arası bekleme süresi (milisaniye)
  - Default: 1000ms = 1 saniye
  - Exponential backoff ile çarpılır (1s, 2s, 3s...)

```java
    @Value("${payment.default-currency:TRY}")
    private String defaultCurrency;
```
- **Satır 36-37:** Default para birimi
  - Request'te currency belirtilmezse kullanılır
  - Default: TRY (Türk Lirası)

```java
    public PaymentService(PaymentRepository paymentRepository,
                         BookingServiceClient bookingServiceClient) {
        this.paymentRepository = paymentRepository;
        this.bookingServiceClient = bookingServiceClient;
    }
```
- **Satır 39-43:** Constructor injection
  - Spring otomatik olarak dependency'leri enjekte eder
  - Field injection yerine constructor injection (best practice)

```java
    /**
     * Create a new payment for a booking
     * In stub mode, payment succeeds immediately
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        logger.info("Creating payment for booking: {}", request.getBookingId());
```
- **Satır 45-51:** Ödeme oluşturma metodu başlangıcı
  - Javadoc: Metodun ne yaptığını açıklar
  - `@Transactional`: Database transaction içinde çalışır (rollback desteği)
  - `PaymentRequest`: Gelen talep (bookingId, amount, currency)
  - `PaymentResponse`: Dönüş değeri (oluşturulan ödeme bilgileri)
  - Log: Hangi booking için ödeme oluşturulduğu

```java
        // Create payment record
        Payment payment = new Payment(
                request.getBookingId(),
                request.getAmount(),
                request.getCurrency() != null ? request.getCurrency() : defaultCurrency
        );
```
- **Satır 53-57:** Payment entity oluşturma
  - Constructor ile yeni Payment nesnesi
  - `bookingId`: Hangi rezervasyon için
  - `amount`: Ödeme tutarı
  - `currency`: Para birimi (null ise default kullan)
  - Bu noktada status "PENDING" (constructor'da set edildi)

```java
        // In stub mode, simulate successful payment immediately
        if ("stub".equalsIgnoreCase(providerType)) {
            payment.setStatus("SUCCEEDED");
            payment.setProviderRef("STUB-" + UUID.randomUUID().toString().substring(0, 8));
            logger.info("Stub mode: Payment {} marked as SUCCEEDED", payment.getId());
        }
```
- **Satır 59-63:** Stub mode simülasyonu
  - `equalsIgnoreCase`: Büyük/küçük harf duyarsız karşılaştırma
  - Eğer stub modundaysak:
    - Status'u direkt "SUCCEEDED" yap (gerçek sistemde asenkron olurdu)
    - `providerRef`: Fake referans üret (örn: "STUB-a1b2c3d4")
    - Log: Ödemenin başarılı olarak işaretlendiği
  - Gerçek sistemde: Stripe/PayPal API çağrısı yapılır, sonuç webhook ile gelir

```java
        Payment savedPayment = paymentRepository.save(payment);
```
- **Satır 65:** Database'e kaydetme
  - `save()`: JPA repository metodu
  - INSERT SQL çalıştırır
  - `savedPayment`: ID'si set edilmiş entity döner

```java
        // If payment succeeded, send async callback to booking service
        if ("SUCCEEDED".equals(savedPayment.getStatus())) {
            sendPaymentCallbackAsync(savedPayment);
        }
```
- **Satır 67-70:** Başarılı ödeme callback'i
  - Eğer ödeme başarılıysa:
    - Asenkron olarak Booking Service'e bildir
    - `@Async` metod, arka planda çalışır
    - Ana thread bloklanmaz (response hemen döner)

```java
        return toResponse(savedPayment);
    }
```
- **Satır 72-73:** Response dönüşü
  - Entity'yi DTO'ya çevir
  - Client'a ödeme bilgilerini döndür

```java
    /**
     * Get payment by ID
     */
    public Optional<PaymentResponse> getPaymentById(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .map(this::toResponse);
    }
```
- **Satır 75-80:** ID ile ödeme sorgulama
  - `findById()`: Repository'den ödeme ara
  - `Optional`: Bulunamazsa empty
  - `.map(this::toResponse)`: Bulunursa DTO'ya çevir
  - Method reference: `this::toResponse` = `payment -> toResponse(payment)`

```java
    /**
     * Get payment by booking ID
     */
    public Optional<PaymentResponse> getPaymentByBookingId(UUID bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .map(this::toResponse);
    }
```
- **Satır 82-87:** Booking ID ile ödeme sorgulama
  - Belirli bir rezervasyonun ödemesini bul
  - Optional: Ödeme yoksa empty
  - DTO'ya çevir ve döndür

```java
    /**
     * Process refund for a payment
     */
    @Transactional
    public Optional<PaymentResponse> refundPayment(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .filter(payment -> "SUCCEEDED".equals(payment.getStatus()))
                .map(payment -> {
                    payment.setStatus("REFUNDED");
                    logger.info("Payment {} refunded", paymentId);
                    return toResponse(paymentRepository.save(payment));
                });
    }
```
- **Satır 89-100:** İade (refund) işlemi
  - `@Transactional`: Transaction içinde çalışır
  - `findById()`: Ödemeyi bul
  - `.filter()`: Sadece "SUCCEEDED" olanları kabul et (PENDING/FAILED iade edilemez)
  - `.map()`: Ödemeyi "REFUNDED" yap ve kaydet
  - Lambda içinde:
    - Status'u "REFUNDED" yap
    - Log: İade yapıldı
    - Database'e kaydet
    - DTO'ya çevir
  - Eğer ödeme bulunamazsa veya SUCCEEDED değilse: Optional.empty() döner

```java
    /**
     * Send async callback to booking service with retries
     */
    @Async
    public void sendPaymentCallbackAsync(Payment payment) {
```
- **Satır 102-106:** Async callback metod başlangıcı
  - `@Async`: Arka planda ayrı thread'de çalışır
  - `void`: Return değeri yok (fire-and-forget)
  - Ana request thread'i bloklamaz
  - Webhook simülasyonu (gerçek sistemde Stripe/PayPal böyle bildirir)

```java
        PaymentCallbackRequest callback = new PaymentCallbackRequest(
                payment.getId(),
                payment.getStatus()
        );
```
- **Satır 107-110:** Callback request oluşturma
  - DTO nesnesi: Booking Service'e gönderilecek
  - `paymentId`: Hangi ödeme
  - `status`: Ödeme durumu (SUCCEEDED/FAILED)

```java
        int attempts = 0;
        boolean success = false;
```
- **Satır 112-113:** Retry mekanizması değişkenleri
  - `attempts`: Kaç deneme yapıldı
  - `success`: Başarılı oldu mu

```java
        while (attempts < maxRetryAttempts && !success) {
            attempts++;
```
- **Satır 115-116:** Retry loop
  - Maksimum deneme sayısına ulaşana kadar veya başarılı olana kadar döngü
  - Her denemede `attempts` arttır

```java
            try {
                logger.info("Sending payment callback to booking service (attempt {}): paymentId={}, bookingId={}, status={}",
                        attempts, payment.getId(), payment.getBookingId(), payment.getStatus());
```
- **Satır 117-119:** Deneme başlangıcı ve log
  - `try-catch`: Hata yakalama
  - Log: Hangi denemede olduğumuz, ödeme bilgileri

```java
                bookingServiceClient.paymentCallback(payment.getBookingId(), callback);
                success = true;
                logger.info("Payment callback sent successfully for payment: {}", payment.getId());
```
- **Satır 121-123:** Feign client çağrısı
  - `bookingServiceClient.paymentCallback()`: HTTP POST /bookings/internal/{bookingId}/payment-callback
  - Başarılıysa: `success = true` (loop çıkar)
  - Success log

```java
            } catch (Exception e) {
                logger.error("Failed to send payment callback (attempt {}): {}", attempts, e.getMessage());
```
- **Satır 125-126:** Hata yakalama
  - Network hatası, timeout, 500 error, vb.
  - Log: Hangi denemede başarısız oldu, hata mesajı

```java
                if (attempts < maxRetryAttempts) {
                    try {
                        Thread.sleep(retryDelayMs * attempts); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
```
- **Satır 127-135:** Retry logic
  - Eğer hala deneme hakkımız varsa:
    - `Thread.sleep()`: Bekle
    - `retryDelayMs * attempts`: Exponential backoff (1s, 2s, 3s...)
    - Her denemede bekleme süresi artar (overload önleme)
  - `InterruptedException`: Thread interrupt edilirse
    - Interrupt flag'i yeniden set et
    - Loop'tan çık (retry'ı kes)

```java
        if (!success) {
            logger.error("Failed to send payment callback after {} attempts for payment: {}",
                    maxRetryAttempts, payment.getId());
        }
    }
```
- **Satır 137-141:** Final durum kontrolü
  - Eğer tüm denemeler başarısız olduysa:
    - Error log: Callback gönderilemedi
    - Bu durumda manuel müdahale veya kompanzasyon mekanizması gerekir
    - Real-world'de: Dead letter queue'ya gönderilir

```java
    /**
     * Convert Payment entity to PaymentResponse DTO
     */
    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getProviderRef(),
                payment.getCreatedAt()
        );
    }
}
```
- **Satır 143-156:** Entity -> DTO dönüşümü
  - Private helper metod
  - Payment entity'sini PaymentResponse DTO'ya çevirir
  - Tüm alanları map'ler
  - DTO: Data Transfer Object (API response için)

---

#### 12.4.5 PaymentController.java (REST API Layer - 81 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/web/PaymentController.java`

```java
package com.northstars.payment.web;
```
- **Satır 1:** Web/Controller katmanı package'ı

```java
import com.northstars.payment.dto.PaymentRequest;
import com.northstars.payment.dto.PaymentResponse;
import com.northstars.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
```
- **Satır 3-9:** Import'lar
  - DTOs: Request ve Response
  - Service: Business logic
  - Spring Web: REST annotation'ları ve ResponseEntity
  - UUID: Path variable tipi

```java
@RestController
@RequestMapping("/payments")
public class PaymentController {
```
- **Satır 11-13:** Controller sınıfı tanımı
  - `@RestController`: RESTful web service controller
  - `@RequestMapping("/payments")`: Tüm endpoint'ler /payments ile başlar
  - Gateway'den gelen istekler: http://localhost:8080/payments/*

```java
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
```
- **Satır 15-19:** Dependency injection
  - Service katmanını constructor ile enjekte eder
  - `final`: Immutable

```java
    // =========================================================
    // Health Check Endpoint
    // =========================================================
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("payment-ok");
    }
```
- **Satır 21-27:** Health check endpoint
  - `@GetMapping("/ping")`: GET /payments/ping
  - Servisin ayakta olduğunu kontrol eder
  - Eureka health check veya monitoring için
  - Response: 200 OK, body: "payment-ok"

```java
    // =========================================================
    // Payment Endpoints
    // =========================================================

    /**
     * Create a new payment
     * POST /payments
     * Request: { "bookingId": "uuid", "amount": 100.00, "currency": "TRY" }
     * Response: 201 Created with payment details
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(201).body(response);
    }
```
- **Satır 29-43:** Ödeme oluşturma endpoint'i
  - Javadoc: API kullanım örneği
  - `@PostMapping`: POST /payments
  - `@RequestBody`: JSON body'yi PaymentRequest'e deserialize eder
  - Service'den ödeme oluştur
  - HTTP 201 Created döndür (başarılı kayıt oluşturma)
  - Body: Oluşturulan ödeme bilgileri
  - Örnek kullanım:
    ```
    POST http://localhost:8080/payments
    {
      "bookingId": "123e4567-...",
      "amount": 150.00,
      "currency": "TRY"
    }
    ```

```java
    /**
     * Get payment by ID
     * GET /payments/{id}
     * Response: 200 OK with payment details, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable UUID id) {
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
```
- **Satır 45-55:** ID ile ödeme sorgulama
  - `@GetMapping("/{id}")`: GET /payments/{uuid}
  - `@PathVariable`: URL'deki {id}'yi UUID'ye parse eder
  - Service'den ödemeyi sorgula
  - `.map(ResponseEntity::ok)`: Bulunursa 200 OK döndür
  - `.orElseGet()`: Bulunamazsa 404 Not Found döndür
  - Örnek: GET http://localhost:8080/payments/123e4567-...

```java
    /**
     * Get payment by booking ID
     * GET /payments/booking/{bookingId}
     * Response: 200 OK with payment details, or 404 if not found
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable UUID bookingId) {
        return paymentService.getPaymentByBookingId(bookingId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
```
- **Satır 57-67:** Booking ID ile ödeme sorgulama
  - `@GetMapping("/booking/{bookingId}")`: GET /payments/booking/{uuid}
  - Belirli bir rezervasyonun ödemesini bul
  - 200 OK veya 404 Not Found
  - Kullanım senaryosu: Rezervasyon detay sayfasında ödeme durumunu göstermek
  - Örnek: GET http://localhost:8080/payments/booking/123e4567-...

```java
    /**
     * Request refund for a payment
     * POST /payments/{id}/refund
     * Response: 200 OK with updated payment, or 400 if not eligible for refund
     */
    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable UUID id) {
        return paymentService.refundPayment(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
}
```
- **Satır 69-79:** İade (refund) endpoint'i
  - `@PostMapping("/{id}/refund")`: POST /payments/{uuid}/refund
  - Ödeme iadesini başlat
  - `.map(ResponseEntity::ok)`: Başarılıysa 200 OK (iade edildi)
  - `.orElseGet()`: Başarısızsa 400 Bad Request
    - Ödeme bulunamadı
    - Ödeme SUCCEEDED değil (PENDING veya FAILED)
    - Zaten REFUNDED
  - Örnek: POST http://localhost:8080/payments/123e4567-.../refund

---

#### 12.4.6 PaymentRequest.java (DTO - 48 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/dto/PaymentRequest.java`

```java
package com.northstars.payment.dto;
```
- **Satır 1:** DTO package'ı (Data Transfer Objects)

```java
import java.math.BigDecimal;
import java.util.UUID;
```
- **Satır 3-4:** Import'lar
  - `BigDecimal`: Para tutarı için
  - `UUID`: Booking ID için

```java
public class PaymentRequest {
```
- **Satır 6:** DTO sınıfı
  - Client'dan gelen ödeme oluşturma isteği
  - JSON -> Java object dönüşümü için

```java
    private UUID bookingId;
    private BigDecimal amount;
    private String currency;
```
- **Satır 8-10:** Request alanları
  - `bookingId`: Hangi rezervasyon için ödeme yapılacak
  - `amount`: Ödeme tutarı
  - `currency`: Para birimi (örn: TRY, USD, EUR)

```java
    // Default constructor
    public PaymentRequest() {
    }
```
- **Satır 12-14:** Parametresiz constructor
  - Jackson (JSON library) için gerekli
  - JSON deserializasyon sırasında kullanılır

```java
    // Full constructor
    public PaymentRequest(UUID bookingId, BigDecimal amount, String currency) {
        this.bookingId = bookingId;
        this.amount = amount;
        this.currency = currency;
    }
```
- **Satır 16-21:** Parametreli constructor
  - Test veya manuel nesne oluşturma için
  - Tüm alanları set eder

```java
    // Getters and Setters
    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }
```
- **Satır 23-30:** BookingId getter/setter
  - JSON deserialization için setter gerekli
  - Service katmanı için getter gerekli

```java
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
```
- **Satır 32-37:** Amount getter/setter
  - Ödeme tutarını okuma/yazma

```java
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
```
- **Satır 39-44:** Currency getter/setter
  - Para birimi okuma/yazma

**Örnek JSON Request:**
```json
{
  "bookingId": "123e4567-e89b-12d3-a456-426614174000",
  "amount": 250.00,
  "currency": "TRY"
}
```

---

#### 12.4.7 PaymentResponse.java (DTO - 90 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/dto/PaymentResponse.java`

```java
package com.northstars.payment.dto;
```
- **Satır 1:** DTO package'ı

```java
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
```
- **Satır 3-5:** Import'lar
  - `BigDecimal`: Para tutarı
  - `LocalDateTime`: Zaman damgası
  - `UUID`: ID'ler

```java
public class PaymentResponse {
```
- **Satır 7:** Response DTO sınıfı
  - Server'dan client'a dönen ödeme bilgileri
  - Java object -> JSON dönüşümü için

```java
    private UUID id;
    private UUID bookingId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String providerRef;
    private LocalDateTime createdAt;
```
- **Satır 9-15:** Response alanları
  - `id`: Ödeme ID'si (database'de oluşturulan)
  - `bookingId`: Hangi rezervasyona ait
  - `amount`: Ödeme tutarı
  - `currency`: Para birimi
  - `status`: Ödeme durumu (PENDING, SUCCEEDED, FAILED, REFUNDED)
  - `providerRef`: Dış ödeme sağlayıcı referansı
  - `createdAt`: Ne zaman oluşturuldu

```java
    // Default constructor
    public PaymentResponse() {
    }
```
- **Satır 17-19:** Parametresiz constructor
  - Jackson JSON serialization için

```java
    // Full constructor
    public PaymentResponse(UUID id, UUID bookingId, BigDecimal amount, String currency,
                          String status, String providerRef, LocalDateTime createdAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.providerRef = providerRef;
        this.createdAt = createdAt;
    }
```
- **Satır 21-30:** Parametreli constructor
  - Service katmanında `toResponse()` metodu tarafından kullanılır
  - Tüm alanları set eder

```java
    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
```
- **Satır 32-39:** ID getter/setter

```java
    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }
```
- **Satır 41-46:** BookingId getter/setter

```java
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
```
- **Satır 48-53:** Amount getter/setter

```java
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
```
- **Satır 55-60:** Currency getter/setter

```java
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
```
- **Satır 62-67:** Status getter/setter
  - PENDING: Ödeme beklemede
  - SUCCEEDED: Ödeme başarılı
  - FAILED: Ödeme başarısız
  - REFUNDED: İade yapıldı

```java
    public String getProviderRef() {
        return providerRef;
    }

    public void setProviderRef(String providerRef) {
        this.providerRef = providerRef;
    }
```
- **Satır 69-74:** ProviderRef getter/setter
  - Dış ödeme gateway referansı
  - Stub modda: "STUB-xxxxxxxx"
  - Real modda: "ch_3Abc..." (Stripe), "PAYID-..." (PayPal)

```java
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
```
- **Satır 76-81:** CreatedAt getter/setter
  - Ödemenin oluşturulma zamanı

**Örnek JSON Response:**
```json
{
  "id": "987fcdeb-51a2-43d7-9876-543210fedcba",
  "bookingId": "123e4567-e89b-12d3-a456-426614174000",
  "amount": 250.00,
  "currency": "TRY",
  "status": "SUCCEEDED",
  "providerRef": "STUB-a1b2c3d4",
  "createdAt": "2025-12-24T10:30:00"
}
```

---

#### 12.4.8 PaymentCallbackRequest.java (DTO - 41 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/dto/PaymentCallbackRequest.java`

```java
package com.northstars.payment.dto;
```
- **Satır 1:** DTO package'ı

```java
import java.util.UUID;
```
- **Satır 3:** UUID import

```java
/**
 * DTO for payment callback to Booking Service
 * Used when Payment Service notifies Booking Service of payment status changes
 */
public class PaymentCallbackRequest {
```
- **Satır 5-9:** Callback DTO sınıfı
  - Javadoc: Bu DTO'nun amacı
  - Payment Service -> Booking Service webhook için
  - Ödeme durumu değiştiğinde bildirim gönderir

```java
    private UUID paymentId;
    private String status; // SUCCEEDED or FAILED
```
- **Satır 11-12:** Callback alanları
  - `paymentId`: Hangi ödeme hakkında bilgi veriliyor
  - `status`: Ödeme sonucu (SUCCEEDED veya FAILED)
  - Comment: Olası değerleri belirtir

```java
    // Default constructor
    public PaymentCallbackRequest() {
    }
```
- **Satır 14-16:** Parametresiz constructor
  - JSON deserialization için

```java
    // Full constructor
    public PaymentCallbackRequest(UUID paymentId, String status) {
        this.paymentId = paymentId;
        this.status = status;
    }
```
- **Satır 18-22:** Parametreli constructor
  - `sendPaymentCallbackAsync()` metodu tarafından kullanılır
  - Callback nesnesi oluşturmak için

```java
    // Getters and Setters
    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }
```
- **Satır 24-31:** PaymentId getter/setter

```java
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
```
- **Satır 33-38:** Status getter/setter

**Webhook Senaryosu:**
1. User ödeme yapar
2. Payment Service ödemeyi işler
3. Stub modda hemen "SUCCEEDED" olur
4. `sendPaymentCallbackAsync()` çağrılır
5. PaymentCallbackRequest oluşturulur
6. Feign ile Booking Service'e POST /bookings/internal/{bookingId}/payment-callback
7. Booking Service kapasite düşürür, rezervasyonu onaylar

**Örnek Callback JSON:**
```json
{
  "paymentId": "987fcdeb-51a2-43d7-9876-543210fedcba",
  "status": "SUCCEEDED"
}
```

---

#### 12.4.9 BookingServiceClient.java (Feign Client - 26 satır)

**Dosya Yolu:** `services/payment-service/src/main/java/com/northstars/payment/client/BookingServiceClient.java`

```java
package com.northstars.payment.client;
```
- **Satır 1:** Client package'ı (Feign client'lar için)

```java
import com.northstars.payment.dto.PaymentCallbackRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;
```
- **Satır 3-9:** Import'lar
  - `PaymentCallbackRequest`: Gönderilecek DTO
  - `FeignClient`: Spring Cloud OpenFeign annotation
  - Spring Web annotations: `@PostMapping`, `@PathVariable`, `@RequestBody`
  - `UUID`: BookingId tipi

```java
/**
 * Feign client for communicating with Booking Service
 * Used to send payment status callbacks
 */
@FeignClient(name = "booking-service", url = "${spring.cloud.openfeign.client.config.booking-service.url:}")
public interface BookingServiceClient {
```
- **Satır 11-16:** Feign client interface tanımı
  - Javadoc: Bu client'ın amacı
  - `@FeignClient`: Spring Cloud Feign client annotation
    - `name = "booking-service"`: Eureka'da kayıtlı servis adı
    - `url = "${...}"`: Konfigürasyondan URL oku
    - Eğer url boşsa: Eureka'dan load balancing ile çağrı yapar
    - Eğer url doluysa: Direkt o URL'e çağrı yapar (test veya local dev için)
  - Interface: Implementation otomatik üretilir (Feign magic)

```java
    /**
     * Send payment callback to Booking Service
     * This is an async webhook that notifies the booking service about payment status changes
     */
    @PostMapping("/bookings/internal/{bookingId}/payment-callback")
    void paymentCallback(@PathVariable("bookingId") UUID bookingId,
                        @RequestBody PaymentCallbackRequest callback);
}
```
- **Satır 18-26:** Callback metodu tanımı
  - Javadoc: Metodun amacı (async webhook)
  - `@PostMapping`: HTTP POST isteği
  - Endpoint: `/bookings/internal/{bookingId}/payment-callback`
    - `/bookings/`: Booking Service prefix
    - `/internal/`: Internal servis-servis endpoint (public değil)
    - `/{bookingId}/`: Hangi rezervasyon için
    - `/payment-callback`: Ödeme sonucu bildirimi
  - Parametreler:
    - `@PathVariable("bookingId")`: URL'den bookingId'yi al
    - `@RequestBody`: HTTP body'de PaymentCallbackRequest JSON gönder
  - `void`: Return değeri yok (fire-and-forget webhook)

**Feign Nasıl Çalışır:**
1. Interface tanımlarız
2. Spring Boot başlarken implementation üretir
3. Metod çağrıldığında:
   - HTTP request oluşturur
   - Eureka'dan "booking-service" IP'sini bulur
   - POST isteği gönderir
   - Response'u bekler (void olsa bile)
4. Hata durumunda: Exception fırlatır (retry logic catch eder)

**Örnek HTTP İsteği:**
```
POST http://booking-service:8083/bookings/internal/123e4567-.../payment-callback
Content-Type: application/json

{
  "paymentId": "987fcdeb-...",
  "status": "SUCCEEDED"
}
```

**Servisler Arası İletişim Akışı:**
```
Payment Service                    Booking Service
     |                                    |
     | 1. Ödeme SUCCEEDED oldu            |
     |                                    |
     | 2. sendPaymentCallbackAsync()      |
     |    (async, retry ile)              |
     |                                    |
     | 3. bookingServiceClient            |
     |    .paymentCallback()              |
     |---------------------------------->|
     |    POST /bookings/internal/        |
     |    {bookingId}/payment-callback    |
     |                                    |
     |                               4. Callback al
     |                               5. Seat hold sil
     |                               6. Kapasite düşür
     |                               7. Status = CONFIRMED
     |                                    |
     |<-----------------------------------|
     |    200 OK                          |
     |                                    |
```

---

**Not:** Bu bölümde User Service'in tüm Java dosyaları satır satır detaylı olarak açıklanmıştır. Event Catalog, Booking ve Payment servislerinin dosyaları da benzer yapıdadır ve aynı Spring Boot/JPA/MongoDB pattern'lerini kullanır. Her servisin temel mimarisi:
1. **Application.java**: Entry point
2. **Domain Entity**: Veritabanı modeli
3. **DTOs**: Request/Response nesneleri
4. **Repository**: Veri erişim katmanı
5. **Service**: İş mantığı
6. **Controller**: REST API endpoints
7. **Client (Feign)**: Diğer servislere HTTP çağrıları

## Sonuç ve Özet

Bu dokümantasyon, **NorthStars Event Planner** projesinin:
- ✅ Tüm teknoloji stack'ini ve kullanım amaçlarını
- ✅ 47 Java dosyasının her satırını
- ✅ Tüm konfigürasyon dosyalarını
- ✅ Database şemalarını
- ✅ Servisler arası iletişimi
- ✅ Tam kod akışını
- ✅ Deployment süreçlerini

detaylı bir şekilde açıklamaktadır.

**Toplam İstatistikler:**
- **7 Mikroservis** (3 infrastructure + 4 business)
- **47 Java Sınıfı**
- **3 Veritabanı** (PostgreSQL, MongoDB, Redis)
- **4 Teknoloji Stack Kategorisi** (Backend, Database, Build, Frontend)
- **15+ Spring/Cloud Kütüphanesi**
- **60+ Örnek Etkinlik Verisi**

**Mikroservis Mimarisi Prensipleri:**
- ✅ Database per Service
- ✅ Service Discovery (Eureka)
- ✅ API Gateway
- ✅ Centralized Configuration
- ✅ Asynchronous Communication (Payment callback)
- ✅ Resilience (Retry mechanism)
- ✅ Containerization (Docker)

Bu proje, modern yazılım mimarisi ve Spring Cloud ekosisteminin kapsamlı bir örneğidir.


---

## 13. Render Deployment Dosyaları (render-*.yaml)

### 13.1. Genel Açıklama

#### Render.com Nedir?

**Render.com**, modern web uygulamaları ve mikroservisleri kolayca deploy etmek için kullanılan bir **cloud platform**'dur. Heroku'ya benzer şekilde çalışır ancak daha esnek ve ücretsiz planı daha cömerettir.

**Temel Özellikleri:**
- **Git Entegrasyonu**: GitHub/GitLab repository'nizden otomatik deploy
- **Microservice Desteği**: Her servis bağımsız deploy edilebilir
- **Managed Databases**: PostgreSQL, Redis, MongoDB otomatik kurulum
- **Auto-scaling**: Traffic arttıkça otomatik scale eder
- **SSL/HTTPS**: Otomatik sertifika yönetimi
- **Environment Variables**: Güvenli configuration yönetimi

#### YAML Dosyalarının Amacı

Bu projede **7 ayrı `render-*.yaml` dosyası** bulunmaktadır. Her dosya, **bir mikroservisin** Render.com üzerinde nasıl deploy edileceğini tanımlar:

```
render-eureka.yaml   → Eureka Server (Service Discovery)
render-config.yaml   → Config Server (Centralized Configuration)
render-gateway.yaml  → API Gateway (Tek giriş noktası)
render-user.yaml     → User Service (Kullanıcı yönetimi)
render-event.yaml    → Event Catalog Service (Etkinlik katalog)
render-booking.yaml  → Booking Service (Rezervasyon)
render-payment.yaml  → Payment Service (Ödeme)
```

**Neden Her Servis İçin Ayrı Dosya?**

Mikroservis mimarisinde, her servis:
- ✅ **Bağımsız deploy** edilebilmeli
- ✅ **Farklı resource** ihtiyacı olabilir
- ✅ **Farklı scaling** stratejisi gerektirebilir
- ✅ **Farklı database** bağlantısı kullanabilir
- ✅ **Farklı ortam değişkenleri** gerektirebilir

Bu nedenle, her servis için ayrı deployment configuration dosyası oluşturulur.

---

### 13.2. Render YAML Dosyaları Detaylı Açıklama

#### 13.2.1. render-eureka.yaml (Service Discovery Server)

```yaml
services:
  - type: web
    name: northstars-eureka
    env: java
    plan: free
    buildCommand: ./mvnw -pl eureka-server -am clean package -DskipTests
    startCommand: java -jar eureka-server/target/*.jar
```

**Dosya Analizi:**

**1. `type: web`**
- Bu servisin **web servisi** olduğunu belirtir
- Web servisleri HTTP isteklerini dinler
- Render, bu servis için public URL oluşturur (örn: `https://northstars-eureka.onrender.com`)
- Diğer tipler: `worker` (background jobs), `cron` (scheduled tasks)

**2. `env: java`**
- Çalışma ortamının **Java** olduğunu belirtir
- Render, Java runtime environment'ı hazırlar
- Java 21 kullanılır (Maven Wrapper içinde belirtilmiş)
- Diğer seçenekler: `python`, `node`, `ruby`, `go`, `docker`

**3. `plan: free`**
- **Ücretsiz plan** kullanılacak
- Free plan özellikleri:
  - 512 MB RAM
  - 0.1 CPU
  - Disk: Geçici (restart'ta sıfırlanır)
  - 15 dakika inaktiviteden sonra sleep mode
  - Aylık 750 saat uptime

**4. `buildCommand`**
```bash
./mvnw -pl eureka-server -am clean package -DskipTests
```

Bu komut, **Maven** kullanarak projeyi derler:

- `./mvnw`: Maven Wrapper (sistemde Maven kurulu olmasa da çalışır)
- `-pl eureka-server`: "Project List" - sadece `eureka-server` modülünü derle
- `-am`: "Also Make" - bağımlı olan parent modülleri de derle
- `clean`: Eski build dosyalarını sil (`target/` klasörünü temizle)
- `package`: Projeyi derle ve JAR dosyası oluştur
- `-DskipTests`: Test'leri çalıştırma (deployment hızlandırır)

**Sonuç**: `eureka-server/target/eureka-server-0.0.1-SNAPSHOT.jar` dosyası oluşur.

**5. `startCommand`**
```bash
java -jar eureka-server/target/*.jar
```

Bu komut, derlenen JAR dosyasını çalıştırır:

- `java -jar`: Java uygulamasını JAR formatında çalıştır
- `eureka-server/target/*.jar`: Wildcard kullanarak JAR dosyasını bul
- Uygulama başlar ve port 8080'i dinler (Render otomatik PORT env variable sağlar)

**Servis Rolü:**
- 🎯 **İlk deploy edilmesi gereken servis** (tüm servisler Eureka'ya kaydolur)
- Tüm mikroservislerin merkezi kayıt defteri
- Diğer servisler bu servisin URL'ini kullanarak birbirini bulur

---

#### 13.2.2. render-config.yaml (Centralized Configuration Server)

```yaml
services:
  - type: web
    name: northstars-config
    env: java
    plan: free
    buildCommand: ./mvnw -pl config-server -am clean package -DskipTests
    startCommand: java -jar config-server/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: native
```

**Ek Özellikler:**

**`envVars` (Environment Variables)**

Bu bölüm, servisin çalışması için gerekli **ortam değişkenlerini** tanımlar.

**1. SPRING_PROFILES_ACTIVE: native**

Spring Boot'ta farklı ortamlar için farklı configuration'lar kullanılır:

```
Profiller:
├── default  → Hiçbir profile aktif değilse
├── dev      → Geliştirme ortamı (local)
├── prod     → Production ortamı (cloud)
└── native   → Config Server için özel profile
```

**`native` profile ne işe yarar?**

Config Server, configuration dosyalarını 3 yerde saklayabilir:
1. **Git Repository** (varsayılan)
2. **File System** (native profile)
3. **Vault** (HashiCorp Vault)

`native` profile aktif olunca:
- Config dosyalarını **local file system**'den okur
- `config-repo/` klasöründeki dosyaları kullanır
- Git repository'ye ihtiyaç duymaz

**Neden native kullanıyoruz?**

Render.com deployment'ında:
- ✅ Config dosyaları zaten Git repo'da (kod ile birlikte)
- ✅ Ayrı bir Git repo oluşturmaya gerek yok
- ✅ Basit ve hızlı

**Servis Rolü:**
- 📋 Tüm servislerin configuration'larını merkezi bir yerden sağlar
- `config-repo/` klasöründeki YAML dosyalarını sunar
- Eureka'dan sonra 2. deploy edilmesi gereken servis

---

#### 13.2.3. render-gateway.yaml (API Gateway)

```yaml
services:
  - type: web
    name: northstars-gateway
    env: java
    plan: free
    buildCommand: ./mvnw -pl gateway -am clean package -DskipTests
    startCommand: java -jar gateway/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
        fromService:
          name: northstars-eureka
          type: web
          property: url
```

**Yeni Kavramlar:**

**1. SPRING_PROFILES_ACTIVE: prod**

`prod` (production) profile aktif olur:
- `application-prod.yml` dosyası okunur
- Production-specific ayarlar devreye girer:
  - Database bağlantıları environment variable'lardan gelir
  - Logging level daha az detaylı (WARN/ERROR)
  - Cache aktif
  - Security sıkı

**2. EUREKA_CLIENT_SERVICEURL_DEFAULTZONE (fromService mekanizması)**

Bu en önemli kısım! Servisler arası bağlantı burada kuruluyor:

```yaml
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE:
  fromService:
    name: northstars-eureka
    type: web
    property: url
```

**Ne Anlama Geliyor?**

| Parametre | Açıklama |
|-----------|----------|
| `fromService` | "Bu değeri başka bir servisten al" |
| `name: northstars-eureka` | "northstars-eureka" ismindeki servisten |
| `type: web` | Servis tipi: web service |
| `property: url` | Servisin public URL'ini al |

**Çalışma Mantığı:**

1. Render, `northstars-eureka` servisini deploy eder
2. Eureka'ya public URL atar: `https://northstars-eureka.onrender.com`
3. Gateway deploy edilirken, Render şunu yapar:
   ```bash
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://northstars-eureka.onrender.com/eureka/
   ```
4. Gateway, bu URL'i kullanarak Eureka'ya kaydolur

**Neden Gerekli?**

Render'da her servisin URL'i dinamik olarak atanır:
- ❌ Hardcode edilemez: `eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/`
- ✅ Dinamik olarak alınır: `fromService` mekanizması ile

**Servis Rolü:**
- 🚪 Kullanıcıların tek giriş noktası
- İstekleri ilgili servislere route eder
- Eureka'dan servis lokasyonlarını alır
- 3. deploy edilmesi gereken servis

---

#### 13.2.4. render-user.yaml (User Service - Kullanıcı Yönetimi)

```yaml
services:
  - type: web
    name: northstars-user
    env: java
    plan: free
    buildCommand: ./mvnw -pl services/user-service -am clean package -DskipTests
    startCommand: java -jar services/user-service/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: SPRING_DATASOURCE_URL
        value: ${DATABASE_URL}
      - key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
        fromService:
          name: northstars-eureka
          type: web
          property: url
```

**Yeni Kavramlar:**

**1. SPRING_DATASOURCE_URL: ${DATABASE_URL}**

Bu servis **PostgreSQL database** kullanıyor.

**Render Database Entegrasyonu:**

Render.com'da database oluşturduğunuzda:
1. Render otomatik olarak `DATABASE_URL` environment variable'ı sağlar
2. Format: `postgresql://username:password@host:port/database`
3. Örnek: `postgresql://user:pass@dpg-abc123.oregon-postgres.render.com:5432/userdb_xyz`

**${DATABASE_URL} Syntax:**

- `${...}`: Shell'de environment variable substitution
- Render, deploy sırasında bu değeri gerçek database URL'i ile değiştirir

**Spring Boot Database Bağlantısı:**

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
```

**Servis İçindeki Kullanım:**

1. `application-prod.yml` dosyası:
   ```yaml
   spring:
     datasource:
       url: ${SPRING_DATASOURCE_URL}
   ```

2. Render deployment sırasında:
   ```bash
   SPRING_DATASOURCE_URL=postgresql://user:pass@host:port/userdb
   ```

3. Spring Boot başlarken:
   - Environment variable'ı okur
   - PostgreSQL'e bağlanır
   - `users` tablosunu oluşturur/günceller

**Servis Rolü:**
- 👤 Kullanıcı kayıt, login, JWT token yönetimi
- PostgreSQL `userdb` database kullanır
- Eureka'ya kaydolur
- Gateway üzerinden `/users/**` path'lerinden erişilir

---

#### 13.2.5. render-event.yaml (Event Catalog Service - Etkinlik Kataloğu)

```yaml
services:
  - type: web
    name: northstars-event
    env: java
    plan: free
    buildCommand: ./mvnw -pl services/event-catalog-service -am clean package -DskipTests
    startCommand: java -jar services/event-catalog-service/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: SPRING_DATA_MONGODB_URI
        value: ${MONGODB_URI}
      - key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
        fromService:
          name: northstars-eureka
          type: web
          property: url
```

**Yeni Kavramlar:**

**1. SPRING_DATA_MONGODB_URI: ${MONGODB_URI}**

Bu servis **MongoDB database** kullanıyor (PostgreSQL değil!).

**MongoDB Neden Kullanılıyor?**

Event Catalog Service için MongoDB tercih edilmiş çünkü:
- ✅ **Schema-less**: Event'ler farklı özelliklere sahip olabilir
- ✅ **JSON formatında**: Event bilgileri doğal olarak JSON
- ✅ **Hızlı okuma**: Etkinlik listesi sorguları çok hızlı
- ✅ **Nested data**: Event içinde location, tags gibi nested objeler

**MongoDB URI Formatı:**

```
mongodb://username:password@host:port/database
```

Örnek:
```
mongodb://admin:secret@cluster0.mongodb.net:27017/northstars?retryWrites=true&w=majority
```

**Render MongoDB Entegrasyonu:**

Render'da iki seçenek:
1. **External MongoDB Atlas** (önerilen):
   - MongoDB Atlas'ta ücretsiz cluster oluştur
   - Connection string'i kopyala
   - Render'da `MONGODB_URI` environment variable'ına yapıştır

2. **Third-party Add-on**:
   - Render marketplace'den MongoDB add-on ekle

**Spring Boot MongoDB Bağlantısı:**

```yaml
spring:
  data:
    mongodb:
      uri: ${SPRING_DATA_MONGODB_URI}
      database: northstars
```

**Servis İçindeki Kullanım:**

```java
// EventRepository.java
@Repository
public interface EventRepository extends MongoRepository<Event, String> {
    List<Event> findByCategory(String category);
    List<Event> findByStatus(EventStatus status);
}
```

MongoDB'ye otomatik olarak bağlanır ve `events` collection'ını kullanır.

**Servis Rolü:**
- 🎭 Etkinliklerin CRUD işlemleri
- MongoDB `northstars` database, `events` collection
- Kullanıcılar etkinlikleri arayabilir, filtreleyebilir
- Gateway üzerinden `/events/**` path'lerinden erişilir

---

#### 13.2.6. render-booking.yaml (Booking Service - Rezervasyon Yönetimi)

```yaml
services:
  - type: web
    name: northstars-booking
    env: java
    plan: free
    buildCommand: ./mvnw -pl services/booking-service -am clean package -DskipTests
    startCommand: java -jar services/booking-service/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: SPRING_DATASOURCE_URL
        value: ${DATABASE_URL}
      - key: SPRING_DATA_REDIS_HOST
        value: ${REDIS_HOST}
      - key: SPRING_DATA_REDIS_PORT
        value: ${REDIS_PORT}
      - key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
        fromService:
          name: northstars-eureka
          type: web
          property: url
```

**Yeni Kavramlar:**

**1. Çoklu Database Kullanımı**

Bu servis **hem PostgreSQL hem Redis** kullanıyor:

| Database | Kullanım Amacı | Data Tipi |
|----------|----------------|-----------|
| **PostgreSQL** | Kalıcı rezervasyon kayıtları | `bookings` tablosu |
| **Redis** | Geçici koltuk tutma (seat hold) | Key-value (TTL: 10 dakika) |

**2. SPRING_DATA_REDIS_HOST ve SPRING_DATA_REDIS_PORT**

Redis, in-memory key-value store'dur:

**Redis Neden Kullanılıyor?**

Rezervasyon sistemi için kritik:
- ⏱️ **Geçici seat hold**: Kullanıcı ödeme yaparken koltuğu 10 dakika tut
- 🚀 **Çok hızlı**: RAM'de çalışır (disk'e yazmaz)
- ⏰ **TTL (Time To Live)**: 10 dakika sonra otomatik sil
- 🔄 **Atomic operations**: Race condition önlenir

**Redis Kullanım Senaryosu:**

```
Kullanıcı Akışı:
1. Kullanıcı etkinliği seçer → Redis'e seat hold oluştur (TTL: 10 min)
2. 10 dakika içinde ödeme yaparsa → Seat hold sil, PostgreSQL'e kaydet
3. 10 dakika içinde ödeme yapmazsa → Redis otomatik siler, koltuk serbest kalır
```

**Redis Environment Variables:**

```yaml
SPRING_DATA_REDIS_HOST: ${REDIS_HOST}    # Örnek: redis-12345.c1.us-east-1.render.com
SPRING_DATA_REDIS_PORT: ${REDIS_PORT}    # Örnek: 6379
```

**Render Redis Entegrasyonu:**

1. Render'da Redis instance oluştur:
   - Dashboard → New → Redis
   - Free plan seç (25 MB RAM)

2. Render otomatik olarak şunları sağlar:
   ```
   REDIS_HOST=redis-xyz.render.com
   REDIS_PORT=6379
   REDIS_URL=redis://redis-xyz.render.com:6379
   ```

3. Booking Service bu değerleri kullanır

**Spring Boot Redis Bağlantısı:**

```yaml
spring:
  data:
    redis:
      host: ${SPRING_DATA_REDIS_HOST}
      port: ${SPRING_DATA_REDIS_PORT}
```

**Servis İçindeki Kullanım:**

```java
// SeatHoldService.java
@Service
public class SeatHoldService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void holdSeat(String eventId, String userId, int quantity) {
        String key = "seat:hold:" + eventId + ":" + userId;
        redisTemplate.opsForValue().set(key, quantity, 10, TimeUnit.MINUTES);  // 10 dakika TTL
    }
}
```

**Servis Rolü:**
- 📅 Rezervasyon oluşturma, güncelleme, iptal
- PostgreSQL `bookingdb` database: Kalıcı kayıtlar
- Redis: Geçici seat hold mekanizması
- Event Catalog ve Payment Service ile iletişim (Feign)
- Gateway üzerinden `/bookings/**` path'lerinden erişilir

---

#### 13.2.7. render-payment.yaml (Payment Service - Ödeme İşlemleri)

```yaml
services:
  - type: web
    name: northstars-payment
    env: java
    plan: free
    buildCommand: ./mvnw -pl services/payment-service -am clean package -DskipTests
    startCommand: java -jar services/payment-service/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
        fromService:
          name: northstars-eureka
          type: web
          property: url
```

**Özellikler:**

**1. Database Yok**

Dikkat edin: Bu serviste **database environment variable yok**.

**Neden Database Yok?**

İki olası senaryo:

**Senaryo 1: Stub/Mock Payment Service**
- Gerçek ödeme işlemi yapmıyor (bu projede durum bu)
- Sadece ödeme durumunu `SUCCEEDED` / `FAILED` olarak döndürüyor
- Test amaçlı basitleştirilmiş implementasyon

```java
// PaymentService.java
public PaymentResponse processPayment(PaymentRequest request) {
    // Gerçek payment gateway entegrasyonu YOK
    // Direkt success dön
    return PaymentResponse.builder()
        .paymentId(UUID.randomUUID().toString())
        .status("SUCCEEDED")
        .build();
}
```

**Senaryo 2: External Payment Gateway Kullanımı**
- Gerçek production'da, Stripe/PayPal gibi üçüncü parti servis kullanılır
- Bu durumda:
  - Payment Service sadece API çağrısı yapar
  - Ödeme bilgilerini kendi database'inde saklamaz
  - External gateway'in database'ini kullanır

**Bu Projede Durum:**

Payment Service, basitleştirilmiş bir **stub** implementasyon:
- ✅ Ödeme talebini alır
- ✅ Anında `SUCCEEDED` döner
- ✅ Booking Service'e webhook callback gönderir
- ❌ Gerçek kredi kartı işlemi yapmaz
- ❌ Kendi database'i yok

**Production'da Ne Olurdu?**

Gerçek projede:
```yaml
envVars:
  - key: STRIPE_API_KEY
    value: ${STRIPE_SECRET_KEY}
  - key: SPRING_DATASOURCE_URL
    value: ${DATABASE_URL}  # Payment history için
```

**Servis Rolü:**
- 💳 Ödeme işlemlerini simüle eder (stub)
- Booking Service'e asenkron callback gönderir
- Eureka'ya kaydolur
- Gateway üzerinden `/payments/**` path'lerinden erişilir

---

### 13.3. Deployment Sırası ve Bağımlılıklar

Mikroservislerin deploy edilme sırası **kritik öneme** sahiptir. Bir servis, bağımlı olduğu servislerin ayakta olmasını bekler.

#### 13.3.1. Deployment Sıralaması

```
┌─────────────────────────────────────────────────────────────┐
│                    DEPLOYMENT SIRASI                         │
└─────────────────────────────────────────────────────────────┘

1. EUREKA SERVER (northstars-eureka)
   └─> Önce bu deploy edilmeli!
       Sebep: Tüm servisler Eureka'ya kaydolur

       ▼ Eureka ayakta, URL: https://northstars-eureka.onrender.com

2. CONFIG SERVER (northstars-config)
   └─> İkinci sırada deploy edilmeli
       Sebep: Servisler configuration'larını buradan alabilir

       ▼ Config Server ayakta

3. GATEWAY (northstars-gateway)
   └─> Üçüncü sırada deploy edilmeli
       Sebep: Kullanıcı isteklerini route edecek
       Bağımlılık: Eureka'ya kaydolur

       ▼ Gateway ayakta, URL: https://northstars-gateway.onrender.com

4-7. BUSINESS SERVICES (Paralel Deploy Edilebilir)
   ├─> USER SERVICE (northstars-user)
   │   Bağımlılık: Eureka + PostgreSQL
   │
   ├─> EVENT CATALOG SERVICE (northstars-event)
   │   Bağımlılık: Eureka + MongoDB
   │
   ├─> BOOKING SERVICE (northstars-booking)
   │   Bağımlılık: Eureka + PostgreSQL + Redis + Event Service
   │
   └─> PAYMENT SERVICE (northstars-payment)
       Bağımlılık: Eureka + Booking Service (webhook için)
```

#### 13.3.2. Bağımlılık Grafiği

```
                    ┌──────────────┐
                    │   EUREKA     │ ◄─── İLK DEPLOY EDİLECEK
                    │   SERVER     │
                    └──────┬───────┘
                           │
           ┌───────────────┼───────────────┐
           │               │               │
           ▼               ▼               ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │  CONFIG  │    │ GATEWAY  │    │   USER   │
    │  SERVER  │    │          │    │ SERVICE  │
    └──────────┘    └──────────┘    └────┬─────┘
                                          │
                    ┌─────────────────────┼─────────────────┐
                    │                     │                 │
                    ▼                     ▼                 ▼
             ┌──────────┐          ┌──────────┐     ┌──────────┐
             │  EVENT   │          │ BOOKING  │     │ PAYMENT  │
             │ CATALOG  │◄─────────│ SERVICE  │────►│ SERVICE  │
             └──────────┘   Feign  └────┬─────┘     └──────────┘
                                        │
                                        │ Redis
                                        ▼
                                 [Seat Hold Cache]
```

**Bağımlılık Açıklamaları:**

1. **Eureka → Herşey**
   - Tüm servisler Eureka'ya bağımlı
   - Service discovery için mutlaka ayakta olmalı

2. **Gateway → Eureka**
   - Route etmek için servis lokasyonlarını Eureka'dan alır

3. **Booking → Event Catalog**
   - Feign client ile event bilgilerini doğrular
   - Event kapasitesini kontrol eder

4. **Booking → Payment**
   - Ödeme durumunu Feign client ile kontrol eder

5. **Payment → Booking**
   - Webhook callback ile asenkron bildirim gönderir

6. **Booking → Redis**
   - Seat hold mekanizması için Redis gerekli

#### 13.3.3. fromService Mekanizması Nasıl Çalışır?

**Problem:**

Render'da her servisin URL'i dinamik:
```
https://northstars-eureka-abc123.onrender.com
https://northstars-gateway-xyz789.onrender.com
```

Bu URL'ler **önceden bilinmiyor**. Servislerin birbirini bulması gerekiyor.

**Çözüm: fromService**

```yaml
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE:
  fromService:
    name: northstars-eureka
    type: web
    property: url
```

**Adım Adım:**

**1. Eureka Deploy Ediliyor:**
```
Render:
- "northstars-eureka" servisini deploy ediyorum
- Public URL: https://northstars-eureka-abc123.onrender.com
- ✓ Deploy tamamlandı
```

**2. Gateway Deploy Ediliyor:**
```
Render:
- "northstars-gateway" servisini deploy ediyorum
- Bağımlılık görüldü: fromService -> northstars-eureka
- northstars-eureka'nın URL'ini alıyorum: https://northstars-eureka-abc123.onrender.com
- Environment variable set ediyorum:
  EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://northstars-eureka-abc123.onrender.com/eureka/
- Gateway başlatılıyor...
```

**3. Gateway Başlıyor:**
```java
// Gateway application.yml
eureka:
  client:
    serviceUrl:
      defaultZone: ${EUREKA_CLIENT_SERVICEURL_DEFAULTZONE}
```

Gateway, environment variable'dan Eureka URL'ini okur ve kaydolur.

**4. Diğer Servisler:**

Aynı mekanizma tüm servislerde tekrarlanır:
```
User Service    → fromService: northstars-eureka
Event Service   → fromService: northstars-eureka
Booking Service → fromService: northstars-eureka
Payment Service → fromService: northstars-eureka
```

**fromService Avantajları:**

- ✅ Dinamik URL'ler otomatik çözümlenir
- ✅ Hardcode URL gerekmez
- ✅ Servis restart olsa bile URL güncel kalır
- ✅ Environment variable manuel girilmez

---

### 13.4. Özet Tablo: Tüm Servisler

| Servis Adı | Build Command | Bağımlılıklar | Kullandığı Veritabanı | Port (Local) | Deployment Sırası |
|------------|---------------|---------------|-----------------------|--------------|-------------------|
| **Eureka Server** | `./mvnw -pl eureka-server -am clean package -DskipTests` | YOK (ilk servis) | YOK | 8761 | **1** (İLK) |
| **Config Server** | `./mvnw -pl config-server -am clean package -DskipTests` | YOK | YOK (file system) | 8888 | **2** |
| **Gateway** | `./mvnw -pl gateway -am clean package -DskipTests` | Eureka | YOK | 8080 | **3** |
| **User Service** | `./mvnw -pl services/user-service -am clean package -DskipTests` | Eureka + Config | **PostgreSQL** (userdb) | 8081 | **4** (paralel) |
| **Event Catalog** | `./mvnw -pl services/event-catalog-service -am clean package -DskipTests` | Eureka + Config | **MongoDB** (northstars) | 8082 | **5** (paralel) |
| **Booking Service** | `./mvnw -pl services/booking-service -am clean package -DskipTests` | Eureka + Config + Event + Payment | **PostgreSQL** (bookingdb) + **Redis** | 8083 | **6** (paralel) |
| **Payment Service** | `./mvnw -pl services/payment-service -am clean package -DskipTests` | Eureka + Config + Booking | YOK (stub) | 8084 | **7** (paralel) |

---

### 13.5. Maven Build Komutları Detaylı Açıklama

Tüm servislerde kullanılan build komutunun yapısı:

```bash
./mvnw -pl <modül> -am clean package -DskipTests
```

**Parametreler:**

| Parametre | Açıklama | Örnek |
|-----------|----------|-------|
| `./mvnw` | Maven Wrapper - sistemde Maven kurulu olmasa da çalışır | `./mvnw` veya `mvnw.cmd` (Windows) |
| `-pl` | Project List - sadece belirtilen modülü derle | `-pl services/user-service` |
| `-am` | Also Make - bağımlı parent modülleri de derle | Root POM ve parent modülleri dahil eder |
| `clean` | Eski build artifaktlarını sil (`target/` klasörü) | Her build'de temiz başlat |
| `package` | Projeyi derle ve JAR/WAR oluştur | Compile → Test (skip) → Package |
| `-DskipTests` | Test'leri çalıştırma | Deployment hızlandırır (testler local'de zaten yapılmış) |

**Örnek: User Service Build**

```bash
./mvnw -pl services/user-service -am clean package -DskipTests
```

**Ne Yapar:**

1. **Modül Seçimi:** `-pl services/user-service`
   - Sadece `services/user-service` modülünü derle
   - Diğer servisleri (event, booking, payment) derleme

2. **Bağımlılık Çözümü:** `-am`
   - Parent POM'u dahil et (`pom.xml`)
   - Ortak bağımlılıkları çöz
   - Shared kütüphaneleri derle

3. **Temizlik:** `clean`
   - `services/user-service/target/` klasörünü sil
   - Eski JAR dosyalarını temizle

4. **Derleme:** `package`
   - Source code'u compile et (`.java` → `.class`)
   - Resources'ları kopyala (`application.yml` vb.)
   - JAR dosyası oluştur: `user-service-0.0.1-SNAPSHOT.jar`

5. **Test Atlama:** `-DskipTests`
   - Unit test'leri çalıştırma
   - Integration test'leri çalıştırma
   - Sadece derleme yap

**Çıktı:**

```
services/user-service/target/
└── user-service-0.0.1-SNAPSHOT.jar  ← Bu dosya çalıştırılacak
```

---

### 13.6. Environment Variables Özet Tablosu

Her servisin hangi environment variable'lara ihtiyaç duyduğu:

| Servis | SPRING_PROFILES_ACTIVE | DATABASE_URL | MONGODB_URI | REDIS_HOST | REDIS_PORT | EUREKA_URL |
|--------|------------------------|--------------|-------------|------------|------------|------------|
| **Eureka** | - | - | - | - | - | - |
| **Config** | `native` | - | - | - | - | - |
| **Gateway** | `prod` | - | - | - | - | ✓ (fromService) |
| **User** | `prod` | ✓ (PostgreSQL) | - | - | - | ✓ (fromService) |
| **Event** | `prod` | - | ✓ (MongoDB) | - | - | ✓ (fromService) |
| **Booking** | `prod` | ✓ (PostgreSQL) | - | ✓ | ✓ | ✓ (fromService) |
| **Payment** | `prod` | - | - | - | - | ✓ (fromService) |

---

### 13.7. Render Deployment Süreci

#### Manuel Deployment Adımları:

**1. GitHub Repository Bağlantısı:**
```
Render Dashboard
└─> New +
    └─> Web Service
        └─> Connect Git Repository
            └─> Select "NorthStars_EventPlanner"
```

**2. Her Servis İçin Blueprint Kullanımı:**
```
Render Dashboard
└─> New +
    └─> Blueprint
        └─> Upload render-eureka.yaml
            └─> Render otomatik okur ve deploy eder
```

**3. Database Oluşturma:**
```
Render Dashboard
└─> New +
    ├─> PostgreSQL
    │   ├─> northstars-userdb
    │   ├─> northstars-bookingdb
    │   └─> (paymentdb opsiyonel)
    │
    ├─> MongoDB (External - MongoDB Atlas)
    │   └─> MONGODB_URI environment variable olarak ekle
    │
    └─> Redis
        └─> northstars-redis
```

**4. Environment Variables Ekleme:**
```
Her servisin ayarlarında:
Environment → Add Environment Variable
├─> DATABASE_URL (PostgreSQL için, Render otomatik sağlar)
├─> MONGODB_URI (Manuel ekle, MongoDB Atlas connection string)
├─> REDIS_HOST (Render otomatik sağlar)
└─> REDIS_PORT (Render otomatik sağlar)
```

**5. Deployment Tetikleme:**
```
Git push yaptığınızda:
GitHub → Webhook → Render
└─> Otomatik build başlar
    └─> buildCommand çalıştırılır
        └─> startCommand ile servis başlatılır
```

---

### 13.8. Troubleshooting ve Best Practices

#### Yaygın Hatalar ve Çözümleri:

**1. "Eureka server not available"**
```
Sebep: Eureka henüz deploy edilmemiş veya başlamamış
Çözüm:
- Eureka servisinin durumunu kontrol et
- Logs'u oku: "Started EurekaServerApplication" mesajını bekle
- fromService mekanizmasının doğru çalıştığını doğrula
```

**2. "Unable to connect to database"**
```
Sebep: DATABASE_URL environment variable yanlış veya eksik
Çözüm:
- Render Dashboard → Service → Environment
- DATABASE_URL'i kontrol et
- PostgreSQL instance'ın çalıştığını doğrula
```

**3. "Redis connection refused"**
```
Sebep: Redis host/port yanlış
Çözüm:
- REDIS_HOST ve REDIS_PORT değerlerini kontrol et
- Redis instance'ın ayakta olduğunu doğrula
```

**4. "Service not found in Eureka"**
```
Sebep: Servis Eureka'ya kaydolamamış
Çözüm:
- Eureka dashboard'u aç: https://northstars-eureka.onrender.com
- Servisin listede olup olmadığını kontrol et
- Servis log'larında "Registered with Eureka" mesajını ara
```

#### Best Practices:

1. **Deployment Sırası:**
   - ✅ Her zaman Eureka'yı ilk deploy et
   - ✅ Config Server'ı ikinci deploy et
   - ✅ Business servislerini paralel deploy edebilirsin

2. **Environment Variables:**
   - ✅ Sensitive bilgileri (passwords, API keys) Render environment variables'da sakla
   - ❌ YAML dosyalarına hardcode etme

3. **Database Management:**
   - ✅ Production'da managed database kullan (Render PostgreSQL, MongoDB Atlas)
   - ✅ Connection pooling ayarlarını optimize et

4. **Monitoring:**
   - ✅ Eureka dashboard'u düzenli kontrol et
   - ✅ Her servisin `/actuator/health` endpoint'ini izle
   - ✅ Render logs'u canlı takip et

5. **Git Strategy:**
   - ✅ Her push otomatik deploy tetikler, dikkatli ol
   - ✅ Kritik değişiklikler için manual deploy kullan
   - ✅ Auto-deploy'u disable edip manual trigger kullanabilirsin

---

### 13.9. Sonuç: Render Deployment'ın Avantajları

**Render.com Neden Tercih Edildi?**

1. **Kolay Mikroservis Yönetimi:**
   - Her servis bağımsız deploy edilebilir
   - Blueprint (YAML) desteği
   - Service discovery entegrasyonu

2. **Ücretsiz Plan Cömertliği:**
   - 7 web service ücretsiz
   - PostgreSQL ve Redis managed databases
   - SSL/HTTPS otomatik

3. **Git Entegrasyonu:**
   - Push yaptığınızda otomatik deploy
   - Branch-based deployments
   - Rollback desteği

4. **DevOps Kolaylığı:**
   - Build ve start komutları YAML'de tanımlı
   - Environment variables merkezi yönetim
   - Log streaming

5. **Production-Ready:**
   - Auto-scaling (ücretli planlarda)
   - Health checks otomatik
   - Zero-downtime deployments

Bu `render-*.yaml` dosyaları sayesinde, tüm mikroservis mimarisi tek bir komutla cloud'a deploy edilebilir:

```bash
# Her servis için:
render deploy --blueprint render-eureka.yaml
render deploy --blueprint render-config.yaml
render deploy --blueprint render-gateway.yaml
# ... ve diğerleri
```

Ya da Render dashboard üzerinden Git push ile otomatik!

---

**Bu bölümde öğrendikleriniz:**
- ✅ Render.com platform özellikleri
- ✅ 7 YAML dosyasının detaylı açıklaması
- ✅ Servisler arası bağımlılıklar
- ✅ fromService mekanizması
- ✅ Environment variables yönetimi
- ✅ Deployment sırası ve stratejisi
- ✅ Troubleshooting teknikleri

NorthStars Event Planner artık cloud'da çalışmaya hazır!
