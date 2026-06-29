# Titan Bank - Technical Project Report

**Project Title:** Console-Based Online Banking System  
**Prepared By:** 3rd-Year Computer Science & Engineering Student  
**Target Audience:** Placement Review Committee & Technical Interviewers  
**Language:** Core Java 17/22  
**Database:** Oracle SQL Database 10g/11g/19c Express Edition  

---

## 📑 Executive Summary
The **Titan Console Online Banking System** is an enterprise-grade command-line financial application. It simulates core banking operations including customer registration, account lifecycle management, secure transaction processing, and administrative auditing. 

The application is built entirely using **Core Java** and **Oracle SQL** (without Spring Boot, Hibernate, or third-party frameworks). It is designed to showcase clean software engineering principles:
* **ACID Transactions** via JDBC.
* **Singleton Connection Pattern** for resource management.
* **Separation of Concerns** using a 4-layered architecture (Presentation -> Service -> DAO -> Database).
* **Information Hiding (Encapsulation)**.
* **Cryptographic Security** via SHA-256 password hashing.
* **Type-Safe Domain Validation** using Java Enums and Regular Expressions.

---

## 🏛️ System Architecture
The project is built on a **Layered Architecture Pattern**:

```mermaid
graph TD
    UI[Presentation Layer: Menus] -->|Calls Business Logic| Service[Service Layer: Validations & Transactions]
    Service -->|Executes SQL operations| DAO[Data Access Layer: DAO Interfaces & Impls]
    DAO -->|Reads/Writes Data| Oracle[Database Layer: Oracle SQL XE]
    Config[Configuration: DBConnection] -.->|Provides Connections| DAO
```

1. **Presentation Layer (`bank.menu`)**: Handles CLI layouts, ANSI formatting, and user input validation (rejecting input buffer bugs).
2. **Service Layer (`bank.service`)**: Enforces corporate rules (₹500 minimum balance, checks frozen statuses) and handles **JDBC Transaction Boundaries** (commits/rollbacks).
3. **Data Access Layer (`bank.dao`)**: Maps database entries to domain models. Exclusively uses parameterized `PreparedStatement` queries to prevent SQL injections.
4. **Configuration & Utilities (`bank.config` / `bank.util`)**: Establishes thread-safe connections and provides helper tools (hashing, dates, inputs validation).

---

## 🗄️ Database Design (Relational Schema)
The database schema consists of 5 normalized tables configured to enforce integrity constraints directly on the database server.

### Entity Relationship Model (ER Schema)
* **CUSTOMERS**: Primary customer identity ledger.
* **ACCOUNTS**: Holds financial ledger balances. *Foreign Key to CUSTOMERS (1-to-1 relationship).*
* **TRANSACTIONS**: Keeps history logs of deposits, withdrawals, and transfers. *Foreign Key to ACCOUNTS.*
* **ADMINS**: Employee records for system administration.
* **AUDIT_LOG**: Registers critical administrative actions (e.g. freezing/deleting).

### Table Schema Definitions
```sql
-- CUSTOMERS: Holds personal information
- customer_id NUMBER (Primary Key)
- first_name VARCHAR2(50) (NOT NULL)
- last_name VARCHAR2(50) (NOT NULL)
- email VARCHAR2(100) (UNIQUE, NOT NULL)
- phone VARCHAR2(15) (UNIQUE, NOT NULL)
- password_hash VARCHAR2(64) (NOT NULL)
- security_question VARCHAR2(150) (NOT NULL)
- security_answer_hash VARCHAR2(64) (NOT NULL)
- status VARCHAR2(20) (CHECK: ACTIVE, DELETED)
- created_at TIMESTAMP (DEFAULT Current Timestamp)

-- ACCOUNTS: Holds customer balances
- account_number NUMBER (Primary Key)
- customer_id NUMBER (Foreign Key -> CUSTOMERS)
- balance NUMBER(15,2) (CHECK: balance >= 0, DEFAULT 0.00)
- status VARCHAR2(20) (CHECK: ACTIVE, FROZEN, CLOSED)

-- TRANSACTIONS: Financial logs
- transaction_id NUMBER (Primary Key)
- account_number NUMBER (Foreign Key -> ACCOUNTS)
- transaction_type VARCHAR2(20) (CHECK: DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT)
- amount NUMBER(15,2) (CHECK: amount > 0)
- transaction_date TIMESTAMP (DEFAULT Current Timestamp)
- reference_account NUMBER (Recipient/Sender account for transfers)
- description VARCHAR2(255)
```

---

## ⚙️ Key OOP & Software Engineering Concepts Applied

### 1. Data Encapsulation
Instance variables in all model classes (e.g. `Customer.java`, `Account.java`) are declared `private` and accessed only via `public` getter and setter methods. This ensures class data is protected from unauthorized, direct external modifications.

### 2. Transaction Management (ACID Compliance)
Money transfers must satisfy **Atomicity** (all operations succeed, or all fail). If Alice transfers funds to Bob, four database queries must execute together:
1. Debit Alice's account.
2. Credit Bob's account.
3. Insert Debit transaction history.
4. Insert Credit transaction history.
By setting `connection.setAutoCommit(false)`, if any step throws a `SQLException`, the system catches it, executes `connection.rollback()`, and preserves account balances.

### 3. Type-Safety via Java Enums
We used `AccountStatus` (`ACTIVE`, `FROZEN`, `CLOSED`) and `TransactionType` (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`) as Enums instead of plain String variables. This prevents runtime typos (e.g. setting status to `"ACTIVE_CUST"`) from corrupting database constraints.

### 4. Custom Business Exceptions (Checked exceptions)
To communicate complex business violations from the service layer to the console screen, we created dedicatedChecked Exceptions:
* `InsufficientBalanceException`: Triggered if a customer's balance falls below the minimum limit of INR 500.00.
* `AccountFrozenException`: Triggered if a customer attempts to transact on a frozen account.
* `DuplicateCustomerException`: Triggered if registration email or phone is already taken.
* `ValidationException`: Triggered if input layouts violate regular expressions.

### 5. Comparable Interface Implementation
The `Transaction.java` model class implements `Comparable<Transaction>`. By overriding `compareTo()`, we sort transactions chronologically descending (newest first), enabling the app to display transaction records cleanly.

---

## 🎯 Verification and Test Case Scenarios

| Test Case | Inputs | Expected Output | Verification Status |
| :--- | :--- | :--- | :--- |
| **Customer Registration** | Email: `alice.smith@email.com` <br>Phone: `9876500001` <br>Deposit: `1500.00` | Account created successfully; ID `1002` and Account `500000002` printed. | **PASSED** |
| **Min Balance Violation** | Withdrawal Amount: `1600.00` | `Insufficient funds. Minimum balance of INR 500.00 must be maintained.` | **PASSED** |
| **Fund Transfer** | Target Account: `500000001` <br>Amount: `300.00` | Balance debited, receiver credited, and 2 statements logged atomically. | **PASSED** |
| **Account Freeze** | Account: `500000002` (Set by Admin) | Account status set to `FROZEN` in database audit trail. | **PASSED** |
| **Frozen Transaction** | Alice attempts deposit/withdrawal | `Withdrawal failed: Account is Frozen. Contact admin.` | **PASSED** |
| **System Reports** | Admin requests report dashboard | Total bank liabilities, active user counts, and top customers printed. | **PASSED** |

---

## 📚 Conclusion
The Titan Online Banking System project successfully integrates advanced object-oriented design and relational databases. By avoiding abstract frameworks, it highlights a deep understanding of core JVM socket lifecycle, resource cleanup, cryptography, exception propagation, and transactional safety. The project stands interview-ready for any software developer placement pipeline.
