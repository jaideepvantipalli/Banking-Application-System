package bank.exception;

/**
 * Thrown when attempting to perform financial transactions (withdrawal, transfer) 
 * on an account that has been frozen by the Administrator.
 */
public class AccountFrozenException extends Exception {
    public AccountFrozenException(String message) {
        super(message);
    }
}
