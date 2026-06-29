package bank.service;

import java.sql.SQLException;
import bank.exception.AccountFrozenException;
import bank.exception.InsufficientBalanceException;
import bank.exception.ValidationException;
import bank.model.Account;

/**
 * Service interface for account-related financial transactions.
 * Enforces banking business rules (minimum balance, frozen checks).
 */
public interface AccountService {
    
    Account getAccountDetails(long customerId) throws SQLException;
    
    double checkBalance(long accountNumber) throws SQLException;
    
    boolean deposit(long accountNumber, double amount) 
            throws SQLException, ValidationException;
            
    boolean withdraw(long accountNumber, double amount) 
            throws SQLException, InsufficientBalanceException, AccountFrozenException, ValidationException;
            
    boolean transfer(long senderAccNumber, long receiverAccNumber, double amount) 
            throws SQLException, InsufficientBalanceException, AccountFrozenException, ValidationException;
}
