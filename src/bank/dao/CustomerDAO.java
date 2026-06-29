package bank.dao;

import java.sql.SQLException;
import java.util.List;
import bank.model.Customer;
import bank.exception.DuplicateCustomerException;

/**
 * Interface defining database operations for the CUSTOMERS table.
 * Demonstrates: Abstraction, Polymorphism, Interfaces.
 */
public interface CustomerDAO {
    
    /**
     * Inserts a new customer record.
     * @param customer Customer model object
     * @return true if insertion succeeds
     * @throws SQLException if database error occurs
     * @throws DuplicateCustomerException if email or phone is already registered
     */
    boolean insertCustomer(Customer customer) throws SQLException, DuplicateCustomerException;
    
    Customer getCustomerById(long customerId) throws SQLException;
    
    Customer getCustomerByEmail(String email) throws SQLException;
    
    Customer getCustomerByPhone(String phone) throws SQLException;
    
    boolean updateCustomer(Customer customer) throws SQLException;
    
    boolean deleteCustomer(long customerId) throws SQLException;
    
    List<Customer> getAllCustomers() throws SQLException;
    
    List<Customer> searchCustomers(String keyword) throws SQLException;
}
