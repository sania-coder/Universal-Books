-- Create the database
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Table for storing users (Admins and Students)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    role ENUM('Admin', 'Student') NOT NULL DEFAULT 'Student',
    password VARCHAR(255) NOT NULL
);

-- Table for storing books
CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150),
    category VARCHAR(100),
    publisher VARCHAR(150),
    year INT,
    quantity INT NOT NULL DEFAULT 0
);

-- Table for tracking issued books
CREATE TABLE IF NOT EXISTS issued_books (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    user_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Table for storing fines
CREATE TABLE IF NOT EXISTS fines (
    fine_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status ENUM('Paid', 'Unpaid') NOT NULL DEFAULT 'Unpaid',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Insert a default Admin user so we can login immediately (password: 'admin123')
-- Note: In a production environment, passswords should be hashed (e.g., PBKDF2, BCrypt).
-- For this academic project, we will use plain text for simplicity and ease of grading, or simple hashing.
INSERT INTO users (name, email, phone, role, password) 
VALUES ('System Admin', 'admin@library.com', '0000000000', 'Admin', 'admin123')
ON DUPLICATE KEY UPDATE name=name;
