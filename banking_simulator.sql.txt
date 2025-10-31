CREATE DATABASE IF NOT EXISTS banking_simulator;
USE banking_simulator;
 CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(32) PRIMARY KEY,
    holder_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    ifsc VARCHAR(20) NOT NULL,
    balance DECIMAL(19,4) NOT NULL DEFAULT 0.00,
    password_hash VARCHAR(255) NOT NULL,
    account_type VARCHAR(20) DEFAULT 'SAVINGS',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    last_activity DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id VARCHAR(36) PRIMARY KEY,
    transaction_type ENUM('DEPOSIT', 'WITHDRAW', 'TRANSFER') NOT NULL,
    from_account VARCHAR(32),
    to_account VARCHAR(32),
    amount DECIMAL(19,4) NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account) REFERENCES accounts(account_number) ON DELETE SET NULL,
    FOREIGN KEY (to_account) REFERENCES accounts(account_number) ON DELETE SET NULL
);
 CREATE TABLE IF NOT EXISTS admin_users (
    username VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'ADMIN',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
SELECT * FROM transactions;
SELECT * FROM accounts;
SELECT * FROM admin_users;
