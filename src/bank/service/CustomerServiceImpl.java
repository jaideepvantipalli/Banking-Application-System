package bank.service;

import java.sql.Connection;
import java.sql.SQLException;
import bank.config.DBConnection;
import bank.dao.AccountDAO;
import bank.dao.AccountDAOImpl;
import bank.dao.CustomerDAO;
import bank.dao.CustomerDAOImpl;
import bank.dao.TransactionDAO;
import bank.dao.TransactionDAOImpl;
import bank.exception.DuplicateCustomerException;
import bank.exception.InvalidLoginException;
import bank.exception.ValidationException;
import bank.model.Account;
import bank.model.AccountStatus;
import bank.model.Customer;
import bank.model.CustomerStatus;
import bank.model.Transaction;
import bank.model.TransactionType;
import bank.util.InputValidator;
import bank.util.PasswordUtil;

/**
 * Concrete implementation of CustomerService.
 * Orchestrates CustomerDAO, AccountDAO, and TransactionDAO.
 * Handles password hashing and transactional customer registration.
 */
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    @Override
    public Customer registerCustomer(Customer customer, double initialDeposit) 
            throws SQLException, DuplicateCustomerException, ValidationException {
        
        // 1. Business Logic Validations (Run BEFORE opening DB transaction)
        InputValidator.validateName(customer.getFirstName(), "First Name");
        InputValidator.validateName(customer.getLastName(), "Last Name");
        InputValidator.validateEmail(customer.getEmail());
        InputValidator.validatePhone(customer.getPhone());
        InputValidator.validatePassword(customer.getPasswordHash()); // Raw password in model prior to hashing
        
        if (initialDeposit < 500.00) {
            throw new ValidationException("Registration failed: Minimum initial deposit must be at least INR 500.00.");
        }

        // 2. Hash security credentials
        customer.setPasswordHash(PasswordUtil.hashPassword(customer.getPasswordHash()));
        customer.setSecurityAnswerHash(PasswordUtil.hashPassword(customer.getSecurityAnswerHash().trim().toLowerCase()));
        customer.setStatus(CustomerStatus.ACTIVE);

        Connection conn = DBConnection.getConnection();
        try {
            // 3. Begin ACID Transaction
            // Note: DBConnection.getConnection() has AutoCommit set to false
            
            // Insert Customer (gets customer ID populated)
            customerDAO.insertCustomer(customer);
            
            // Open associated Account
            Account account = new Account();
            account.setCustomerId(customer.getCustomerId());
            account.setBalance(initialDeposit);
            account.setStatus(AccountStatus.ACTIVE);
            accountDAO.createAccount(account);
            
            // Log the initial opening deposit transaction
            Transaction tx = new Transaction();
            tx.setAccountNumber(account.getAccountNumber());
            tx.setTransactionType(TransactionType.DEPOSIT);
            tx.setAmount(initialDeposit);
            tx.setDescription("Account Opening Initial Deposit");
            transactionDAO.insertTransaction(tx);
            
            // Commit changes
            conn.commit();
            return customer;
            
        } catch (Exception e) {
            // Rollback if anything fails to maintain integrity
            conn.rollback();
            throw e;
        }
    }

    @Override
    public Customer login(String email, String password) throws SQLException, InvalidLoginException {
        Customer customer = customerDAO.getCustomerByEmail(email);
        
        // Check if customer exists and is not soft-deleted
        if (customer == null || customer.getStatus() == CustomerStatus.DELETED) {
            throw new InvalidLoginException("Login failed: Username/email not found.");
        }

        // Verify password
        String hashedInput = PasswordUtil.hashPassword(password);
        if (!customer.getPasswordHash().equals(hashedInput)) {
            throw new InvalidLoginException("Login failed: Incorrect password.");
        }

        return customer;
    }

    @Override
    public Customer getProfile(long customerId) throws SQLException {
        return customerDAO.getCustomerById(customerId);
    }

    @Override
    public boolean updateProfile(Customer customer) throws SQLException, ValidationException {
        InputValidator.validateName(customer.getFirstName(), "First Name");
        InputValidator.validateName(customer.getLastName(), "Last Name");
        InputValidator.validateEmail(customer.getEmail());
        InputValidator.validatePhone(customer.getPhone());
        
        Connection conn = DBConnection.getConnection();
        try {
            boolean success = customerDAO.updateCustomer(customer);
            conn.commit();
            return success;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean changePassword(long customerId, String currentPassword, String newPassword) 
            throws SQLException, InvalidLoginException, ValidationException {
        
        InputValidator.validatePassword(newPassword);
        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null || customer.getStatus() == CustomerStatus.DELETED) {
            throw new InvalidLoginException("Authentication failed: Customer not found.");
        }

        String hashedCurrent = PasswordUtil.hashPassword(currentPassword);
        if (!customer.getPasswordHash().equals(hashedCurrent)) {
            throw new InvalidLoginException("Authentication failed: Current password does not match.");
        }

        customer.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        Connection conn = DBConnection.getConnection();
        try {
            boolean success = customerDAO.updateCustomer(customer);
            conn.commit();
            return success;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean resetPassword(String email, String securityQuestion, String answer, String newPassword) 
            throws SQLException, InvalidLoginException, ValidationException {
        
        InputValidator.validatePassword(newPassword);
        Customer customer = customerDAO.getCustomerByEmail(email);
        if (customer == null || customer.getStatus() == CustomerStatus.DELETED) {
            throw new InvalidLoginException("Reset failed: Account not found.");
        }

        if (!customer.getSecurityQuestion().equalsIgnoreCase(securityQuestion)) {
            throw new InvalidLoginException("Reset failed: Security question mismatch.");
        }

        String hashedAnswer = PasswordUtil.hashPassword(answer.trim().toLowerCase());
        if (!customer.getSecurityAnswerHash().equals(hashedAnswer)) {
            throw new InvalidLoginException("Reset failed: Incorrect security answer.");
        }

        customer.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        Connection conn = DBConnection.getConnection();
        try {
            boolean success = customerDAO.updateCustomer(customer);
            conn.commit();
            return success;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }
}
