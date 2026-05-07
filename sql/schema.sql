
CREATE DATABASE IF NOT EXISTS online_bookstore
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE online_bookstore;

-- ============================================
-- TABLE: users
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,   -- BCrypt hashed
    full_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(15),
    address     TEXT,
    role        ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: categories
-- ============================================
CREATE TABLE IF NOT EXISTS categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    image_url   VARCHAR(500),
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: books
-- ============================================
CREATE TABLE IF NOT EXISTS books (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    author          VARCHAR(150) NOT NULL,
    isbn            VARCHAR(20)  UNIQUE,
    category_id     INT NOT NULL,
    description     TEXT,
    price           DECIMAL(10,2) NOT NULL,
    discount_pct    DECIMAL(5,2) DEFAULT 0.00,
    stock_quantity  INT NOT NULL DEFAULT 0,
    cover_image_url VARCHAR(500),
    publisher       VARCHAR(150),
    publish_year    YEAR,
    language        VARCHAR(50) DEFAULT 'English',
    pages           INT,
    rating          DECIMAL(3,2) DEFAULT 0.00,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- ============================================
-- TABLE: cart_items
-- ============================================
CREATE TABLE IF NOT EXISTS cart_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    book_id     BIGINT NOT NULL,
    quantity    INT NOT NULL DEFAULT 1,
    added_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_book (user_id, book_id)
);

-- ============================================
-- TABLE: orders
-- ============================================
CREATE TABLE IF NOT EXISTS orders (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number     VARCHAR(20) NOT NULL UNIQUE,
    user_id          BIGINT NOT NULL,
    total_amount     DECIMAL(10,2) NOT NULL,
    discount_amount  DECIMAL(10,2) DEFAULT 0.00,
    final_amount     DECIMAL(10,2) NOT NULL,
    status           ENUM('PENDING','CONFIRMED','PROCESSING','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PENDING',
    payment_method   ENUM('COD','ONLINE','UPI') DEFAULT 'COD',
    payment_status   ENUM('PENDING','PAID','FAILED','REFUNDED') DEFAULT 'PENDING',
    shipping_address TEXT NOT NULL,
    notes            TEXT,
    ordered_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ============================================
-- TABLE: order_items
-- ============================================
CREATE TABLE IF NOT EXISTS order_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT NOT NULL,
    book_id     BIGINT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10,2) NOT NULL,
    discount    DECIMAL(10,2) DEFAULT 0.00,
    subtotal    DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_book  FOREIGN KEY (book_id)  REFERENCES books(id)
);

-- ============================================
-- TABLE: reviews
-- ============================================
CREATE TABLE IF NOT EXISTS reviews (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    rating      TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     TEXT,
    approved    BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_book_review (user_id, book_id)
);

-- ============================================
-- INDEXES for performance
-- ============================================
CREATE INDEX idx_books_category  ON books(category_id);
CREATE INDEX idx_books_author    ON books(author);
CREATE INDEX idx_books_title     ON books(title);
CREATE INDEX idx_orders_user     ON orders(user_id);
CREATE INDEX idx_orders_status   ON orders(status);
CREATE INDEX idx_cart_user       ON cart_items(user_id);

-- ============================================
-- SEED DATA
-- ============================================

-- Default Admin (password: Admin@123)
INSERT INTO users (username, email, password, full_name, phone, role) VALUES
('admin', 'admin@bookstore.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lFHm',
 'Store Administrator', '9876543210', 'ADMIN');

-- Demo Customer (password: User@123)
INSERT INTO users (username, email, password, full_name, phone, role) VALUES
('john_doe', 'john@example.com',
 '$2a$10$7jUXIyKMKA7FhBikmAl1bue1/IG3UpPMrM3PO3b5BV5JqfJZFZ5Ky',
 'John Doe', '9123456789', 'CUSTOMER');

-- Categories
INSERT INTO categories (name, description, image_url) VALUES
('Fiction',        'Novels, short stories and literary fiction',    'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400'),
('Non-Fiction',    'Biographies, memoirs, true stories',           'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400'),
('Science',        'Physics, biology, chemistry and more',         'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400'),
('Technology',     'Programming, AI, and computer science',        'https://images.unsplash.com/photo-1519389950473-47ba0277781c?w=400'),
('History',        'World history and civilizations',              'https://images.unsplash.com/photo-1461360370896-922624d12aa1?w=400'),
('Self-Help',      'Personal development and motivation',          'https://images.unsplash.com/photo-1490197415175-074fd86b1fcc?w=400'),
('Children',       'Books for kids and young adults',              'https://images.unsplash.com/photo-1512436991641-6745cdb1723f?w=400'),
('Mystery',        'Thrillers, crime and detective stories',       'https://images.unsplash.com/photo-1509266272358-7701da638078?w=400');

-- Books
INSERT INTO books (title, author, isbn, category_id, description, price, discount_pct, stock_quantity, cover_image_url, publisher, publish_year, pages) VALUES
('The Great Gatsby',        'F. Scott Fitzgerald', '9780743273565', 1, 'A story of wealth, love and the American dream set in the 1920s.', 350.00, 10.00, 45, 'https://covers.openlibrary.org/b/id/8432472-L.jpg',      'Scribner',          1925, 180),
('To Kill a Mockingbird',   'Harper Lee',          '9780061935466', 1, 'A powerful story of racial injustice and moral growth in Alabama.', 420.00, 5.00,  38, 'https://covers.openlibrary.org/b/id/8810494-L.jpg',      'J.B. Lippincott',   1960, 281),
('1984',                    'George Orwell',       '9780451524935', 1, 'A dystopian social science fiction novel and cautionary tale.', 380.00, 15.00, 60, 'https://covers.openlibrary.org/b/id/8575708-L.jpg',       'Secker & Warburg',  1949, 328),
('Sapiens',                 'Yuval Noah Harari',   '9780062316097', 2, 'A brief history of humankind from Stone Age to present day.', 599.00, 10.00, 25, 'https://covers.openlibrary.org/b/id/10391799-L.jpg',      'Harvill Secker',    2011, 443),
('A Brief History of Time', 'Stephen Hawking',     '9780553380163', 3, 'An exploration of cosmology written for a general audience.', 450.00, 0.00,  30, 'https://covers.openlibrary.org/b/id/8089683-L.jpg',       'Bantam Books',      1988, 212),
('Clean Code',              'Robert C. Martin',    '9780132350884', 4, 'A handbook of agile software craftsmanship for developers.', 799.00, 5.00,  20, 'https://covers.openlibrary.org/b/id/8091016-L.jpg',       'Prentice Hall',     2008, 431),
('Thinking Fast and Slow',  'Daniel Kahneman',     '9780374533557', 6, 'Explores how two systems of thinking shape our judgments.', 520.00, 10.00, 35, 'https://covers.openlibrary.org/b/id/10720488-L.jpg',      'Farrar Straus',     2011, 499),
('The Alchemist',           'Paulo Coelho',        '9780062315007', 1, 'A philosophical novel about following your dreams and destiny.', 295.00, 0.00,  75, 'https://covers.openlibrary.org/b/id/8228131-L.jpg',       'HarperCollins',     1988, 208),
('The Da Vinci Code',       'Dan Brown',           '9780307474278', 8, 'A mystery thriller involving a secret society and Leonardo da Vinci.', 349.00, 10.00, 40, 'https://covers.openlibrary.org/b/id/8237508-L.jpg',  'Doubleday',         2003, 454),
('Rich Dad Poor Dad',       'Robert Kiyosaki',     '9781612680194', 6, 'What the rich teach their kids about money that the poor do not.', 399.00, 5.00,  50, 'https://covers.openlibrary.org/b/id/10521270-L.jpg',      'Warner Books',      1997, 336),
('Harry Potter and the Philosopher''s Stone', 'J.K. Rowling', '9780747532743', 7, 'A young wizard discovers his magical heritage on his 11th birthday.', 499.00, 0.00, 100, 'https://covers.openlibrary.org/b/id/10110415-L.jpg', 'Bloomsbury',       1997, 223),
('Atomic Habits',           'James Clear',         '9780735211292', 6, 'How tiny changes in behaviour lead to remarkable results.', 549.00, 10.00, 45, 'https://covers.openlibrary.org/b/id/10514096-L.jpg',       'Avery',             2018, 320);

UPDATE users
SET role = 'ADMIN'
WHERE username = 'ritesh123';