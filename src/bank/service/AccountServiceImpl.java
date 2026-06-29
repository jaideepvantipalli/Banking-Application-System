package bank.service;

import java.sql.Connection;
import java.sql.SQLException;
import bank.config.DBConnection;
import bank.dao.AccountDAO;
import bank.dao.AccountDAOImpl;
import bank.dao.TransactionDAO;
import bank.dao.TransactionDAOImpl;
import bank.exception.AccountFrozenException;
import bank.exception.InsufficientBalanceException;
import bank.exception.ValidationException;
import bank.model.Account;
import bank.model.AccountStatus;
import bank.model.Transaction;
import bank.model.TransactionType;
import bank.util.InputValidator;

/**
 * Concrete implementation of AccountService.
 * Coordinates AccountDAO and TransactionDAO.
 * Handles deposits, withdrawals, and ACID money transfers.
 */
public class AccountServiceImpl implements AccountService {

    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final TransactionDAO transactionDAO = new TransactionDAOImpl();

    @Override
    public Account getAccountDetails(long customerId) throws SQLException {
        return accountDAO.getAccountByCustomerId(customerId);
    }

    @Override
    public double checkBalance(long accountNumber) throws SQLException {
        Account acc = accountDAO.getAccountByNumber(accountNumber);
        return acc != null ? acc.getBalance() : 0.00;
    }

    @Override
    public boolean deposit(long accountNumber, double amount) throws SQLException, ValidationException {
        InputValidator.validateAmount(amount);
        
        Connection conn = DBConnection.getConnection();
        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new ValidationException("Deposit failed: Account not found.");
            }
            if (account.getStatus() == AccountStatus.CLOSED) {
                throw new ValidationException("Deposit failed: Account is closed.");
            }

            // Calculate new balance
            double newBalance = account.getBalance() + amount;
            accountDAO.updateBalance(accountNumber, newBalance);

            // Record transaction
            Transaction tx = new Transaction();
            tx.setAccountNumber(accountNumber);
            tx.setTransactionType(TransactionType.DEPOSIT);
            tx.setAmount(amount);
            tx.setDescription("Cash Deposit");
            transactionDAO.insertTransaction(tx);

            conn.commit();
            return true;
        } catch (Exception e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean withdraw(long accountNumber, double amount) 
            throws SQLException, InsufficientBalanceException, AccountFrozenException, ValidationException {
        
        InputValidator.validateAmount(amount);
        
        Connection conn = DBConnection.getConnection();
        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new ValidationException("Withdrawal failed: Account not found.");
            }
            if (account.getStatus() == AccountStatus.FROZEN) {
                throw new AccountFrozenException("Withdrawal failed: Account is Frozen. Please contact the administrator.");
            }
            if (account.getStatus() == AccountStatus.CLOSED) {
                throw new ValidationException("Withdrawal failed: Account is Closed.");
            }

            // Enforce Minimum Balance business rule of INR 500
            if (account.getBalance() - amount < 500.00) {
                throw new InsufficientBalanceException("Withdrawal failed: Insufficient funds. Minimum balance of INR 500.00 must be maintained.");
            }

            double newBalance = account.getBalance() - amount;
            accountDAO.updateBalance(accountNumber, newBalance);

            // Record transaction
            Transaction tx = new Transaction();
            tx.setAccountNumber(accountNumber);
            tx.setTransactionType(TransactionType.WITHDRAWAL);
            tx.setAmount(amount);
            tx.setDescription("Cash Withdrawal");
            transactionDAO.insertTransaction(tx);

            conn.commit();
            return true;
        } catch (Exception e) {
            conn.rollback();
            throw e;
        }
    }

    @Override
    public boolean transfer(long senderAccNumber, long receiverAccNumber, double amount) 
            throws SQLException, InsufficientBalanceException, AccountFrozenException, ValidationException {
        
        InputValidator.validateAmount(amount);
        if (senderAccNumber == receiverAccNumber) {
            throw new ValidationException("Transfer failed: Cannot transfer money to the same account.");
        }

        Connection conn = DBConnection.getConnection();
        try {
            Account sender = accountDAO.getAccountByNumber(senderAccNumber);
            Account receiver = accountDAO.getAccountByNumber(receiverAccNumber);

            if (sender == null) {
                throw new ValidationException("Transfer failed: Sender account not found.");
            }
            if (receiver == null) {
                throw new ValidationException("Transfer failed: Recipient account not found.");
            }

            // Business Rules Validations
            if (sender.getStatus() == AccountStatus.FROZEN) {
                throw new AccountFrozenException("Transfer failed: Sender account is Frozen.");
            }
            if (sender.getStatus() == AccountStatus.CLOSED) {
                throw new ValidationException("Transfer failed: Sender account is Closed.");
            }
            if (receiver.getStatus() != AccountStatus.ACTIVE) {
                throw new ValidationException("Transfer failed: Recipient account is inactive or frozen.");
            }

            // Enforce Minimum Balance of INR 500
            if (sender.getBalance() - amount < 500.00) {
                throw new InsufficientBalanceException("Transfer failed: Insufficient funds. Minimum balance of INR 500.00 must be maintained.");
            }

            // 1. Debit Sender
            accountDAO.updateBalance(senderAccNumber, sender.getBalance() - amount);
            
            // 2. Credit Receiver
            accountDAO.updateBalance(receiverAccNumber, receiver.getBalance() + amount);

            // 3. Log Sender Transaction (Debit)
            Transaction debitTx = new Transaction();
            debitTx.setAccountNumber(senderAccNumber);
            debitTx.setTransactionType(TransactionType.TRANSFER_OUT);
            debitTx.setAmount(amount);
            debitTx.setReferenceAccount(receiverAccNumber);
            debitTx.setDescription("Transfer to Account: " + receiverAccNumber);
            transactionDAO.insertTransaction(debitTx);

            // 4. Log Receiver Transaction (Credit)
            Transaction creditTx = new Transaction();
            creditTx.setAccountNumber(receiverAccNumber);
            creditTx.setTransactionType(TransactionType.TRANSFER_IN);
            creditTx.setAmount(amount);
            creditTx.setReferenceAccount(senderAccNumber);
            creditTx.setDescription("Transfer from Account: " + senderAccNumber);
            transactionDAO.insertTransaction(creditTx);

            // Commit transaction atomically
            conn.commit();
            return true;
        } catch (Exception e) {
            // Revert changes if any operation fails
            conn.rollback();
            throw e;
        }
    }
}
