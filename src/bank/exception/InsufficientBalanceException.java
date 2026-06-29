package bank.exception;

/**
 * Thrown when an account does not have enough balance to complete a transaction,
 * or falls below the minimum balance requirement of INR 500.
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
