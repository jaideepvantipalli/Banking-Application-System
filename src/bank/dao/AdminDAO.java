package bank.dao;

import java.sql.SQLException;
import java.util.List;
import bank.model.Admin;
import bank.model.Customer;

/**
 * Interface defining database operations for administrative controls and reporting.
 */
public interface AdminDAO {
    
    Admin getAdminByUsername(String username) throws SQLException;
    
    boolean insertAdmin(Admin admin) throws SQLException;
    
    // Administrative Dashboard and Reports
    int getTotalCustomersCount() throws SQLException;
    
    double getTotalDepositsAmount() throws SQLException;
    
    double getTotalWithdrawalsAmount() throws SQLException;
    
    List<Customer> getTopCustomers(int limit) throws SQLException;
    
    boolean insertAuditLog(String action, String performedBy, String details) throws SQLException;
}
