-- ==========================================
-- ONLINE BANKING SYSTEM - SAMPLE DATA
-- ==========================================
-- Note: Passwords below are pre-hashed. 
-- For this sample data, the raw password is 'Password123'
-- SHA-256 of 'Password123' is:
-- 008c70392e3abfbd0fa47bbc2ed96caaeb0fcbc8bc14ce2ee2a106e5781a74d5
-- Raw security answer is 'Dog' -> SHA-256 is 'd433f572...'(omitted for brevity, using dummy hash)

-- 1. Insert an Admin
INSERT INTO ADMINS (admin_id, username, password_hash, email) 
VALUES (admin_seq.NEXTVAL, 'admin', '008c70392e3abfbd0fa47bbc2ed96aa99bd49e159727fcba0f2e6abeb3a9d601', 'admin@bank.com');

-- 2. Insert a Sample Customer
INSERT INTO CUSTOMERS (customer_id, first_name, last_name, email, phone, password_hash, security_question, security_answer_hash)
VALUES (customer_seq.NEXTVAL, 'John', 'Doe', 'john.doe@email.com', '9876543210', '008c70392e3abfbd0fa47bbc2ed96aa99bd49e159727fcba0f2e6abeb3a9d601', 'What is your favorite pet?', 'cd6357efdd966de8c0cb2f876cc89ec74ce35f0968e11743987084bd42fb8944');

-- 3. Open an Account for the Customer (Initial Balance 5000)
-- Using customer_seq.CURRVAL gets the ID of the customer we just inserted above
INSERT INTO ACCOUNTS (account_number, customer_id, balance, status)
VALUES (account_seq.NEXTVAL, customer_seq.CURRVAL, 5000.00, 'ACTIVE');

-- 4. Log the initial Deposit Transaction
INSERT INTO TRANSACTIONS (transaction_id, account_number, transaction_type, amount, description)
VALUES (transaction_seq.NEXTVAL, account_seq.CURRVAL, 'DEPOSIT', 5000.00, 'Initial Account Opening Deposit');

-- 5. Audit Log entry for Admin creation
INSERT INTO AUDIT_LOG (log_id, action, performed_by, details)
VALUES (audit_seq.NEXTVAL, 'SYSTEM_INIT', 'SYSTEM', 'Initial admin and sample customer created');

COMMIT;
