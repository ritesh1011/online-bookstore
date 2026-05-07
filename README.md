# 📚 PageTurner — Online Book Store

A full-stack web application built with **Spring Boot**, **Thymeleaf**, **JDBC**, and **MySQL**.

---

## 🛠️ Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Frontend   | HTML5, CSS3, JavaScript (Vanilla)   |
| Template   | Thymeleaf 3                         |
| Backend    | Spring Boot 3.2, Spring Security    |
| Persistence| Spring JDBC (JdbcTemplate)          |
| Database   | MySQL 8.0+                          |
| Build      | Maven 3.8+                          |
| Java       | Java 17+                            |

---

## 📁 Project Structure

```
online-bookstore/
├── pom.xml
├── sql/
│   └── schema.sql                  ← Run this first!
└── src/main/
    ├── java/com/bookstore/
    │   ├── BookstoreApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java
    │   │   └── CustomUserDetailsService.java
    │   ├── controller/
    │   │   ├── HomeController.java
    │   │   ├── AuthController.java
    │   │   ├── CartController.java
    │   │   ├── OrderController.java
    │   │   ├── ProfileController.java
    │   │   └── AdminController.java
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Book.java
    │   │   ├── Category.java
    │   │   ├── CartItem.java
    │   │   ├── Order.java
    │   │   └── OrderItem.java
    │   ├── repository/
    │   │   ├── UserRepository.java
    │   │   ├── BookRepository.java
    │   │   ├── CategoryRepository.java
    │   │   ├── CartRepository.java
    │   │   └── OrderRepository.java
    │   └── service/
    │       ├── UserService.java
    │       ├── BookService.java
    │       └── OrderService.java
    └── resources/
        ├── application.properties
        ├── static/
        │   ├── css/style.css
        │   └── js/main.js
        └── templates/
            ├── index.html
            ├── error.html
            ├── fragments/layout.html
            ├── auth/
            │   ├── login.html
            │   └── register.html
            ├── books/
            │   ├── list.html
            │   └── detail.html
            ├── user/
            │   ├── cart.html
            │   ├── checkout.html
            │   ├── orders.html
            │   ├── order-detail.html
            │   └── profile.html
            └── admin/
                ├── dashboard.html
                ├── books.html
                ├── book-form.html
                ├── categories.html
                ├── orders.html
                ├── order-detail.html
                └── users.html
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites
- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+
- Git (optional)

### 2. Database Setup
```sql
-- Open MySQL Workbench or MySQL CLI and run:
source /path/to/project/sql/schema.sql
```
This creates the `online_bookstore` database with all tables and seed data.

### 3. Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_bookstore?useSSL=false&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 4. Build & Run
```bash
cd online-bookstore
mvn clean install
mvn spring-boot:run
```

### 5. Open in Browser
```
http://localhost:8080
```

---

## 🔐 Demo Credentials

| Role     | Username   | Password   |
|----------|------------|------------|
| Admin    | `admin`    | `Admin@123`|
| Customer | `john_doe` | `User@123` |

---

## 🌟 Features

### Customer Side
- 🏠 **Home** — Hero banner, featured books, category browsing
- 📚 **Browse Books** — Filter by category, search by title/author, sort options
- 🔍 **Book Detail** — Cover image, price, discount, stock status, related books
- 🛒 **Shopping Cart** — Add/remove/update quantities, live subtotal
- 💳 **Checkout** — Shipping address, payment method (COD/UPI/Card)
- 📦 **My Orders** — Order history, status tracking, order detail view
- 👤 **Profile** — Update personal info, change password

### Admin Panel (`/admin`)
- 📊 **Dashboard** — Total stats (books, orders, revenue, customers), recent orders
- 📚 **Book Management** — Add, edit, enable/disable books; live search/filter
- 🗂️ **Category Management** — Add and toggle categories
- 📦 **Order Management** — View all orders, update status, filter by status
- 👥 **User Management** — View all users, enable/disable accounts

### Security
- BCrypt password hashing
- Spring Security role-based access (CUSTOMER / ADMIN)
- CSRF protection on all forms
- Session management

---

## 📊 Database Schema

| Table        | Description                          |
|--------------|--------------------------------------|
| `users`      | Customer and admin accounts          |
| `categories` | Book categories/genres               |
| `books`      | Book catalog with stock & pricing    |
| `cart_items` | User shopping cart (session-persisted)|
| `orders`     | Placed orders with status tracking   |
| `order_items`| Line items belonging to each order   |
| `reviews`    | Book reviews (schema ready, UI extensible) |

---

## 📝 Validation

- **Registration**: username format, email uniqueness, password strength (8+ chars, uppercase, number), confirm password match
- **Book Form**: required fields, price > 0, stock ≥ 0, valid year/ISBN
- **Checkout**: shipping address minimum length, cart not empty
- **Password Change**: current password verification, new password strength
- Client-side JS validation + server-side Spring validation

---

## 🔧 Extending the Project

- Add **image upload** (replace URL input with file upload + local storage)
- Add **reviews/ratings** (schema already includes `reviews` table)
- Add **coupon codes** with discount logic
- Add **email notifications** via Spring Mail
- Add **pagination** for large book lists
- Add **REST API** endpoints for mobile app integration

---

*Built as a beginner-level full-stack Java project.*
