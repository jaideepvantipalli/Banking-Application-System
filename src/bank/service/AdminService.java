package bank.service;

import java.sql.SQLException;
import java.util.List;
import bank.exception.InvalidLoginException;
import bank.model.Admin;
import bank.model.Customer;
import bank.model.Transaction;

/**
 * Service interface defining administrative tasks and operations.
 */
public interface AdminService {
    
    Admin login(String username, String password) throws SQLException, InvalidLoginException;
    
    List<Customer> viewAllCustomers() throws SQLException;
    
    List<Customer> searchCustomer(String keyword) throws SQLException;
    
    boolean freezeAccount(long accountNumber, String adminUsername) throws SQLException;
    
    boolean activateAccount(long accountNumber, String adminUsername) throws SQLException;
    
    boolean deleteCustomer(long customerId, String adminUsername) throws SQLException;
    
    List<Transaction> viewAllTransactions() throws SQLException;
    
    String generateSystemReport() throws SQLException;
}
