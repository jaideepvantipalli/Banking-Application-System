package bank.menu;

import java.sql.SQLException;
import java.util.Scanner;
import bank.exception.DuplicateCustomerException;
import bank.exception.InvalidLoginException;
import bank.exception.ValidationException;
import bank.model.Customer;
import bank.model.Admin;
import bank.service.CustomerService;
import bank.service.CustomerServiceImpl;
import bank.service.AdminService;
import bank.service.AdminServiceImpl;
import bank.util.ConsoleHelper;

/**
 * Main entry point menu that coordinates logging in, registration, and admin access.
 * Demonstrates: Exception Handling, Scanner handling.
 */
public class LoginMenu {

    private final CustomerService customerService = new CustomerServiceImpl();
    private final AdminService adminService = new AdminServiceImpl();
    private final Scanner scanner;

    public LoginMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("Welcome to Titan Online Banking");
            System.out.println(" 1. Customer Login");
            System.out.println(" 2. Open New Bank Account (Register)");
            System.out.println(" 3. Forgot Password / Security Reset");
            System.out.println(" 4. Admin Login");
            System.out.println(" 5. Exit System");
            ConsoleHelper.printDivider();
            System.out.print("Enter your choice (1-5): ");

            String choiceStr = scanner.nextLine().trim();
            if (choiceStr.isEmpty()) continue;

            try {
                int choice = Integer.parseInt(choiceStr);
                switch (choice) {
                    case 1:
                        handleCustomerLogin();
                        break;
                    case 2:
                        handleCustomerRegistration();
                        break;
                    case 3:
                        handleForgotPassword();
                        break;
                    case 4:
                        handleAdminLogin();
                        break;
                    case 5:
                        ConsoleHelper.printSuccess("Thank you for banking with Titan Bank. Goodbye!");
                        return;
                    default:
                        ConsoleHelper.printWarning("Invalid choice. Please enter a number between 1 and 5.");
                        holdConsole();
                }
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Invalid input. Please enter a valid number.");
                holdConsole();
            }
        }
    }

    private void handleCustomerLogin() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Customer Login Gateway");
        System.out.print("Enter Registered Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        try {
            Customer loggedInCustomer = customerService.login(email, password);
            ConsoleHelper.printSuccess("Login successful! Welcome back, " + loggedInCustomer.getFullName());
            holdConsole();
            
            // Redirect to the customer actions menu
            new CustomerMenu(scanner, loggedInCustomer).show();
            
        } catch (InvalidLoginException e) {
            ConsoleHelper.printError(e.getMessage());
            holdConsole();
        } catch (SQLException e) {
            ConsoleHelper.printError("Database access error occurred: " + e.getMessage());
            holdConsole();
        }
    }

    private void handleCustomerRegistration() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Open Titan Savings Account");
        
        Customer customer = new Customer();
        try {
            System.out.print("Enter First Name: ");
            customer.setFirstName(scanner.nextLine().trim());
            System.out.print("Enter Last Name: ");
            customer.setLastName(scanner.nextLine().trim());
            System.out.print("Enter Email Address: ");
            customer.setEmail(scanner.nextLine().trim());
            System.out.print("Enter 10-Digit Mobile Number: ");
            customer.setPhone(scanner.nextLine().trim());
            System.out.print("Enter Password (min 8 chars): ");
            customer.setPasswordHash(scanner.nextLine().trim());
            
            System.out.println("\nSet Security Question for Password Recovery:");
            System.out.println(" - What is your favorite pet?");
            System.out.println(" - What is your mother's maiden name?");
            System.out.println(" - What was the name of your first school?");
            System.out.print("Type your chosen question: ");
            customer.setSecurityQuestion(scanner.nextLine().trim());
            System.out.print("Enter Answer: ");
            customer.setSecurityAnswerHash(scanner.nextLine().trim());

            System.out.print("\nEnter Initial Deposit Amount (Min INR 500.00): ");
            double deposit = Double.parseDouble(scanner.nextLine().trim());

            Customer registered = customerService.registerCustomer(customer, deposit);
            ConsoleHelper.printSuccess("Congratulations! Account opened successfully.");
            System.out.println("Your generated Customer ID is: " + registered.getCustomerId());
            System.out.println("Email login credentials: " + registered.getEmail());
            holdConsole();

        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid amount format. Registration aborted.");
            holdConsole();
        } catch (ValidationException | DuplicateCustomerException e) {
            ConsoleHelper.printError(e.getMessage());
            holdConsole();
        } catch (SQLException e) {
            ConsoleHelper.printError("Database system failure during registration: " + e.getMessage());
            holdConsole();
        }
    }

    private void handleForgotPassword() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Secure Password Reset Gate");
        System.out.print("Enter Registered Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Security Question exact text: ");
        String question = scanner.nextLine().trim();
        System.out.print("Enter Answer: ");
        String answer = scanner.nextLine().trim();
        System.out.print("Enter New Password (min 8 chars): ");
        String newPass = scanner.nextLine().trim();

        try {
            boolean success = customerService.resetPassword(email, question, answer, newPass);
            if (success) {
                ConsoleHelper.printSuccess("Password updated successfully. You can now login with your new password.");
            } else {
                ConsoleHelper.printError("Reset failed. Please verify your entries.");
            }
            holdConsole();
        } catch (InvalidLoginException | ValidationException e) {
            ConsoleHelper.printError(e.getMessage());
            holdConsole();
        } catch (SQLException e) {
            ConsoleHelper.printError("Database system failure: " + e.getMessage());
            holdConsole();
        }
    }

    private void handleAdminLogin() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Bank Employee Gateway");
        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        try {
            Admin loggedInAdmin = adminService.login(username, password);
            ConsoleHelper.printSuccess("Admin authentication successful!");
            holdConsole();
            
            // Redirect to Admin menu
            new AdminMenu(scanner, loggedInAdmin).show();
            
        } catch (InvalidLoginException e) {
            ConsoleHelper.printError(e.getMessage());
            holdConsole();
        } catch (SQLException e) {
            ConsoleHelper.printError("Database system failure: " + e.getMessage());
            holdConsole();
        }
    }

    private void holdConsole() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
