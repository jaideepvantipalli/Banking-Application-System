package bank.service;

import java.sql.SQLException;
import bank.exception.DuplicateCustomerException;
import bank.exception.InvalidLoginException;
import bank.exception.ValidationException;
import bank.model.Customer;

/**
 * Service interface for customer-related business logic.
 * Demonstrates: Abstraction, Business validations.
 */
public interface CustomerService {
    
    /**
     * Registers a new customer and automatically opens an active bank account.
     * Enforces minimum deposit logic and hashes password before storing.
     */
    Customer registerCustomer(Customer customer, double initialDeposit) 
            throws SQLException, DuplicateCustomerException, ValidationException;
            
    Customer login(String email, String password) throws SQLException, InvalidLoginException;
    
    Customer getProfile(long customerId) throws SQLException;
    
    boolean updateProfile(Customer customer) throws SQLException, ValidationException;
    
    boolean changePassword(long customerId, String currentPassword, String newPassword) 
            throws SQLException, InvalidLoginException, ValidationException;
            
    boolean resetPassword(String email, String securityQuestion, String answer, String newPassword) 
            throws SQLException, InvalidLoginException, ValidationException;
}
