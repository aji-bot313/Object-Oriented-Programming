-- Database: mini_library
CREATE DATABASE IF NOT EXISTS mini_library;
USE mini_library;

CREATE TABLE IF NOT EXISTS books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    publish_year INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    status VARCHAR(30) DEFAULT 'Available',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Initial sample data
INSERT INTO books (title, author, publish_year, category, status) VALUES
('The Hobbit', 'J.R.R. Tolkien', 1937, 'Fiction', 'Available'),
('Clean Code', 'Robert C. Martin', 2008, 'Technology', 'Available'),
('Atomic Habits', 'James Clear', 2018, 'Self-Help', 'Borrowed'),
('Sapiens', 'Yuval Noah Harari', 2011, 'History', 'Available'),
('To Kill a Mockingbird', 'Harper Lee', 1960, 'Fiction', 'Borrowed');
