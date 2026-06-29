package bank.model;

import java.time.LocalDateTime;

/**
 * Entity representing a banking Transaction.
 * Demonstrates: Encapsulation, Comparable interface for sorting transaction history.
 */
public class Transaction implements Comparable<Transaction> {
    private long transactionId;
    private long accountNumber;
    private TransactionType transactionType;
    private double amount;
    private LocalDateTime transactionDate;
    private Long referenceAccount; // Can be null for deposits/withdrawals
    private String description;

    // Default Constructor
    public Transaction() {}

    // Parameterized Constructor
    public Transaction(long transactionId, long accountNumber, TransactionType transactionType, 
                       double amount, LocalDateTime transactionDate, Long referenceAccount, String description) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.referenceAccount = referenceAccount;
        this.description = description;
    }

    // Getters and Setters
    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Long getReferenceAccount() {
        return referenceAccount;
    }

    public void setReferenceAccount(Long referenceAccount) {
        this.referenceAccount = referenceAccount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Sorts transactions chronologically descending (newest first).
     * If dates are equal, falls back to sorting by transactionId descending.
     */
    @Override
    public int compareTo(Transaction other) {
        if (this.transactionDate == null || other.transactionDate == null) {
            return 0;
        }
        int dateCompare = other.transactionDate.compareTo(this.transactionDate);
        if (dateCompare == 0) {
            return Long.compare(other.transactionId, this.transactionId);
        }
        return dateCompare;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + transactionId +
                ", account=" + accountNumber +
                ", type=" + transactionType +
                ", amount=INR " + String.format("%.2f", amount) +
                ", date=" + transactionDate +
                ", refAccount=" + (referenceAccount != null ? referenceAccount : "N/A") +
                ", desc='" + description + '\'' +
                '}';
    }
}
