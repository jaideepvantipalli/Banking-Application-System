package bank.model;

import java.time.LocalDateTime;

/**
 * Entity representing a bank Account.
 * Demonstrates: Encapsulation.
 */
public class Account {
    private long accountNumber;
    private long customerId;
    private double balance;
    private AccountStatus status;
    private LocalDateTime createdAt;

    // Default Constructor
    public Account() {}

    // Parameterized Constructor
    public Account(long accountNumber, long customerId, double balance, AccountStatus status, LocalDateTime createdAt) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber=" + accountNumber +
                ", customerId=" + customerId +
                ", balance=INR " + String.format("%.2f", balance) +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
