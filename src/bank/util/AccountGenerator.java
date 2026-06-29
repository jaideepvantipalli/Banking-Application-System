package bank.util;

import java.util.Random;

/**
 * Utility class to generate secure transaction references and mock identifiers.
 * Note: Database handles actual account number generation via sequences,
 * but this is useful for virtual transaction tracking and OTPs.
 */
public class AccountGenerator {
    private static final Random random = new Random();

    private AccountGenerator() {
        // Prevent instantiation
    }

    /**
     * Generates a unique transaction reference number format.
     * Format: TXN-Timestamp-RandomNumber
     */
    public static String generateTransactionReference() {
        long timestamp = System.currentTimeMillis();
        int randNum = 100000 + random.nextInt(900000); // 6-digit random number
        return "TXN-" + timestamp + "-" + randNum;
    }

    /**
     * Generates a temporary 6-digit verification code/OTP.
     */
    public static String generateOTP() {
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}
