# Feature Implementation Guide
## Missing Features Implementation Roadmap

Bu dokümanda şu özelliklerin nasıl implement edileceği detaylı olarak açıklanmıştır:
1. User Profile with Edit
2. Admin Dashboard
3. Payment History
4. Event Image Upload
5. Email Notifications
6. Event Categories Management

---

## 1. User Profile with Edit Functionality

### Backend (User Service)

#### 1.1. DTO Oluştur
**File**: `services/user-service/src/main/java/com/northstars/user/dto/UpdateProfileRequest.java`
```java
package com.northstars.user.dto;

public class UpdateProfileRequest {
    private String email;
    private String currentPassword;
    private String newPassword;
    // getters/setters
}
```

#### 1.2. UserService'e Metodlar Ekle
**File**: `services/user-service/src/main/java/com/northstars/user/service/UserService.java`
```java
public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    if (request.getEmail() != null) {
        user.setEmail(request.getEmail());
    }

    if (request.getNewPassword() != null && request.getCurrentPassword() != null) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    }

    return toResponse(userRepository.save(user));
}

public List<UserResponse> getAllUsers() {
    return userRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
}

public void deleteUser(UUID userId) {
    userRepository.deleteById(userId);
}
```

#### 1.3. Controller Endpoint Ekle
**File**: `services/user-service/src/main/java/com/northstars/user/web/UserController.java`
```java
@PutMapping("/{id}")
public ResponseEntity<UserResponse> updateProfile(@PathVariable UUID id,
                                                   @RequestBody UpdateProfileRequest request) {
    return ResponseEntity.ok(userService.updateProfile(id, request));
}

@GetMapping
public ResponseEntity<List<UserResponse>> getAllUsers() {
    return ResponseEntity.ok(userService.getAllUsers());
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
}
```

### Frontend

#### 1.4. API Method Ekle
**File**: `frontend/js/api.js`
```javascript
async updateProfile(userId, profileData) {
    return await this.request(`/users/${userId}`, {
        method: 'PUT',
        body: JSON.stringify(profileData)
    });
}
```

#### 1.5. Profile Page HTML Ekle
**File**: `frontend/index.html` - Add to main section:
```html
<section class="page" id="profile-page">
    <div class="page-header">
        <h1>My Profile</h1>
    </div>
    <div class="profile-container">
        <form id="profile-form">
            <div class="form-group">
                <label>Username</label>
                <input type="text" id="profile-username" readonly>
            </div>
            <div class="form-group">
                <label>Email</label>
                <input type="email" id="profile-email" required>
            </div>
            <div class="form-group">
                <label>Current Password</label>
                <input type="password" id="current-password">
            </div>
            <div class="form-group">
                <label>New Password</label>
                <input type="password" id="new-password">
            </div>
            <button type="submit" class="btn btn-primary">Update Profile</button>
        </form>
    </div>
</section>
```

#### 1.6. Profile Logic Ekle
**File**: `frontend/js/app.js`
```javascript
async loadProfile() {
    if (!API.isLoggedIn()) return;

    const user = API.currentUser;
    document.getElementById('profile-username').value = user.username;
    document.getElementById('profile-email').value = user.email;
}

async handleProfileUpdate(e) {
    e.preventDefault();
    const data = {
        email: document.getElementById('profile-email').value,
        currentPassword: document.getElementById('current-password').value,
        newPassword: document.getElementById('new-password').value
    };

    try {
        await API.updateProfile(API.currentUser.id, data);
        this.showToast('Profile updated successfully', 'success');
    } catch (error) {
        this.showToast('Failed to update profile', 'error');
    }
}
```

---

## 2. Admin Dashboard

### Backend

#### 2.1. Admin Stats DTO
**File**: `services/user-service/src/main/java/com/northstars/user/dto/AdminStatsResponse.java`
```java
package com.northstars.user.dto;

public class AdminStatsResponse {
    private long totalUsers;
    private long totalEvents;
    private long totalBookings;
    private long totalRevenue;
    // getters/setters
}
```

#### 2.2. Admin Endpoints
Her serviste admin endpoint ekle:

**UserService**:
```java
@GetMapping("/admin/stats")
public ResponseEntity<Map<String, Long>> getAdminStats() {
    return ResponseEntity.ok(Map.of("totalUsers", userRepository.count()));
}
```

**EventCatalogService**:
```java
@GetMapping("/admin/stats")
public ResponseEntity<Map<String, Object>> getAdminStats() {
    return ResponseEntity.ok(Map.of(
        "totalEvents", eventRepository.count(),
        "publishedEvents", eventRepository.countByStatus("PUBLISHED")
    ));
}
```

**BookingService**:
```java
@GetMapping("/admin/stats")
public ResponseEntity<Map<String, Object>> getAdminStats() {
    return ResponseEntity.ok(Map.of(
        "totalBookings", bookingRepository.count(),
        "confirmedBookings", bookingRepository.countByStatus("CONFIRMED")
    ));
}
```

**PaymentService**:
```java
@GetMapping("/admin/stats")
public ResponseEntity<Map<String, Object>> getAdminStats() {
    BigDecimal totalRevenue = paymentRepository.findAll().stream()
        .filter(p -> "SUCCEEDED".equals(p.getStatus()))
        .map(Payment::getAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    return ResponseEntity.ok(Map.of(
        "totalPayments", paymentRepository.count(),
        "totalRevenue", totalRevenue
    ));
}
```

### Frontend

#### 2.3. Admin Dashboard HTML
```html
<section class="page" id="admin-page">
    <div class="page-header">
        <h1>Admin Dashboard</h1>
    </div>
    <div class="dashboard-grid">
        <div class="stat-card">
            <h3>Total Users</h3>
            <p class="stat-value" id="stat-users">0</p>
        </div>
        <div class="stat-card">
            <h3>Total Events</h3>
            <p class="stat-value" id="stat-events">0</p>
        </div>
        <div class="stat-card">
            <h3>Total Bookings</h3>
            <p class="stat-value" id="stat-bookings">0</p>
        </div>
        <div class="stat-card">
            <h3>Total Revenue</h3>
            <p class="stat-value" id="stat-revenue">0 TRY</p>
        </div>
    </div>
    <div class="admin-tables">
        <h2>All Users</h2>
        <table id="admin-users-table"></table>
        <h2>All Events</h2>
        <table id="admin-events-table"></table>
    </div>
</section>
```

#### 2.4. Admin Logic
```javascript
async loadAdminDashboard() {
    const [userStats, eventStats, bookingStats, paymentStats, allUsers, allEvents] = await Promise.all([
        API.request('/users/admin/stats'),
        API.request('/events/admin/stats'),
        API.request('/bookings/admin/stats'),
        API.request('/payments/admin/stats'),
        API.request('/users'),
        API.request('/events')
    ]);

    document.getElementById('stat-users').textContent = userStats.totalUsers;
    document.getElementById('stat-events').textContent = eventStats.totalEvents;
    document.getElementById('stat-bookings').textContent = bookingStats.totalBookings;
    document.getElementById('stat-revenue').textContent = paymentStats.totalRevenue + ' TRY';

    // Render tables...
}
```

---

## 3. Payment History Page

### Backend (Payment Service)

#### 3.1. PaymentController'a Endpoint Ekle
```java
@GetMapping("/user/{userId}")
public ResponseEntity<List<PaymentResponse>> getPaymentsByUser(@PathVariable UUID userId) {
    return ResponseEntity.ok(paymentService.getPaymentsByUser(userId));
}
```

#### 3.2. PaymentService'e Method Ekle
```java
public List<PaymentResponse> getPaymentsByUser(UUID userId) {
    // Get all bookings for user, then get payments for those bookings
    // Requires coordination with booking service
    return paymentRepository.findAll().stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
}
```

### Frontend

#### 3.3. Payment History HTML
```html
<section class="page" id="payment-history-page">
    <div class="page-header">
        <h1>Payment History</h1>
    </div>
    <div id="payment-history-list"></div>
</section>
```

#### 3.4. Payment History Logic
```javascript
async loadPaymentHistory() {
    const payments = await API.request(`/payments/user/${API.currentUser.id}`);
    const list = document.getElementById('payment-history-list');
    list.innerHTML = payments.map(p => `
        <div class="payment-card">
            <div>Amount: ${p.amount} ${p.currency}</div>
            <div>Status: ${p.status}</div>
            <div>Date: ${new Date(p.createdAt).toLocaleDateString()}</div>
        </div>
    `).join('');
}
```

---

## 4. Event Image Upload

### Backend

#### 4.1. Dependencies Ekle
**File**: `services/event-catalog-service/pom.xml`
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<!-- For cloud storage -->
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-java-sdk-s3</artifactId>
    <version>1.12.500</version>
</dependency>
```

#### 4.2. Event Entity'ye ImageUrl Ekle
```java
@Entity
public class Event {
    // ... existing fields
    private String imageUrl;
    // getter/setter
}
```

#### 4.3. File Upload Service
```java
@Service
public class FileUploadService {
    public String uploadImage(MultipartFile file) {
        // Option 1: Save locally
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path path = Paths.get("uploads/" + filename);
        Files.copy(file.getInputStream(), path);
        return "/uploads/" + filename;

        // Option 2: Upload to AWS S3
        // s3Client.putObject(bucket, key, file.getInputStream(), metadata);
        // return s3Url;
    }
}
```

#### 4.4. Controller Endpoint
```java
@PostMapping("/{id}/image")
public ResponseEntity<EventResponse> uploadEventImage(@PathVariable String id,
                                                       @RequestParam("file") MultipartFile file) {
    String imageUrl = fileUploadService.uploadImage(file);
    Event event = eventRepository.findById(id).orElseThrow();
    event.setImageUrl(imageUrl);
    return ResponseEntity.ok(toResponse(eventRepository.save(event)));
}
```

### Frontend

#### 4.5. Image Upload HTML
```html
<div class="form-group">
    <label>Event Image</label>
    <input type="file" id="event-image" accept="image/*">
</div>
```

#### 4.6. Image Upload Logic
```javascript
async uploadEventImage(eventId, file) {
    const formData = new FormData();
    formData.append('file', file);

    return await fetch(`${this.BASE_URL}/events/${eventId}/image`, {
        method: 'POST',
        headers: { 'Authorization': `Bearer ${this.authToken}` },
        body: formData
    });
}
```

---

## 5. Email Notifications

### Backend

#### 5.1. Dependencies
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

#### 5.2. Email Service
```java
@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendBookingConfirmation(String to, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Booking Confirmed: " + eventTitle);
        message.setText("Your booking has been confirmed!");
        mailSender.send(message);
    }
}
```

#### 5.3. application.yml Config
```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_PASSWORD}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
```

#### 5.4. Trigger on Booking
```java
@Transactional
public BookingResponse confirmBooking(UUID bookingId) {
    // ... existing logic
    emailService.sendBookingConfirmation(user.getEmail(), event.getTitle());
    return response;
}
```

---

## 6. Event Categories Management

### Backend

#### 6.1. Category Entity
```java
@Document(collection = "categories")
public class Category {
    @Id
    private String id;
    private String name;
    private String description;
    private String icon;
    // getters/setters
}
```

#### 6.2. Category Repository
```java
public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category> findByName(String name);
}
```

#### 6.3. Category Controller
```java
@RestController
@RequestMapping("/categories")
public class CategoryController {

    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        return ResponseEntity.status(201).body(categoryRepository.save(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable String id,
                                                    @RequestBody Category category) {
        category.setId(id);
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id) {
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
```

### Frontend

#### 6.4. Category Management HTML
```html
<section class="page" id="categories-page">
    <div class="page-header">
        <h1>Manage Categories</h1>
        <button class="btn btn-primary" onclick="App.showAddCategory()">Add Category</button>
    </div>
    <div id="categories-list"></div>
</section>
```

#### 6.5. Category API
```javascript
async getCategories() {
    return await this.request('/categories');
}

async createCategory(categoryData) {
    return await this.request('/categories', {
        method: 'POST',
        body: JSON.stringify(categoryData)
    });
}
```

---

## Priority & Effort Matrix

| Feature | Priority | Effort | Impact |
|---------|----------|--------|--------|
| User Profile | High | Low | High |
| Payment History | High | Low | Medium |
| Admin Dashboard | Medium | Medium | High |
| Email Notifications | Medium | Low | High |
| Event Image Upload | Low | High | Medium |
| Category Management | Low | Medium | Low |

## Implementation Order Recommendation

1. **User Profile** - Quickest win, highly requested
2. **Payment History** - Simple backend query, good UX
3. **Email Notifications** - High impact, low effort
4. **Admin Dashboard** - Requires coordination across services
5. **Event Image Upload** - Requires file storage setup
6. **Category Management** - Nice-to-have, can use hardcoded for now

---

## Testing Checklist

After implementing each feature:
- [ ] Backend endpoint returns correct data
- [ ] Frontend displays data correctly
- [ ] Error handling works
- [ ] Authentication/authorization enforced
- [ ] Mobile responsive
- [ ] Cross-browser tested

---

**Note**: Bu guide'daki code snippets production-ready değil, örnek amaçlıdır. Gerçek implementasyonda:
- Validation ekleyin
- Error handling geliştirin
- Security best practices uygulayın
- Unit tests yazın
- Logging ekleyin
