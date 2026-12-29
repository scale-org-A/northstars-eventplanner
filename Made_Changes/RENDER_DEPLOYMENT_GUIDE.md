# 🚀 NorthStars Event Planner - Render Deployment Rehberi

Bu rehber, NorthStars Event Planner uygulamasını **Render.com** üzerinde deploy etmek için adım adım talimatlar içerir.

---

## 📋 Ön Hazırlık

### 1. Gereksinimler

- ✅ Render.com hesabı (https://render.com/register)
- ✅ GitHub hesabı
- ✅ Projeniz GitHub'da public veya private repo olarak

### 2. Maliyet Planlaması

**Render Free Tier:**
- ✅ Web Services: **Aylık 750 saat** (her servis için)
- ✅ PostgreSQL: **Shared** instance (1 GB depolama)
- ✅ Redis: **Shared** instance (25 MB)
- ⚠️ **ÖNEMLİ:** Free tier servisleri 15 dakika inaktiviteden sonra uyur, ilk istek 30-60 saniye sürebilir

**Tahmini Aylık Maliyet (Free Tier):**
- 7 Web Service (Java): **$0** (free tier dahilinde)
- 1 PostgreSQL Shared: **$0**
- 1 Redis Shared: **$0**
- **TOPLAM: $0** 🎉

**Uyarı:** Tüm servisleri sürekli aktif tutmak isterseniz **Starter Plan** ($7/ay/servis) gerekir.

---

## 🎯 Deployment Stratejisi

### Önerilen Sıralama:

1. **PostgreSQL Database** (önce oluştur)
2. **MongoDB Atlas** (harici - Render'da MongoDB yok)
3. **Redis** (önce oluştur)
4. **Eureka Server** (ilk servis)
5. **Config Server**
6. **API Gateway**
7. **User Service**
8. **Event Catalog Service**
9. **Booking Service**
10. **Payment Service**
11. **Frontend** (Static Site)

---

## 📦 Adım 1: Projeyi GitHub'a Push Et

```bash
# GitHub'da yeni repo oluştur: northstars-event-planner

# Local'de commit ve push
git add .
git commit -m "Prepare for Render deployment"
git branch -M main
git remote add origin https://github.com/KULLANICI_ADI/northstars-event-planner.git
git push -u origin main
```

---

## 🗄️ Adım 2: PostgreSQL Database Oluştur

### 2.1. Render Dashboard'a Git
1. https://dashboard.render.com/
2. **"New +"** → **"PostgreSQL"**

### 2.2. Database Ayarları
- **Name:** `northstars-postgres`
- **Database:** `northstars` (otomatik oluşur)
- **User:** `northstars_user` (otomatik)
- **Region:** `Frankfurt (EU Central)` veya size en yakını
- **PostgreSQL Version:** `16`
- **Plan:** **Free**

### 2.3. Oluştur ve Bilgileri Kaydet
- ✅ **Create Database** tıkla
- 📝 **Internal Database URL** ve **External Database URL**'i kopyala ve kaydet

**Örnek Internal URL:**
```
postgresql://northstars_user:şifre@dpg-xxxxx-a:5432/northstars
```

### 2.4. Birden Fazla Database Gerekli

NorthStars projesi 3 ayrı PostgreSQL database kullanıyor:
- `userdb` - User Service
- `bookingdb` - Booking Service
- `paymentdb` - Payment Service

**Seçenek A: Tek Database, Farklı Schema (Önerilen - Free Tier)**
```sql
-- Render PostgreSQL'e bağlan ve şemaları oluştur
CREATE SCHEMA IF NOT EXISTS userdb;
CREATE SCHEMA IF NOT EXISTS bookingdb;
CREATE SCHEMA IF NOT EXISTS paymentdb;
```

**Seçenek B: 3 Ayrı Database (Paid Plan Gerekir)**
- 3 tane PostgreSQL instance oluştur ($7/ay × 3 = $21/ay)

---

## 🍃 Adım 3: MongoDB Atlas Kurulumu

Render'da MongoDB yok, **MongoDB Atlas** kullanacağız (ücretsiz tier var).

### 3.1. MongoDB Atlas Hesabı Oluştur
1. https://www.mongodb.com/cloud/atlas/register
2. **Free Tier** seç (512 MB)

### 3.2. Cluster Oluştur
1. **Build a Database** → **Free (M0)**
2. **Provider:** AWS
3. **Region:** Frankfurt (EU-CENTRAL-1) veya yakın bölge
4. **Cluster Name:** `northstars-cluster`

### 3.3. Database User Oluştur
1. **Security** → **Database Access** → **Add New Database User**
2. **Username:** `northstars_user`
3. **Password:** Güçlü bir şifre oluştur (kaydet!)
4. **Database User Privileges:** `Read and write to any database`

### 3.4. Network Access
1. **Security** → **Network Access** → **Add IP Address**
2. **Allow Access from Anywhere:** `0.0.0.0/0` (Render servisleri için gerekli)

### 3.5. Connection String Al
1. **Databases** → **Connect** → **Connect your application**
2. **Driver:** Node.js (genel connection string)
3. Connection string'i kopyala:

```
mongodb+srv://northstars_user:<password>@northstars-cluster.xxxxx.mongodb.net/northstars?retryWrites=true&w=majority
```

**ÖNEMLİ:** `<password>` yerine gerçek şifreyi yaz!

---

## 🔴 Adım 4: Redis Oluştur

### 4.1. Render Redis Oluştur
1. Render Dashboard → **"New +"** → **"Redis"**
2. **Name:** `northstars-redis`
3. **Region:** Frankfurt
4. **Plan:** **Free** (25 MB)
5. **Create Redis** tıkla

### 4.2. Connection URL'i Kaydet
- 📝 **Redis URL**'i kopyala ve kaydet

**Örnek:**
```
redis://red-xxxxx:6379
```

---

## 🚀 Adım 5: Servisleri Deploy Et

### 5.1. Eureka Server (İLK SIRA)

1. **"New +"** → **"Web Service"**
2. **Connect Repository:** GitHub reponuzu seçin
3. **Ayarlar:**
   - **Name:** `northstars-eureka`
   - **Region:** Frankfurt
   - **Branch:** `main`
   - **Root Directory:** (boş bırak)
   - **Runtime:** `Java`
   - **Build Command:**
     ```bash
     ./mvnw -pl eureka-server -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar
     ```
   - **Plan:** **Free**

4. **Environment Variables:** (şimdilik yok)

5. **Create Web Service** tıkla

6. ⏳ **Build sürecini izle** (5-10 dakika sürebilir)

7. ✅ Deploy olduktan sonra **URL'i kaydet:**
   ```
   https://northstars-eureka.onrender.com
   ```

---

### 5.2. Config Server

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-config`
   - **Runtime:** `Java`
   - **Build Command:**
     ```bash
     ./mvnw -pl config-server -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   Key: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
   Value: https://northstars-eureka.onrender.com/eureka/
   ```

4. **Create Web Service**

---

### 5.3. API Gateway

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-gateway`
   - **Build Command:**
     ```bash
     ./mvnw -pl gateway -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE = https://northstars-eureka.onrender.com/eureka/

   SPRING_PROFILES_ACTIVE = prod

   JWT_SECRET = northstars-production-secret-key-change-this-to-a-very-long-random-string-min-256-bits
   ```

4. **Create Web Service**

5. ✅ **Gateway URL'i kaydet:**
   ```
   https://northstars-gateway.onrender.com
   ```

---

### 5.4. User Service

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-user`
   - **Build Command:**
     ```bash
     ./mvnw -pl services/user-service -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE = https://northstars-eureka.onrender.com/eureka/

   SPRING_DATASOURCE_URL = postgresql://northstars_user:password@dpg-xxxxx-a:5432/northstars?currentSchema=userdb

   SPRING_DATASOURCE_USERNAME = northstars_user

   SPRING_DATASOURCE_PASSWORD = [PostgreSQL şifresi]

   JWT_SECRET = northstars-production-secret-key-change-this-to-a-very-long-random-string-min-256-bits

   SPRING_JPA_HIBERNATE_DDL_AUTO = update
   ```

   **ÖNEMLİ:** Schema kullanıyorsanız URL'e `?currentSchema=userdb` ekleyin!

4. **Create Web Service**

---

### 5.5. Event Catalog Service

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-event-catalog`
   - **Build Command:**
     ```bash
     ./mvnw -pl services/event-catalog-service -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE = https://northstars-eureka.onrender.com/eureka/

   SPRING_DATA_MONGODB_URI = mongodb+srv://northstars_user:password@northstars-cluster.xxxxx.mongodb.net/northstars?retryWrites=true&w=majority

   JWT_SECRET = northstars-production-secret-key-change-this-to-a-very-long-random-string-min-256-bits
   ```

4. **Create Web Service**

---

### 5.6. Booking Service

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-booking`
   - **Build Command:**
     ```bash
     ./mvnw -pl services/booking-service -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE = https://northstars-eureka.onrender.com/eureka/

   SPRING_DATASOURCE_URL = postgresql://northstars_user:password@dpg-xxxxx-a:5432/northstars?currentSchema=bookingdb

   SPRING_DATASOURCE_USERNAME = northstars_user

   SPRING_DATASOURCE_PASSWORD = [PostgreSQL şifresi]

   SPRING_DATA_REDIS_HOST = red-xxxxx.redis.render.com

   SPRING_DATA_REDIS_PORT = 6379

   SPRING_DATA_REDIS_PASSWORD = [Redis şifresi - varsa]

   SPRING_JPA_HIBERNATE_DDL_AUTO = update
   ```

4. **Create Web Service**

---

### 5.7. Payment Service

1. **"New +"** → **"Web Service"**
2. **Ayarlar:**
   - **Name:** `northstars-payment`
   - **Build Command:**
     ```bash
     ./mvnw -pl services/payment-service -am clean package -DskipTests
     ```
   - **Start Command:**
     ```bash
     java -Xmx512m -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar
     ```

3. **Environment Variables:**
   ```
   EUREKA_CLIENT_SERVICEURL_DEFAULTZONE = https://northstars-eureka.onrender.com/eureka/

   SPRING_DATASOURCE_URL = postgresql://northstars_user:password@dpg-xxxxx-a:5432/northstars?currentSchema=paymentdb

   SPRING_DATASOURCE_USERNAME = northstars_user

   SPRING_DATASOURCE_PASSWORD = [PostgreSQL şifresi]

   SPRING_JPA_HIBERNATE_DDL_AUTO = update
   ```

4. **Create Web Service**

---

### 5.8. Frontend (Static Site)

1. **"New +"** → **"Static Site"**
2. **Ayarlar:**
   - **Name:** `northstars-frontend`
   - **Branch:** `main`
   - **Root Directory:** `frontend`
   - **Build Command:** (boş bırak)
   - **Publish Directory:** `.` (nokta)

3. **Environment Variables:**
   ```
   API_URL = https://northstars-gateway.onrender.com
   ```

4. **Create Static Site**

5. ✅ **Frontend URL:**
   ```
   https://northstars-frontend.onrender.com
   ```

---

## 🔧 Adım 6: Frontend API URL'ini Güncelle

Frontend `api.js` dosyasında API URL'ini değiştir:

```javascript
// frontend/js/api.js
const API = {
    // Production'da Gateway URL'i kullan
    BASE_URL: 'https://northstars-gateway.onrender.com',
    // veya environment variable kullan
    // BASE_URL: window.ENV?.API_URL || 'http://localhost:8080',
    ...
}
```

**Değişikliği commit ve push et:**
```bash
git add frontend/js/api.js
git commit -m "Update API URL for production"
git push origin main
```

Render otomatik olarak yeni deploy yapacak!

---

## ✅ Adım 7: Deployment Kontrolü

### 7.1. Eureka Dashboard'u Kontrol Et
```
https://northstars-eureka.onrender.com
```

**Beklenen:** 4 servis kayıtlı olmalı:
- USER-SERVICE
- EVENT-CATALOG-SERVICE
- BOOKING-SERVICE
- PAYMENT-SERVICE

### 7.2. Health Check Testleri

```bash
# User Service
curl https://northstars-gateway.onrender.com/users/ping
# Beklenen: user-ok

# Event Catalog
curl https://northstars-gateway.onrender.com/events/ping
# Beklenen: event-catalog-ok

# Booking Service
curl https://northstars-gateway.onrender.com/bookings/ping
# Beklenen: booking-ok

# Payment Service
curl https://northstars-gateway.onrender.com/payments/ping
# Beklenen: payment-ok
```

### 7.3. Frontend Testi
1. https://northstars-frontend.onrender.com adresine git
2. Kullanıcı kaydı yap
3. Login ol
4. Event'leri görüntüle

---

## 🐛 Sorun Giderme

### Problem: Servis 502 Bad Gateway Veriyor

**Çözüm:**
1. Logs'u kontrol et: Service → **Logs** sekmesi
2. Build başarılı mı? → **Events** sekmesinde kontrol et
3. Memory yetersiz olabilir → Start command'e `-Xmx512m` ekle

### Problem: Database Bağlantı Hatası

**Çözüm:**
1. Environment variables doğru mu kontrol et
2. PostgreSQL Internal URL kullanıldığından emin ol
3. Schema name doğru mu? (`?currentSchema=userdb`)

### Problem: Servisler Eureka'ya Kayıt Olmuyor

**Çözüm:**
1. `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` doğru URL'e işaret ediyor mu?
2. Eureka servisi çalışıyor mu?
3. Network connectivity var mı?

### Problem: MongoDB Bağlantı Hatası

**Çözüm:**
1. MongoDB Atlas'ta IP whitelist'e `0.0.0.0/0` eklenmiş mi?
2. Connection string'de şifre doğru mu?
3. Database user'ın read/write yetkisi var mı?

### Problem: Free Tier Servisleri Uyuyor

**Çözüm:**
- Bu normal! Free tier 15 dakika inaktiviteden sonra uyur
- İlk istek 30-60 saniye sürebilir
- **Alternatif:** Paid plan'e geç ($7/ay/servis)

### Problem: Build Çok Uzun Sürüyor

**Çözüm:**
1. `-DskipTests` bayrağı ekli mi kontrol et
2. Maven cache'i temizle: `./mvnw clean`
3. İlk build 10-15 dakika sürebilir (normal)

---

## 💰 Maliyet Optimizasyonu

### Strateji 1: Tüm Servisler Free Tier (Önerilen Başlangıç)
- **Maliyet:** $0/ay
- **Dezavantaj:** Servisler uyur, yavaş başlar
- **Uygun:** Development, demo, portfolio

### Strateji 2: Sadece Gateway ve Core Services Paid
- Gateway: $7/ay
- User Service: $7/ay
- Event Catalog: $7/ay
- Diğerleri free
- **Maliyet:** $21/ay

### Strateji 3: Tüm Servisler Paid
- 7 servis × $7 = $49/ay
- PostgreSQL Standard: $7/ay
- Redis Standard: $10/ay
- **Maliyet:** $66/ay

---

## 📊 Deployment Checklist

### Hazırlık:
- [ ] GitHub reposu oluşturuldu
- [ ] Kod push edildi
- [ ] Render hesabı oluşturuldu

### Databases:
- [ ] PostgreSQL oluşturuldu
- [ ] MongoDB Atlas kuruldu
- [ ] Redis oluşturuldu
- [ ] Connection string'ler kaydedildi

### Services (Sırayla):
- [ ] Eureka Server deployed
- [ ] Config Server deployed
- [ ] API Gateway deployed (URL kaydedildi)
- [ ] User Service deployed
- [ ] Event Catalog deployed
- [ ] Booking Service deployed
- [ ] Payment Service deployed
- [ ] Frontend deployed (Static Site)

### Verification:
- [ ] Eureka'da 4 servis görünüyor
- [ ] Health checks çalışıyor
- [ ] Frontend açılıyor
- [ ] User registration çalışıyor
- [ ] Login çalışıyor
- [ ] Event listesi görünüyor

---

## 🎯 Production Best Practices

### 1. Environment Variables
- JWT_SECRET'i güçlü ve benzersiz yap
- Database şifrelerini güçlü seç
- Production'da log level'ı INFO veya WARN yap

### 2. Monitoring
- Render Dashboard'da Metrics'i izle
- Logs'u düzenli kontrol et
- Health checks kur

### 3. Backup
- PostgreSQL otomatik backup yapar
- MongoDB Atlas backup'ı aktif et
- Code her zaman GitHub'da güncel olsun

### 4. SSL/TLS
- Render otomatik HTTPS sağlar
- Custom domain ekleyebilirsin

---

## 🚀 Deployment Tamamlandı!

Artık uygulamanız production'da çalışıyor!

**URL'ler:**
- Frontend: `https://northstars-frontend.onrender.com`
- API Gateway: `https://northstars-gateway.onrender.com`
- Eureka: `https://northstars-eureka.onrender.com`

**Başarılar!** 🎉

---

## 📚 Ek Kaynaklar

- Render Docs: https://render.com/docs
- MongoDB Atlas: https://docs.atlas.mongodb.com/
- Spring Boot on Render: https://render.com/docs/deploy-spring-boot

---

**Son Güncelleme:** 2026-01-13
**Hazırlayan:** Claude AI Assistant
