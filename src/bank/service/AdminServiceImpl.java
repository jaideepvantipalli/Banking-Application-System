package bank.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import bank.config.DBConnection;
import bank.dao.AccountDAO;
import bank.dao.AccountDAOImpl;
import bank.dao.AdminDAO;
import bank.dao.AdminDAOImpl;
import bank.dao.CustomerDAO;
import bank.dao.CustomerDAOImpl;
import bank.dao.TransactionDAO;
import bank.dao.TransactionDAOImpl;
import bank.exception.InvalidLoginException;
import bank.model.Account;
import bank.model.AccountStatus;
import bank.model.Admin;
import bank.model.Customer;
import bank.model.Transaction;
import bank.util.PasswordUtil;

/**
 * Concrete implementation of AdminService.
 * Coordinates AdminDAO, CustomerDAO, AccountDAO, and TransactionDAO.
 * Handles system administrative functions and reports.
 */
public class AdminServiceImpl implements AdminService {

    private final AdminDAO adminDAO = new AdminDAOImpl();
    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    @Override
    public Admin login(String username, String password) throws SQLException, InvalidLoginException {
        Admin admin = adminDAO.getAdminByUsername(username);
        if (admin == null) {
            throw new InvalidLoginException("Admin Login failed: Username not found.");
        }

        String hashedInput = PasswordUtil.hashPassword(password);
        if (!admin.getPasswordHash().equals(hashedInput)) {
            throw new InvalidLoginException("Admin Login failed: Incorrect password.");
        }

        // Log login audit
        adminDAO.insertAuditLog("ADMIN_LOGIN", username, "Admin logged in successfully.");
        return admin;
    }

    @Override
    public List<Customer> viewAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    @Override
    public List<Customer> searchCustomer(String keyword) throws SQLException {
        return customerDAO.searchCustomers(keyword);
    }

    @Override
    public boolean freezeAccount(long accountNumber, String adminUsername) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            boolean success = accountDAO.updateStatus(accountNumber, AccountStatus.FROZEN);
            if (success) {
                adminDAO.insertAuditLog("ACCOUNT_FREEZE", adminUsername, "Account number " + accountNumber + " was frozen.");
            }
            conn.commit();
            return success;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean activateAccount(long accountNumber, String adminUsername) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            boolean success = accountDAO.updateStatus(accountNumber, AccountStatus.ACTIVE);
            if (success) {
                adminDAO.insertAuditLog("ACCOUNT_ACTIVATION", adminUsername, "Account number " + accountNumber + " was activated.");
            }
            conn.commit();
            return success;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean deleteCustomer(long customerId, String adminUsername) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            // Soft delete customer records
            boolean customerDeleted = customerDAO.deleteCustomer(customerId);
            
            // Close any associated accounts
            Account account = accountDAO.getAccountByCustomerId(customerId);
            if (account != null) {
                accountDAO.updateStatus(account.getAccountNumber(), AccountStatus.CLOSED);
            }
            
            if (customerDeleted) {
                adminDAO.insertAuditLog("CUSTOMER_DELETE", adminUsername, "Customer ID " + customerId + " and their accounts were closed/deleted.");
            }
            
            conn.commit();
            return customerDeleted;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public List<Transaction> viewAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }

    @Override
    public String generateSystemReport() throws SQLException {
        int totalCustomers = adminDAO.getTotalCustomersCount();
        double totalDeposits = adminDAO.getTotalDepositsAmount();
        double totalWithdrawals = adminDAO.getTotalWithdrawalsAmount();
        List<Customer> topCustomers = adminDAO.getTopCustomers(5); // Top 5 customers

        StringBuilder sb = new StringBuilder();
        sb.append("\n=======================================================\n");
        sb.append("               ENTERPRISE SYSTEM REPORT                \n");
        sb.append("=======================================================\n");
        sb.append(String.format(" Total Active Customers: %d\n", totalCustomers));
        sb.append(String.format(" Total Bank Liabilities (Deposits): INR %.2f\n", totalDeposits));
        sb.append(String.format(" Total Cash Outflows (Withdrawals): INR %.2f\n", totalWithdrawals));
        sb.append("-------------------------------------------------------\n");
        sb.append(" TOP 5 HIGH-NET-WORTH CUSTOMERS:\n");
        sb.append(String.format(" %-12s | %-20s | %-12s\n", "Cust ID", "Full Name", "Balance"));
        sb.append("-------------------------------------------------------\n");
        
        for (Customer c : topCustomers) {
            Account acc = accountDAO.getAccountByCustomerId(c.getCustomerId());
            double bal = (acc != null) ? acc.getBalance() : 0.00;
            sb.append(String.format(" %-12d | %-20s | INR %-12.2f\n", 
                      c.getCustomerId(), c.getFullName(), bal));
        }
        sb.append("=======================================================\n");
        
        return sb.toString();
    }
}
