# WargaKu - UI/UX to Backend API Mapping

## ✅ Current Backend Implementation Status

### **Tab 1: Home Dashboard**

**UI Requirements:**
- Latest monthly fee status (Paid/Unpaid + amount)
- Latest announcements (top 1-2 items)
- Number of reports/complaints in progress
- Shortcuts to critical features
- Welcome message with resident's name
- Notification icon

**Backend Status:**
- ✅ User info: `GET /api/v1/users/me`
- ⏳ Monthly fee status: **NOT IMPLEMENTED** (Billing module pending)
- ✅ Latest announcements: `GET /api/v1/announcements?page=0&size=2`
- ✅ Reports count: `GET /api/v1/reports/my-reports` (can count PENDING/IN_PROGRESS)
- ✅ Authentication ready (JWT)

**Missing Endpoints:**
```
GET /api/v1/dashboard/summary - Get dashboard summary
  Response: {
    user: { name, address },
    billing: { unpaidCount, totalAmount },
    announcements: [...],
    reportsInProgress: count
  }
```

---

### **Tab 2: Finance (Resident Dues)**

**UI Requirements:**
- Billing list (unpaid bills)
- Payment history
- Bill details with breakdown
- Payment flow (VA, E-Wallet, QRIS)
- Payment confirmation
- Digital receipt
- Due date notifications

**Backend Status:**
- ❌ **BILLING MODULE NOT IMPLEMENTED**

**Required Endpoints:**
```
GET /api/v1/bills/my-bills?status=UNPAID
GET /api/v1/bills/my-bills?status=PAID
GET /api/v1/bills/{id}
POST /api/v1/bills/{id}/pay
  Request: { paymentMethod, paymentDetails }
POST /api/v1/admin/bills/generate-monthly (@Async)
POST /api/v1/webhook/payments (Payment gateway callback)
```

**Required Entities:**
```java
- Bill (id, amount, dueDate, status, type, user)
- Payment (id, bill, amount, paymentMethod, transactionId, status)
- BillType enum (MAINTENANCE, GARBAGE, WATER, SECURITY)
- BillStatus enum (UNPAID, PAID, OVERDUE, PARTIAL)
- PaymentMethod enum (VA, E_WALLET, QRIS, TRANSFER)
```

---

### **Tab 3: Community Market (Marketplace)**

**UI Requirements:**
- Product/service listing (grid/list view)
- Categories filter
- Product detail page
- Contact seller (chat/WhatsApp)
- Post product feature

**Backend Status:**
- ❌ **MARKETPLACE MODULE NOT IMPLEMENTED**

**Required Endpoints:**
```
GET /api/v1/marketplace/products?category=FOOD&page=0&size=20
GET /api/v1/marketplace/products/{id}
POST /api/v1/marketplace/products
PUT /api/v1/marketplace/products/{id}
DELETE /api/v1/marketplace/products/{id}
GET /api/v1/marketplace/my-products
GET /api/v1/marketplace/categories
```

**Required Entities:**
```java
- Product (id, name, description, price, category, imageUrls, seller, status, createdAt)
- ProductCategory enum (FOOD, SERVICES, PRELOVED, ELECTRONICS, OTHER)
- ProductStatus enum (AVAILABLE, SOLD, INACTIVE)
```

---

### **Tab 4: Info & Report**

**UI Requirements:**
- Announcements feed with filters
- Create new report
- Report list with status
- Report detail with history
- Photo upload (max 3)
- Location tag

**Backend Status:**
- ✅ Announcements: **FULLY IMPLEMENTED**
  - `GET /api/v1/announcements` (active announcements)
  - `GET /api/v1/announcements/{id}`
  - Admin CRUD endpoints ready

- ✅ Reports/Complaints: **FULLY IMPLEMENTED**
  - `POST /api/v1/reports` (create report)
  - `GET /api/v1/reports/my-reports`
  - `GET /api/v1/reports/{id}`
  - `PUT /api/v1/reports/admin/{id}/status` (admin update)

**Enhancements Needed:**
```
- Image upload endpoint for reports
- Location coordinates support (latitude, longitude)
```

**Suggested Additions:**
```java
// Update Report entity
private String latitude;
private String longitude;
private List<String> imageUrls; // Currently only single imageUrl
```

---

### **Tab 5: More (Profile & Settings)**

**UI Requirements:**
- Resident profile (name, address, phone)
- App settings (notifications, change password)
- Emergency Panic Button

**Backend Status:**
- ✅ User profile: `GET /api/v1/users/me`
- ⏳ Update profile: **NOT IMPLEMENTED**
- ⏳ Change password: **NOT IMPLEMENTED**
- ✅ Emergency Panic Button: **FULLY IMPLEMENTED WITH WEBSOCKET**
  - `POST /api/v1/emergency/trigger`
  - Real-time broadcast to `/topic/emergency-alerts`

**Missing Endpoints:**
```
PUT /api/v1/users/profile
  Request: { firstName, lastName, phoneNumber, address }
  
PUT /api/v1/users/change-password
  Request: { currentPassword, newPassword, confirmPassword }

PUT /api/v1/users/notification-settings
  Request: { emailNotifications, pushNotifications }
```

---

## 📊 Implementation Summary

### ✅ **FULLY IMPLEMENTED (Ready for UI)**
1. **Authentication & User**
   - Login, Register, Get Profile
   
2. **Reports & Complaints**
   - Create, View, Admin Status Update
   - Pagination & Filtering
   
3. **Announcements**
   - View Active/All, Admin CRUD
   - Caching Enabled
   
4. **Emergency/Panic Button**
   - Trigger Alert, Real-time WebSocket Broadcast
   - Emergency History

### ⏳ **PARTIALLY IMPLEMENTED**
1. **User Profile Management**
   - ✅ Read profile
   - ❌ Update profile
   - ❌ Change password

### ❌ **NOT IMPLEMENTED (High Priority)**
1. **Billing & Finance Module**
   - Bill generation (monthly)
   - Payment processing
   - Payment history
   - Payment gateway integration
   
2. **Marketplace Module**
   - Product listing
   - Product management
   - Categories
   - Search & filter

3. **File Upload Service**
   - Image upload for reports
   - Image upload for marketplace products
   - Profile picture upload

4. **Notification Service**
   - Push notifications
   - Email notifications
   - SMS notifications (optional)

5. **Dashboard Summary**
   - Aggregated data endpoint

---

## 🎯 Backend Priority for UI/UX Support

### **Phase 1 - Critical (Must Have Before UI Launch)**
1. ✅ Authentication ← **DONE**
2. ❌ **Billing Module** ← **URGENT**
3. ❌ **File Upload Service** ← **URGENT**
4. ✅ Reports Module ← **DONE**
5. ✅ Announcements Module ← **DONE**
6. ✅ Emergency Module ← **DONE**

### **Phase 2 - Important (Can Launch with Basic Version)**
1. ❌ **Marketplace Module**
2. ❌ **User Profile Update**
3. ❌ **Dashboard Summary Endpoint**
4. ❌ **Notification Service**

### **Phase 3 - Enhancement (Post Launch)**
1. Real-time chat (for marketplace seller contact)
2. Analytics & reporting
3. Admin dashboard
4. Notification preferences

---

## 🔧 Recommended Next Steps

### 1. **Implement Billing Module** (Highest Priority)
```java
Entities: Bill, Payment, BillType, BillStatus
Services: BillingService, PaymentService
Controllers: BillingController, WebhookController
Integrations: Payment Gateway (Midtrans/Xendit)
```

### 2. **Add File Upload Service**
```java
Controller: FileUploadController
Service: FileStorageService
Storage: Local/S3/Cloudinary
Endpoints: 
  - POST /api/v1/files/upload
  - DELETE /api/v1/files/{filename}
```

### 3. **Implement Marketplace Module**
```java
Entities: Product, ProductCategory
Services: ProductService
Controllers: MarketplaceController
```

### 4. **Add User Profile Management**
```java
Endpoints:
  - PUT /api/v1/users/profile
  - PUT /api/v1/users/change-password
```

### 5. **Create Dashboard Summary Endpoint**
```java
Endpoint: GET /api/v1/dashboard/summary
Aggregates: Bills, Announcements, Reports
```

---

## 📱 API Endpoints Available for Mobile App

### **Authentication**
- ✅ `POST /api/v1/auth/register`
- ✅ `POST /api/v1/auth/login`

### **User Profile**
- ✅ `GET /api/v1/users/me`

### **Reports**
- ✅ `POST /api/v1/reports`
- ✅ `GET /api/v1/reports/my-reports?page=0&size=10`
- ✅ `GET /api/v1/reports/{id}`

### **Announcements**
- ✅ `GET /api/v1/announcements?page=0&size=10`
- ✅ `GET /api/v1/announcements/{id}`

### **Emergency**
- ✅ `POST /api/v1/emergency/trigger`
- ✅ `GET /api/v1/emergency/my-emergencies`
- ✅ `WS /ws` (WebSocket connection)
- ✅ Subscribe to `/topic/emergency-alerts`

### **Billing** ❌
- ⏳ Coming soon...

### **Marketplace** ❌
- ⏳ Coming soon...

---

## 🚀 Immediate Action Items

1. **Implement Billing Module** (3-4 days)
2. **Add File Upload Service** (1-2 days)
3. **Implement Marketplace Module** (2-3 days)
4. **Add User Profile Update** (1 day)
5. **Create Dashboard Summary** (1 day)

**Total Estimated Time:** 8-11 days for complete UI/UX backend support

---

## 📞 Contact Points for Mobile Team

- **Base URL:** `http://localhost:9999` (dev) / `https://api.wargaku.com` (prod)
- **WebSocket:** `ws://localhost:9999/ws`
- **Swagger Docs:** `http://localhost:9999/swagger-ui.html`
- **Authentication:** JWT Bearer Token in Header: `Authorization: Bearer {token}`

