package bank.service;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import bank.dao.TransactionDAO;
import bank.dao.TransactionDAOImpl;
import bank.model.Transaction;

/**
 * Concrete implementation of TransactionService.
 */
public class TransactionServiceImpl implements TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    @Override
    public List<Transaction> getTransactionHistory(long accountNumber) throws SQLException {
        List<Transaction> list = transactionDAO.getTransactionsByAccountNumber(accountNumber);
        
        // Demonstrating Collections framework sorting utilizing our Transaction class' Comparable implementation
        Collections.sort(list);
        return list;
    }

    @Override
    public List<Transaction> getMiniStatement(long accountNumber) throws SQLException {
        // Fetch top 10 recent transactions
        List<Transaction> list = transactionDAO.getMiniStatement(accountNumber, 10);
        
        // Sort explicitly to verify ordering
        Collections.sort(list);
        return list;
    }
}
