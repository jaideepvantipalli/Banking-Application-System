# Titan Console Online Banking System

A production-quality, console-based Online Banking System built using **Core Java (Java 17/22)** and **Oracle SQL** (Oracle XE). The application adheres to strict **OOP Principles**, clean layered architecture, and robust **JDBC Transaction Management** (ACID compliance) to simulate real-world internal banking controls.

---

## 🏛️ Architecture & Package Layout

The codebase implements a **Clean Layered Architecture** to enforce separation of concerns, decoupling presentation logic from business validation and database routines.

```text
OnlineBankingSystem/
 ├── database/
 │    ├── banking.sql                    # Database Schema (Tables, Constraints, Sequences)
 │    └── sample_data.sql                # Initial Admin and Customer data with SHA-256 hashes
 ├── lib/
 │    └── ojdbc11.jar                    # Oracle JDBC Driver jar
 ├── src/
 │    └── bank/
 │         ├── Main.java                 # System Bootstrapper and exit hook cleanups
 │         ├── config/
 │         │    └── DBConnection.java    # Thread-safe Singleton DB Connection Pool Manager
 │         ├── constants/
 │         │    └── AppConstants.java    # Centralized Business rules and transaction types
 │         ├── exception/
 │         │    # Custom business Checked Exceptions:
 │         │    ├── InvalidLoginException.java
 │         │    ├── InsufficientBalanceException.java
 │         │    ├── DuplicateCustomerException.java
 │         │    ├── AccountFrozenException.java
 │         │    └── ValidationException.java
 │         ├── model/
 │         │    # Type-safe Enums and Domain entities:
 │         │    ├── CustomerStatus.java, AccountStatus.java, TransactionType.java
 │         │    ├── Customer.java, Account.java, Transaction.java, Admin.java
 │         │    
 │         ├── dao/
 │         │    # Loose coupling interfaces & JDBC implementation details:
 │         │    ├── CustomerDAO.java / CustomerDAOImpl.java
 │         │    ├── AccountDAO.java / AccountDAOImpl.java
 │         │    ├── TransactionDAO.java / TransactionDAOImpl.java
 │         │    └── AdminDAO.java / AdminDAOImpl.java
 │         ├── service/
 │         │    # Business rule verification and ACID Transactions orchestration:
 │         │    ├── CustomerService.java / CustomerServiceImpl.java
 │         │    ├── AccountService.java / AccountServiceImpl.java
 │         │    ├── TransactionService.java / TransactionServiceImpl.java
 │         │    └── AdminService.java / AdminServiceImpl.java
 │         ├── menu/
 │         │    # Interactive console layouts (Presentation Layer):
 │         │    ├── LoginMenu.java, CustomerMenu.java, AdminMenu.java
 │         │    
 │         └── util/
 │              # Stateless helper utilities (Regex, Date formatting, Security hashes):
 │              ├── PasswordUtil.java, InputValidator.java, AccountGenerator.java, ConsoleHelper.java, DateUtil.java
 ├── db.properties                       # Externalized Database configuration credentials
 └── README.md                           # Documentation
```

---

## ⚡ Key Software Design Features

1. **ACID Transaction Management**: Money transfers are executed as atomic blocks. We set `connection.setAutoCommit(false)`, debit the sender, credit the receiver, and log transactions. If any step fails, `connection.rollback()` is executed to preserve data integrity.
2. **Singleton Connection Pattern**: Employs double-checked locking to safely manage a single connection instance, avoiding database socket exhaustion.
3. **Cryptographic Hashing (SHA-256)**: Secure password and security question validation. Passwords are never stored as plain text.
4. **Checked Exception Gateway**: Promotes structured error handling by propagating business failures (like account freezes or balance breaches) to the presentation layer via custom exceptions.
5. **Decoupled DAO and Service Layer**: All database queries are kept behind interfaces. The service layer handles only business rules, respecting the **Single Responsibility Principle**.
6. **SQL Injection Prevention**: Exclusively utilizes `PreparedStatement` to ensure user parameters are parameterized and compiled safely by Oracle.

---

## 🛠️ Setup and Execution Instructions

### 1. Database Setup
1. Connect to your local Oracle Database (e.g. Oracle XE) via SQL Developer or the VS Code Database extension using your sysadmin user.
2. Execute [database/banking.sql](file:///d:/Banking%20Application%20System/database/banking.sql) to drop/create tables, constraints, and sequences.
3. Execute [database/sample_data.sql](file:///d:/Banking%20Application%20System/database/sample_data.sql) to insert initial seed data (default password for both admin and customer is `Password123`).

### 2. Configure Credentials
Update the [db.properties](file:///d:/Banking%20Application%20System/db.properties) file at the root directory with your local database credentials:
```properties
db.url=jdbc:oracle:thin:@localhost:1521:XE
db.username=YOUR_ORACLE_USERNAME
db.password=YOUR_ORACLE_PASSWORD
```

### 3. Compilation
Compile all packages using Java Compiler from the project root directory:
```powershell
javac -d bin -cp "lib/ojdbc11.jar" src/bank/*.java src/bank/constants/*.java src/bank/config/*.java src/bank/model/*.java src/bank/exception/*.java src/bank/util/*.java src/bank/dao/*.java src/bank/service/*.java src/bank/menu/*.java
```

### 4. Running the System
Execute the compiled bytecode with the JDBC classpath:
```powershell
java -cp "bin;lib/ojdbc11.jar" bank.Main
```

---

## 🔬 Test Accounts

* **Admin Username**: `admin` | **Password**: `Password123`
* **Customer Email**: `john.doe@email.com` | **Password**: `Password123` (Initial balance: ₹5,000.00)
