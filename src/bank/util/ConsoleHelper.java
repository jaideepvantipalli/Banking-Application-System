package bank.util;

/**
 * Utility class to assist in designing a beautiful, premium console layout.
 * Demonstrates: ANSI escape sequences, styled outputs.
 */
public class ConsoleHelper {

    // ANSI Escape codes for coloring outputs in terminal
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    
    // Foreground colors
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";
    public static final String PURPLE = "\u001B[35m";

    private ConsoleHelper() {
        // Prevent instantiation
    }

    /**
     * Prints a formatted header with borders.
     */
    public static void printHeader(String headerText) {
        printDivider();
        System.out.println(BOLD + CYAN + "   :: " + headerText.toUpperCase() + " ::" + RESET);
        printDivider();
    }

    /**
     * Prints a standardized section divider.
     */
    public static void printDivider() {
        System.out.println(BLUE + "========================================================================" + RESET);
    }

    /**
     * Prints a success alert in green.
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + BOLD + "✔ SUCCESS: " + RESET + message);
    }

    /**
     * Prints an error alert in red.
     */
    public static void printError(String message) {
        System.out.println(RED + BOLD + "✘ ERROR: " + RESET + message);
    }

    /**
     * Prints a warning alert in yellow.
     */
    public static void printWarning(String message) {
        System.out.println(YELLOW + BOLD + "⚠ WARNING: " + RESET + message);
    }

    /**
     * Clears the console screen (cross-platform compatible).
     */
    public static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // Fallback clear
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
}
