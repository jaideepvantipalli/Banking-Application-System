package bank.menu;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import bank.model.Admin;
import bank.model.Customer;
import bank.model.Transaction;
import bank.service.AdminService;
import bank.service.AdminServiceImpl;
import bank.util.ConsoleHelper;
import bank.util.DateUtil;

/**
 * Menu loaded when a bank Admin successfully logs in.
 * Enables user management, account controls, and reporting.
 */
public class AdminMenu {

    private final AdminService adminService = new AdminServiceImpl();
    private final Scanner scanner;
    private final Admin admin;

    public AdminMenu(Scanner scanner, Admin admin) {
        this.scanner = scanner;
        this.admin = admin;
    }

    public void show() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("Bank Control Panel");
            System.out.println(" Employee ID: " + admin.getAdminId() + " | Username: " + ConsoleHelper.BOLD + admin.getUsername() + ConsoleHelper.RESET);
            ConsoleHelper.printDivider();
            
            System.out.println(" 1. View All Registered Customers");
            System.out.println(" 2. Search Customer Profile");
            System.out.println(" 3. Freeze Customer Account");
            System.out.println(" 4. Activate Customer Account");
            System.out.println(" 5. Delete Customer Account (Soft Delete)");
            System.out.println(" 6. View All System Transactions");
            System.out.println(" 7. Generate Bank Financial Report");
            System.out.println(" 8. Logout Session");
            ConsoleHelper.printDivider();
            System.out.print("Enter your choice (1-8): ");

            String choiceStr = scanner.nextLine().trim();
            if (choiceStr.isEmpty()) continue;

            try {
                int choice = Integer.parseInt(choiceStr);
                switch (choice) {
                    case 1:
                        viewAllCustomers();
                        break;
                    case 2:
                        searchCustomer();
                        break;
                    case 3:
                        handleFreezeAccount();
                        break;
                    case 4:
                        handleActivateAccount();
                        break;
                    case 5:
                        handleDeleteCustomer();
                        break;
                    case 6:
                        viewAllTransactions();
                        break;
                    case 7:
                        generateSystemReport();
                        break;
                    case 8:
                        ConsoleHelper.printSuccess("Logged out of employee administrative session.");
                        holdConsole();
                        return;
                    default:
                        ConsoleHelper.printWarning("Invalid selection. Enter a number between 1 and 8.");
                        holdConsole();
                }
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Invalid choice format. Please enter a valid menu number.");
                holdConsole();
            }
        }
    }

    private void viewAllCustomers() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("All Registered Customers");
        try {
            List<Customer> list = adminService.viewAllCustomers();
            printCustomerList(list);
        } catch (SQLException e) {
            ConsoleHelper.printError("Database query failure: " + e.getMessage());
        }
        holdConsole();
    }

    private void searchCustomer() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Customer Directory Search");
        System.out.print("Enter search keyword (Name, Email, or Phone): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) return;

        try {
            List<Customer> list = adminService.searchCustomer(keyword);
            printCustomerList(list);
        } catch (SQLException e) {
            ConsoleHelper.printError("Database query failure: " + e.getMessage());
        }
        holdConsole();
    }

    private void printCustomerList(List<Customer> list) {
        if (list.isEmpty()) {
            System.out.println(" No matching customer records found.");
            return;
        }

        System.out.format(" %-8s | %-20s | %-25s | %-12s | %-10s | %-20s\n", 
                "Cust ID", "Full Name", "Email Address", "Phone", "Status", "Registered Date");
        System.out.println("---------------------------------------------------------------------------------------------------------");
        for (Customer c : list) {
            String statusColor = getStatusColor(c.getStatus().name());
            System.out.format(" %-8d | %-20s | %-25s | %-12s | %-19s | %-20s\n",
                    c.getCustomerId(),
                    c.getFullName(),
                    c.getEmail(),
                    c.getPhone(),
                    statusColor,
                    DateUtil.format(c.getCreatedAt()));
        }
    }

    private void handleFreezeAccount() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Freeze Account Dashboard");
        System.out.print("Enter Account Number to FREEZE: ");
        String accStr = scanner.nextLine().trim();
        if (accStr.isEmpty()) return;

        try {
            long accNum = Long.parseLong(accStr);
            boolean success = adminService.freezeAccount(accNum, admin.getUsername());
            if (success) {
                ConsoleHelper.printSuccess("Account number " + accNum + " is now FROZEN. All outgoing debits blocked.");
            } else {
                ConsoleHelper.printError("Could not freeze account. Please verify the account number.");
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid account number format.");
        } catch (SQLException e) {
            ConsoleHelper.printError("Database operation failed: " + e.getMessage());
        }
        holdConsole();
    }

    private void handleActivateAccount() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Activate Account Dashboard");
        System.out.print("Enter Account Number to ACTIVATE: ");
        String accStr = scanner.nextLine().trim();
        if (accStr.isEmpty()) return;

        try {
            long accNum = Long.parseLong(accStr);
            boolean success = adminService.activateAccount(accNum, admin.getUsername());
            if (success) {
                ConsoleHelper.printSuccess("Account number " + accNum + " is now ACTIVE and unlocked.");
            } else {
                ConsoleHelper.printError("Could not activate account. Please verify the account number.");
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid account number format.");
        } catch (SQLException e) {
            ConsoleHelper.printError("Database operation failed: " + e.getMessage());
        }
        holdConsole();
    }

    private void handleDeleteCustomer() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Soft Delete Customer Profile");
        System.out.print("Enter Customer ID to DELETE: ");
        String idStr = scanner.nextLine().trim();
        if (idStr.isEmpty()) return;

        try {
            long id = Long.parseLong(idStr);
            
            // Security double check
            System.out.print(ConsoleHelper.RED + "Are you sure you want to delete Customer ID " + id + "? (YES/NO): " + ConsoleHelper.RESET);
            String confirm = scanner.nextLine().trim();
            if (!"YES".equalsIgnoreCase(confirm)) {
                ConsoleHelper.printWarning("Deletion cancelled.");
                holdConsole();
                return;
            }

            boolean success = adminService.deleteCustomer(id, admin.getUsername());
            if (success) {
                ConsoleHelper.printSuccess("Customer ID " + id + " has been soft-deleted and all associated accounts closed.");
            } else {
                ConsoleHelper.printError("Could not delete Customer. Please verify the ID.");
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid customer ID format.");
        } catch (SQLException e) {
            ConsoleHelper.printError("Database operation failed: " + e.getMessage());
        }
        holdConsole();
    }

    private void viewAllTransactions() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("All System Transactions Logs");
        try {
            List<Transaction> list = adminService.viewAllTransactions();
            if (list.isEmpty()) {
                System.out.println(" No transactions recorded on system.");
            } else {
                System.out.format(" %-12s | %-12s | %-12s | %-12s | %-20s | %-25s\n", "Tx ID", "Acc Number", "Type", "Amount", "Date", "Description");
                System.out.println("------------------------------------------------------------------------------------------------------------------");
                for (Transaction t : list) {
                    String typeColor = getTransactionTypeColor(t.getTransactionType().name());
                    System.out.format(" %-12d | %-12d | %-21s | INR %-8.2f | %-20s | %-25s\n",
                            t.getTransactionId(), 
                            t.getAccountNumber(),
                            typeColor, 
                            t.getAmount(), 
                            DateUtil.format(t.getTransactionDate()),
                            t.getDescription());
                }
            }
        } catch (SQLException e) {
            ConsoleHelper.printError("Database query failure: " + e.getMessage());
        }
        holdConsole();
    }

    private void generateSystemReport() {
        ConsoleHelper.clearScreen();
        try {
            String report = adminService.generateSystemReport();
            System.out.print(report);
        } catch (SQLException e) {
            ConsoleHelper.printError("Database reporting failure: " + e.getMessage());
        }
        holdConsole();
    }

    private String getStatusColor(String status) {
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return ConsoleHelper.GREEN + ConsoleHelper.BOLD + status + ConsoleHelper.RESET;
        } else if ("FROZEN".equalsIgnoreCase(status)) {
            return ConsoleHelper.RED + ConsoleHelper.BOLD + status + ConsoleHelper.RESET;
        } else if ("DELETED".equalsIgnoreCase(status) || "CLOSED".equalsIgnoreCase(status)) {
            return ConsoleHelper.RED + status + ConsoleHelper.RESET;
        }
        return ConsoleHelper.YELLOW + status + ConsoleHelper.RESET;
    }

    private String getTransactionTypeColor(String type) {
        if ("DEPOSIT".equalsIgnoreCase(type) || "TRANSFER_IN".equalsIgnoreCase(type)) {
            return ConsoleHelper.GREEN + type + ConsoleHelper.RESET;
        } else {
            return ConsoleHelper.RED + type + ConsoleHelper.RESET;
        }
    }

    private void holdConsole() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
