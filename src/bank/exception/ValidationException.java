package bank.exception;

/**
 * Thrown when any user input fails formatting or length validations
 * (e.g., invalid email, too short password, invalid phone number formats).
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
