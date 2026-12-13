CREATE DATABASE IF NOT EXISTS smartspend
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE smartspend;

CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255) NOT NULL DEFAULT '',
    transaction_date DATE NOT NULL,
    PRIMARY KEY (transaction_id),
    KEY idx_transactions_user_date (user_id, transaction_date),
    CONSTRAINT chk_transactions_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS budgets (
    budget_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    monthly_limit DECIMAL(10, 2) NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    PRIMARY KEY (budget_id),
    UNIQUE KEY uq_budgets_user_category_month (user_id, category, month, year),
    CONSTRAINT chk_budgets_limit CHECK (monthly_limit > 0),
    CONSTRAINT chk_budgets_month CHECK (month BETWEEN 1 AND 12),
    CONSTRAINT fk_budgets_user FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL,
    type VARCHAR(20) NOT NULL,
    PRIMARY KEY (category_id),
    UNIQUE KEY uq_categories_name_type (category_name, type),
    CONSTRAINT chk_categories_type CHECK (type IN ('INCOME', 'EXPENSE'))
);

INSERT IGNORE INTO categories (category_name, type) VALUES
    ('Salary', 'INCOME'),
    ('Scholarship', 'INCOME'),
    ('Freelancing', 'INCOME'),
    ('Other income', 'INCOME'),
    ('Food', 'EXPENSE'),
    ('Travel', 'EXPENSE'),
    ('Shopping', 'EXPENSE'),
    ('Education', 'EXPENSE'),
    ('Bills', 'EXPENSE'),
    ('Health', 'EXPENSE'),
    ('Entertainment', 'EXPENSE'),
    ('Other expense', 'EXPENSE');
