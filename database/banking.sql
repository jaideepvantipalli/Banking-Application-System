-- ==========================================
-- ONLINE BANKING SYSTEM - DDL SCRIPT
-- ==========================================

-- 1. Drop existing tables and sequences (for clean re-runs)
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE AUDIT_LOG CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE TRANSACTIONS CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE ACCOUNTS CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE CUSTOMERS CASCADE CONSTRAINTS';
    EXECUTE IMMEDIATE 'DROP TABLE ADMINS CASCADE CONSTRAINTS';
    
    EXECUTE IMMEDIATE 'DROP SEQUENCE customer_seq';
    EXECUTE IMMEDIATE 'DROP SEQUENCE account_seq';
    EXECUTE IMMEDIATE 'DROP SEQUENCE transaction_seq';
    EXECUTE IMMEDIATE 'DROP SEQUENCE admin_seq';
    EXECUTE IMMEDIATE 'DROP SEQUENCE audit_seq';
EXCEPTION
    WHEN OTHERS THEN
        NULL; -- Ignore errors if tables/sequences do not exist yet
END;
/

-- ==========================================
-- 2. Create Sequences for Auto-Increment IDs
-- ==========================================
CREATE SEQUENCE customer_seq START WITH 1001 INCREMENT BY 1;
CREATE SEQUENCE account_seq START WITH 500000001 INCREMENT BY 1;
CREATE SEQUENCE transaction_seq START WITH 90000001 INCREMENT BY 1;
CREATE SEQUENCE admin_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE audit_seq START WITH 1 INCREMENT BY 1;

-- ==========================================
-- 3. Create Tables
-- ==========================================

-- CUSTOMERS Table
CREATE TABLE CUSTOMERS (
    customer_id NUMBER PRIMARY KEY,
    first_name VARCHAR2(50) NOT NULL,
    last_name VARCHAR2(50) NOT NULL,
    email VARCHAR2(100) UNIQUE NOT NULL,
    phone VARCHAR2(15) UNIQUE NOT NULL,
    password_hash VARCHAR2(64) NOT NULL, -- SHA-256 is 64 hex chars
    security_question VARCHAR2(150) NOT NULL,
    security_answer_hash VARCHAR2(64) NOT NULL,
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL, -- ACTIVE, DELETED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_customer_status CHECK (status IN ('ACTIVE', 'DELETED'))
);

-- ACCOUNTS Table
CREATE TABLE ACCOUNTS (
    account_number NUMBER PRIMARY KEY,
    customer_id NUMBER NOT NULL,
    balance NUMBER(15, 2) DEFAULT 0.00 NOT NULL,
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL, -- ACTIVE, FROZEN, CLOSED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES CUSTOMERS(customer_id),
    CONSTRAINT chk_min_balance CHECK (balance >= 0), -- Hard DB limit, business logic requires 500
    CONSTRAINT chk_account_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
);

-- TRANSACTIONS Table
CREATE TABLE TRANSACTIONS (
    transaction_id NUMBER PRIMARY KEY,
    account_number NUMBER NOT NULL,
    transaction_type VARCHAR2(20) NOT NULL, -- DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    amount NUMBER(15, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference_account NUMBER, -- For transfers (who sent/received)
    description VARCHAR2(255),
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_number) REFERENCES ACCOUNTS(account_number),
    CONSTRAINT chk_transaction_amount CHECK (amount > 0),
    CONSTRAINT chk_transaction_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT'))
);

-- ADMINS Table
CREATE TABLE ADMINS (
    admin_id NUMBER PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    password_hash VARCHAR2(64) NOT NULL,
    email VARCHAR2(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- AUDIT_LOG Table
CREATE TABLE AUDIT_LOG (
    log_id NUMBER PRIMARY KEY,
    action VARCHAR2(100) NOT NULL,
    performed_by VARCHAR2(100) NOT NULL,
    action_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    details VARCHAR2(500)
);

COMMIT;
