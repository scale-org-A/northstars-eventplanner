# 🚀 Postman ile NorthStars Event Planner Test Etme Rehberi

## 📥 1. Postman Collection'ı İçe Aktar

### Adım 1: Postman'i Aç
- Postman Desktop uygulamasını aç (https://www.postman.com/downloads/)

### Adım 2: Collection'ı İçe Aktar
1. Sol üstteki **"Import"** butonuna tıkla
2. **"Choose Files"** seç
3. `NorthStars-Postman-Collection.json` dosyasını seç
4. **"Import"** tıkla

✅ **"NorthStars Event Planner API"** collection'ı sol panelde görünecek!

---

## 🔧 2. Environment Oluştur (Opsiyonel ama Önerilen)

### Otomatik Değişken Kaydı İçin:

1. Sol üstten **"Environments"** seç
2. **"+"** tıkla → **"Blank Environment"**
3. İsim ver: `NorthStars Local`
4. Şu değişkenleri ekle:

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| `jwt_token` | | |
| `userId` | | |
| `eventId` | | |
| `bookingId` | | |
| `paymentId` | | |

5. **"Save"** tıkla
6. Sağ üstten environmenti **"NorthStars Local"** olarak seç

> **Not:** Bu değişkenler API yanıtlarından otomatik olarak kaydedilecek!

---

## ✅ 3. Backend'in Çalıştığını Kontrol Et

### Health Check Testleri (Folder 1):

Sırayla çalıştır:

1. **Eureka Dashboard** → `http://localhost:8761`
   - ✅ Beklenen: Eureka UI sayfası

2. **User Service Health** → `http://localhost:8080/users/ping`
   - ✅ Beklenen: `user-ok`

3. **Event Catalog Health** → `http://localhost:8080/events/ping`
   - ✅ Beklenen: `event-catalog-ok`

4. **Booking Service Health** → `http://localhost:8080/bookings/ping`
   - ✅ Beklenen: `booking-ok`

5. **Payment Service Health** → `http://localhost:8080/payments/ping`
   - ✅ Beklenen: `payment-ok`

> **Tüm servisler "ok" dönmeli!** Değilse backend başlatılmamış demektir.

---

## 🧪 4. Manuel Test Senaryoları

### Senaryo A: Kullanıcı Kaydı ve Login

#### 1. Kullanıcı Oluştur
**Request:** `POST http://localhost:8080/users/register`

**Body (JSON):**
```json
{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
}
```

**Beklenen Yanıt:** `201 Created`
```json
{
    "id": "uuid-buraya-gelecek",
    "username": "testuser",
    "email": "test@example.com",
    "roles": ["USER"],
    "createdAt": "2026-01-13T..."
}
```

> 💡 **userId** otomatik olarak environment'a kaydedildi!

---

#### 2. Login Ol
**Request:** `POST http://localhost:8080/users/login`

**Body (JSON):**
```json
{
    "username": "testuser",
    "password": "password123"
}
```

**Beklenen Yanıt:** `200 OK`
```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 3600
}
```

> 💡 **jwt_token** otomatik olarak environment'a kaydedildi!

---

### Senaryo B: Event Oluşturma ve Yayınlama

#### 3. Event Oluştur (Authorization Gerekli)
**Request:** `POST http://localhost:8080/api/events`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "title": "Spring Boot Workshop",
    "description": "Learn Spring Boot microservices architecture",
    "category": "workshop",
    "location": "Istanbul",
    "date": "2025-12-31T18:00:00",
    "capacity": 100,
    "price": 50.0
}
```

**Beklenen Yanıt:** `201 Created`
```json
{
    "id": "event-uuid-buraya-gelecek",
    "title": "Spring Boot Workshop",
    "status": "DRAFT",
    ...
}
```

> 💡 **eventId** otomatik olarak environment'a kaydedildi!

---

#### 4. Event'i Yayınla
**Request:** `PATCH http://localhost:8080/api/events/{{eventId}}/publish`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Beklenen Yanıt:** `200 OK` - Status artık "PUBLISHED"

---

#### 5. Tüm Event'leri Listele
**Request:** `GET http://localhost:8080/api/events?page=0&size=20`

**Beklenen Yanıt:** `200 OK` - Event listesi

---

### Senaryo C: Rezervasyon ve Ödeme

#### 6. Rezervasyon Oluştur
**Request:** `POST http://localhost:8080/bookings`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "eventId": "{{eventId}}",
    "userId": "{{userId}}"
}
```

**Beklenen Yanıt:** `201 Created`
```json
{
    "id": "booking-uuid",
    "userId": "...",
    "eventId": "...",
    "status": "PENDING",
    "paymentId": null,
    "createdAt": "..."
}
```

> 💡 **bookingId** otomatik olarak environment'a kaydedildi!

---

#### 7. Ödeme Yap
**Request:** `POST http://localhost:8080/payments`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
```

**Body (JSON):**
```json
{
    "bookingId": "{{bookingId}}",
    "amount": 50.0,
    "currency": "TRY"
}
```

**Beklenen Yanıt:** `201 Created`
```json
{
    "id": "payment-uuid",
    "bookingId": "...",
    "amount": 50.0,
    "currency": "TRY",
    "status": "SUCCEEDED",
    "providerRef": "STUB-..."
}
```

> 💡 **paymentId** otomatik olarak environment'a kaydedildi!

---

#### 8. Rezervasyon Durumunu Kontrol Et
**Request:** `GET http://localhost:8080/bookings/{{bookingId}}`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Beklenen Yanıt:** `200 OK`
```json
{
    "id": "booking-uuid",
    "status": "CONFIRMED",  // ← Ödeme sonrası otomatik CONFIRMED olur
    "paymentId": "payment-uuid",
    ...
}
```

---

### Senaryo D: Admin Dashboard (Admin Kullanıcı Gerekli)

#### Admin Kullanıcı Oluşturma:
1. Önce normal kullanıcı oluştur (Register)
2. PostgreSQL'de role'ü güncelle:
   ```sql
   UPDATE users SET roles = 'ADMIN' WHERE username = 'testuser';
   ```
3. Tekrar login ol (yeni JWT al)

#### 9. Admin İstatistikleri - Users
**Request:** `GET http://localhost:8080/users/admin/stats`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Beklenen Yanıt:** `200 OK`
```json
{
    "totalUsers": 5
}
```

---

#### 10. Admin İstatistikleri - Events
**Request:** `GET http://localhost:8080/api/events/admin/stats`

**Beklenen Yanıt:**
```json
{
    "totalEvents": 10,
    "publishedEvents": 7
}
```

---

#### 11. Admin İstatistikleri - Bookings
**Request:** `GET http://localhost:8080/bookings/admin/stats`

**Beklenen Yanıt:**
```json
{
    "totalBookings": 25,
    "confirmedBookings": 20
}
```

---

#### 12. Tüm Kullanıcıları Listele (Admin)
**Request:** `GET http://localhost:8080/users`

**Headers:**
```
Authorization: Bearer {{jwt_token}}
```

**Beklenen Yanıt:** Tüm kullanıcıların listesi

---

## 🎯 5. Complete Flow (Otomatik Test)

**"6. Complete Flow"** folder'ını kullan - tüm adımları sırayla çalıştır:

1. ✅ Register
2. ✅ Login (JWT kaydedilir)
3. ✅ Create Event (EventID kaydedilir)
4. ✅ Publish Event
5. ✅ Create Booking (BookingID kaydedilir)
6. ✅ Create Payment (PaymentID kaydedilir)
7. ✅ Verify Booking (Status CONFIRMED olmalı)

> **Hepsini sırayla çalıştır ve her adımın başarılı olduğunu gör!**

---

## 📊 6. Collection Runner ile Otomatik Test

### Tüm Flow'u Otomatik Çalıştır:

1. Collection'a sağ tık → **"Run collection"**
2. **"6. Complete Flow"** folder'ını seç
3. **"Run NorthStars Event Planner API"** tıkla
4. ✅ Tüm testler yeşil olmalı!

---

## 🐛 7. Hata Çözümleri

### Hata: "Could not get response"
- ✅ Backend servislerin çalıştığından emin ol
- ✅ `./start-services-quick.sh` çalıştır
- ✅ Health check'leri test et

### Hata: "401 Unauthorized"
- ✅ Login request'ini yeniden çalıştır
- ✅ JWT token'ın environment'a kaydedildiğinden emin ol
- ✅ Authorization header'ının `Bearer {{jwt_token}}` olduğunu kontrol et

### Hata: "404 Not Found"
- ✅ URL'nin doğru olduğunu kontrol et
- ✅ Event Catalog için: `/api/events` (başında /api var!)
- ✅ Diğer servisler için: `/users`, `/bookings`, `/payments`

### Hata: "400 Bad Request"
- ✅ Body'deki JSON'un doğru formatta olduğunu kontrol et
- ✅ Gerekli fieldların dolu olduğunu kontrol et
- ✅ UUID'lerin doğru kaydedildiğini kontrol et

### Hata: "409 Conflict" (Duplicate)
- ✅ Farklı bir username/email kullan
- ✅ Kullanıcı zaten kayıtlı olabilir

---

## 💡 8. İpuçları

### Environment Değişkenlerini Manuel Ayarlama:
Eğer otomatik kaydetme çalışmazsa:

1. Response'tan değeri kopyala
2. Environment → Edit
3. Variable'ı manuel olarak yapıştır
4. Save

### JWT Token'ı Manuel Kopyalama:
Login response'undan `token` değerini kopyala ve Authorization header'ında kullan:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Response'ları Kaydetme:
- Önemli yanıtları kaydetmek için: Response → Save as Example

---

## 🎉 Başarı!

Artık tüm API'leri Postman ile test edebilirsin!

**Sıradaki adımlar:**
1. ✅ Health check'leri çalıştır
2. ✅ User registration ve login test et
3. ✅ Event oluştur ve yayınla
4. ✅ Booking ve payment yap
5. ✅ Admin istatistiklerini kontrol et

**Happy Testing!** 🚀
