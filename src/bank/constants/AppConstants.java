package bank.constants;

/**
 * Global Constants for the Online Banking System.
 */
public class AppConstants {
    public static final String DB_PROPERTIES_FILE = "db.properties";
    
    // Banking Business Rules
    public static final double MINIMUM_BALANCE = 500.00;
    
    // Status Constants
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_FROZEN = "FROZEN";
    public static final String STATUS_DELETED = "DELETED";
    
    // Transaction Types
    public static final String TX_DEPOSIT = "DEPOSIT";
    public static final String TX_WITHDRAWAL = "WITHDRAWAL";
    public static final String TX_TRANSFER_IN = "TRANSFER_IN";
    public static final String TX_TRANSFER_OUT = "TRANSFER_OUT";

    private AppConstants() {
        // Prevent instantiation
    }
}
