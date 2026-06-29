package bank;

import java.util.Scanner;
import bank.config.DBConnection;
import bank.menu.LoginMenu;
import bank.util.ConsoleHelper;

/**
 * Main bootstrap class for the Titan Online Banking System.
 * Coordinates system startup, entry menu, and resource cleanup on exit.
 */
public class Main {
    public static void main(String[] args) {
        ConsoleHelper.clearScreen();
        System.out.println("Bootstrapping system components...");
        
        // Try-with-Resources on the Scanner ensures the standard input stream is closed on program exit.
        try (Scanner scanner = new Scanner(System.in)) {
            LoginMenu loginMenu = new LoginMenu(scanner);
            loginMenu.show();
        } catch (Exception e) {
            ConsoleHelper.printError("A critical system crash occurred in JVM main thread: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Guarantee that the Oracle database connection is closed when the JVM shuts down
            ConsoleHelper.printWarning("Shutting down... Releasing database connections.");
            DBConnection.closeConnection();
            System.out.println("Goodbye!");
        }
    }
}
