package bank.exception;

/**
 * Thrown when login credentials (username/email/password) are incorrect.
 * Checked Exception: Forces the calling code to handle failed logins.
 */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
