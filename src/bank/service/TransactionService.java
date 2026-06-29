package bank.service;

import java.sql.SQLException;
import java.util.List;
import bank.model.Transaction;

/**
 * Service interface for querying account transaction history.
 */
public interface TransactionService {
    
    List<Transaction> getTransactionHistory(long accountNumber) throws SQLException;
    
    List<Transaction> getMiniStatement(long accountNumber) throws SQLException;
}
