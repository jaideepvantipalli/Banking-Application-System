package bank.dao;

import java.sql.SQLException;
import java.util.List;
import bank.model.Account;
import bank.model.AccountStatus;

/**
 * Interface defining database operations for the ACCOUNTS table.
 */
public interface AccountDAO {
    
    boolean createAccount(Account account) throws SQLException;
    
    Account getAccountByNumber(long accountNumber) throws SQLException;
    
    Account getAccountByCustomerId(long customerId) throws SQLException;
    
    boolean updateBalance(long accountNumber, double balance) throws SQLException;
    
    boolean updateStatus(long accountNumber, AccountStatus status) throws SQLException;
    
    List<Account> getAllAccounts() throws SQLException;
}
