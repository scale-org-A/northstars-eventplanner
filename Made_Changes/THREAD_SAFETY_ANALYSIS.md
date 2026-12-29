# Thread-Safety Analizi: Kapasite Kontrolü

## 🔍 MEVCUT DURUM ANALİZİ

### ✅ Booking Service Tarafı (İYİ)

**1. Redis Distributed Lock:**
```java
lockAcquired = redisTemplate.opsForValue().setIfAbsent(...)
```
- ✅ Atomic operation
- ✅ Sadece bir thread lock alabilir
- ✅ Distributed sistemlerde çalışır

**2. Transaction Isolation:**
```java
@Transactional(isolation = Isolation.SERIALIZABLE)
```
- ✅ En yüksek isolation level
- ✅ Race condition önlenir

**3. Database Constraint:**
```sql
CONSTRAINT uk_user_event_active UNIQUE (user_id, event_id)
```
- ✅ Database seviyesinde koruma

**4. Kapasite Kontrolü:**
```java
long confirmedCount = bookingRepository.countByEventIdAndStatus(...)
if (confirmedCount >= event.getCapacity()) { ... }
```
- ✅ Lock içinde yapılıyor
- ✅ Double-check locking pattern

### ❌ Event Catalog Service Tarafı (SORUNLU)

**Mevcut Implementasyon:**
```java
public Optional<Event> decrementCapacity(String id) {
    return eventRepository.findById(id)
        .filter(event -> event.getCapacity() > 0)
        .map(event -> {
            event.setCapacity(event.getCapacity() - 1);
            return eventRepository.save(event);
        });
}
```

**PROBLEMLER:**
1. ❌ **Read-Modify-Write Pattern** (Race condition riski)
2. ❌ **@Transactional yok** (MongoDB'de transaction desteği var ama kullanılmamış)
3. ❌ **Atomic operation yok** (MongoDB'nin `$inc` operator'ü kullanılmamış)

**Race Condition Senaryosu:**
```
Thread A: findById() → capacity = 1 ✅
Thread B: findById() → capacity = 1 ✅
Thread A: setCapacity(0) → save() ✅
Thread B: setCapacity(0) → save() ✅
SONUÇ: capacity = 0 (olması gereken: -1 veya hata)
```

---

## ✅ ÇÖZÜM ÖNERİLERİ

### 1. Event Catalog Service'de Atomic Operation (ÖNERİLEN)

**MongoDB'de Atomic Decrement:**
```java
@Autowired
private MongoTemplate mongoTemplate;

public Optional<Event> decrementCapacity(String id) {
    Query query = new Query(Criteria.where("_id").is(id)
        .and("capacity").gt(0)); // capacity > 0 kontrolü
    
    Update update = new Update().inc("capacity", -1); // Atomic decrement
    
    FindAndModifyOptions options = new FindAndModifyOptions()
        .returnNew(true); // Yeni değeri döndür
    
    Event updated = mongoTemplate.findAndModify(
        query, update, options, Event.class);
    
    return Optional.ofNullable(updated);
}
```

**Avantajlar:**
- ✅ Atomic operation (MongoDB seviyesinde)
- ✅ Race condition yok
- ✅ Tek sorguda işlem

### 2. Booking Service'de Ekstra Kontrol (MEVCUT)

**Şu anki implementasyon zaten iyi:**
- Redis lock var
- Transaction isolation var
- Database constraint var
- Double-check locking var

**Ancak Event Catalog Service'deki sorun nedeniyle:**
- `decrementCapacity()` çağrısı başarısız olabilir
- Ama booking zaten oluşturulmuş olabilir

### 3. İyileştirme: Retry Mekanizması

**Booking Service'de:**
```java
// Decrement event capacity with retry
int maxRetries = 3;
for (int i = 0; i < maxRetries; i++) {
    try {
        eventCatalogClient.decrementCapacity(b.getEventId());
        break; // Success
    } catch (Exception e) {
        if (i == maxRetries - 1) {
            logger.error("Failed to decrement capacity after {} retries", maxRetries);
            // Rollback booking or mark for manual review
        } else {
            Thread.sleep(100); // Wait before retry
        }
    }
}
```

---

## 📊 SONUÇ

### Booking Service: ✅ THREAD-SAFE
- Redis lock ✅
- Transaction isolation ✅
- Database constraint ✅
- Double-check locking ✅

### Event Catalog Service: ❌ THREAD-SAFE DEĞİL
- Atomic operation yok ❌
- Read-modify-write pattern ❌
- Transaction yok ❌

### ÖNERİ:
1. **Kısa vadede:** Booking Service'de retry mekanizması ekle
2. **Uzun vadede:** Event Catalog Service'de atomic operation kullan (MongoDB `$inc`)

---

## 🔧 ÖNERİLEN DEĞİŞİKLİKLER

### Booking Service'de (Bizim Sorumluluğumuz):
- ✅ Mevcut implementasyon yeterli
- ⚠️ Event Catalog Service'deki sorun için retry eklenebilir

### Event Catalog Service'de (Başka Ekip):
- ❌ Atomic operation kullanılmalı
- ❌ MongoDB `$inc` operator kullanılmalı
- ❌ Transaction eklenebilir

