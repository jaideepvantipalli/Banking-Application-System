package bank.exception;

/**
 * Thrown when trying to register a customer with an email or phone number 
 * that already exists in the system.
 */
public class DuplicateCustomerException extends Exception {
    public DuplicateCustomerException(String message) {
        super(message);
    }
}
