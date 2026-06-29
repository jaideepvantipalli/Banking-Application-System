package bank.util;

import java.util.regex.Pattern;
import bank.exception.ValidationException;

/**
 * Utility class to validate customer and admin inputs.
 * Demonstrates: Regular Expressions, custom exception throwing.
 */
public class InputValidator {

    // Regex patterns for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$"); // Standard 10-digit Indian numbers
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]{2,50}$");

    private InputValidator() {
        // Prevent instantiation
    }

    public static void validateName(String name, String fieldName) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            throw new ValidationException(fieldName + " must contain only alphabets (2 to 50 characters).");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format (e.g. user@bank.com).");
        }
    }

    public static void validatePhone(String phone) throws ValidationException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new ValidationException("Phone number cannot be empty.");
        }
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new ValidationException("Phone number must be exactly 10 digits.");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long.");
        }
    }

    public static void validateAmount(double amount) throws ValidationException {
        if (amount <= 0) {
            throw new ValidationException("Amount must be greater than zero.");
        }
    }

    public static void validateAccountNumber(long accountNumber) throws ValidationException {
        if (accountNumber < 500000000L) {
            throw new ValidationException("Invalid account number format.");
        }
    }
}
