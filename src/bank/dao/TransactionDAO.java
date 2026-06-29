package bank.dao;

import java.sql.SQLException;
import java.util.List;
import bank.model.Transaction;

/**
 * Interface defining database operations for the TRANSACTIONS table.
 */
public interface TransactionDAO {
    
    boolean insertTransaction(Transaction transaction) throws SQLException;
    
    List<Transaction> getTransactionsByAccountNumber(long accountNumber) throws SQLException;
    
    List<Transaction> getMiniStatement(long accountNumber, int limit) throws SQLException;
    
    List<Transaction> getAllTransactions() throws SQLException;
    
    List<Transaction> getMonthlyTransactions(int month, int year) throws SQLException;
}
