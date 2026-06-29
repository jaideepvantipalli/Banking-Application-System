package bank.menu;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import bank.exception.AccountFrozenException;
import bank.exception.InsufficientBalanceException;
import bank.exception.InvalidLoginException;
import bank.exception.ValidationException;
import bank.model.Account;
import bank.model.Customer;
import bank.model.Transaction;
import bank.service.AccountService;
import bank.service.AccountServiceImpl;
import bank.service.CustomerService;
import bank.service.CustomerServiceImpl;
import bank.service.TransactionService;
import bank.service.TransactionServiceImpl;
import bank.util.ConsoleHelper;
import bank.util.DateUtil;

/**
 * Menu loaded when a customer successfully logs in.
 * Enables transfers, statements, deposits, and profile changes.
 */
public class CustomerMenu {

    private final CustomerService customerService = new CustomerServiceImpl();
    private final AccountService accountService = new AccountServiceImpl();
    private final TransactionService transactionService = new TransactionServiceImpl();
    
    private final Scanner scanner;
    private Customer customer;
    private Account account;

    public CustomerMenu(Scanner scanner, Customer customer) {
        this.scanner = scanner;
        this.customer = customer;
        resolveAccount();
    }

    private void resolveAccount() {
        try {
            this.account = accountService.getAccountDetails(customer.getCustomerId());
        } catch (SQLException e) {
            ConsoleHelper.printError("Could not resolve account details: " + e.getMessage());
        }
    }

    public void show() {
        while (true) {
            resolveAccount(); // Refresh balance and status
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("Customer Operations Desk");
            System.out.println(" Welcome: " + ConsoleHelper.BOLD + customer.getFullName() + ConsoleHelper.RESET);
            System.out.println(" Account No: " + (account != null ? account.getAccountNumber() : "N/A"));
            System.out.println(" Status: " + (account != null ? getStatusColor(account.getStatus().name()) : "N/A"));
            System.out.println(" Balance: " + ConsoleHelper.BOLD + "INR " + (account != null ? String.format("%.2f", account.getBalance()) : "0.00") + ConsoleHelper.RESET);
            ConsoleHelper.printDivider();
            
            System.out.println(" 1. View Profile");
            System.out.println(" 2. View Account Details");
            System.out.println(" 3. Deposit Cash");
            System.out.println(" 4. Withdraw Cash");
            System.out.println(" 5. Transfer Money");
            System.out.println(" 6. View Mini Statement (Last 10 Txns)");
            System.out.println(" 7. View Complete Transaction History");
            System.out.println(" 8. Update Profile Contact");
            System.out.println(" 9. Change Login Password");
            System.out.println(" 10. Logout");
            ConsoleHelper.printDivider();
            System.out.print("Enter your choice (1-10): ");

            String choiceStr = scanner.nextLine().trim();
            if (choiceStr.isEmpty()) continue;

            try {
                int choice = Integer.parseInt(choiceStr);
                switch (choice) {
                    case 1:
                        viewProfile();
                        break;
                    case 2:
                        viewAccountDetails();
                        break;
                    case 3:
                        handleDeposit();
                        break;
                    case 4:
                        handleWithdrawal();
                        break;
                    case 5:
                        handleTransfer();
                        break;
                    case 6:
                        viewMiniStatement();
                        break;
                    case 7:
                        viewTransactionHistory();
                        break;
                    case 8:
                        handleUpdateProfile();
                        break;
                    case 9:
                        handleChangePassword();
                        break;
                    case 10:
                        ConsoleHelper.printSuccess("Logged out of customer session.");
                        holdConsole();
                        return;
                    default:
                        ConsoleHelper.printWarning("Invalid range choice. Enter a number between 1 and 10.");
                        holdConsole();
                }
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Invalid format. Please enter a valid menu number.");
                holdConsole();
            }
        }
    }

    private void viewProfile() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Customer Identity Card");
        System.out.println(" Customer ID:   " + customer.getCustomerId());
        System.out.println(" First Name:    " + customer.getFirstName());
        System.out.println(" Last Name:     " + customer.getLastName());
        System.out.println(" Email Address: " + customer.getEmail());
        System.out.println(" Mobile Number: " + customer.getPhone());
        System.out.println(" Status:        " + customer.getStatus());
        System.out.println(" Member Since:  " + DateUtil.format(customer.getCreatedAt()));
        holdConsole();
    }

    private void viewAccountDetails() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Account Ledger Summary");
        if (account == null) {
            ConsoleHelper.printError("No bank account found associated with this Customer profile.");
        } else {
            System.out.println(" Account Number:  " + account.getAccountNumber());
            System.out.println(" Primary Holder:  " + customer.getFullName());
            System.out.println(" Available Cash:  INR " + String.format("%.2f", account.getBalance()));
            System.out.println(" Ledger Status:   " + getStatusColor(account.getStatus().name()));
            System.out.println(" Opening Date:    " + DateUtil.format(account.getCreatedAt()));
        }
        holdConsole();
    }

    private void handleDeposit() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Cash Deposit Desk");
        if (account == null) {
            ConsoleHelper.printError("Transaction aborted: No active account resolved.");
            holdConsole();
            return;
        }
        
        System.out.print("Enter Cash Deposit Amount (INR): ");
        String amtStr = scanner.nextLine().trim();
        try {
            double amount = Double.parseDouble(amtStr);
            boolean success = accountService.deposit(account.getAccountNumber(), amount);
            if (success) {
                ConsoleHelper.printSuccess("INR " + String.format("%.2f", amount) + " successfully credited to your ledger.");
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid amount formatting.");
        } catch (ValidationException | SQLException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        holdConsole();
    }

    private void handleWithdrawal() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Cash Withdrawal Dispenser");
        if (account == null) {
            ConsoleHelper.printError("Transaction aborted: No active account resolved.");
            holdConsole();
            return;
        }

        System.out.print("Enter Cash Withdrawal Amount (INR): ");
        String amtStr = scanner.nextLine().trim();
        try {
            double amount = Double.parseDouble(amtStr);
            boolean success = accountService.withdraw(account.getAccountNumber(), amount);
            if (success) {
                ConsoleHelper.printSuccess("INR " + String.format("%.2f", amount) + " dispensed. Please collect your cash.");
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid amount formatting.");
        } catch (ValidationException | InsufficientBalanceException | AccountFrozenException | SQLException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        holdConsole();
    }

    private void handleTransfer() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Electronic Fund Transfer Gateway");
        if (account == null) {
            ConsoleHelper.printError("Transaction aborted: No active account resolved.");
            holdConsole();
            return;
        }

        System.out.print("Enter Recipient Account Number: ");
        String recStr = scanner.nextLine().trim();
        System.out.print("Enter Transfer Amount (INR): ");
        String amtStr = scanner.nextLine().trim();

        try {
            long recipientAcc = Long.parseLong(recStr);
            double amount = Double.parseDouble(amtStr);
            
            boolean success = accountService.transfer(account.getAccountNumber(), recipientAcc, amount);
            if (success) {
                ConsoleHelper.printSuccess("Transfer successful! INR " + String.format("%.2f", amount) + " transferred to Account " + recipientAcc);
            }
        } catch (NumberFormatException e) {
            ConsoleHelper.printError("Invalid account number or amount layout.");
        } catch (ValidationException | InsufficientBalanceException | AccountFrozenException | SQLException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        holdConsole();
    }

    private void viewMiniStatement() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Mini Statement (Last 10 Txns)");
        if (account == null) {
            ConsoleHelper.printError("Unable to query transaction history.");
            holdConsole();
            return;
        }

        try {
            List<Transaction> list = transactionService.getMiniStatement(account.getAccountNumber());
            printTransactions(list);
        } catch (SQLException e) {
            ConsoleHelper.printError("Database query error: " + e.getMessage());
        }
        holdConsole();
    }

    private void viewTransactionHistory() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Full Transaction Audit History");
        if (account == null) {
            ConsoleHelper.printError("Unable to query transaction history.");
            holdConsole();
            return;
        }

        try {
            List<Transaction> list = transactionService.getTransactionHistory(account.getAccountNumber());
            printTransactions(list);
        } catch (SQLException e) {
            ConsoleHelper.printError("Database query error: " + e.getMessage());
        }
        holdConsole();
    }

    private void printTransactions(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println(" No transactions recorded on this account yet.");
            return;
        }

        System.out.format(" %-12s | %-12s | %-12s | %-20s | %-25s\n", "Tx ID", "Type", "Amount", "Date", "Description");
        System.out.println("--------------------------------------------------------------------------------------------------");
        for (Transaction t : list) {
            String typeColor = getTransactionTypeColor(t.getTransactionType().name());
            System.out.format(" %-12d | %-21s | INR %-8.2f | %-20s | %-25s\n",
                    t.getTransactionId(), 
                    typeColor, 
                    t.getAmount(), 
                    DateUtil.format(t.getTransactionDate()),
                    t.getDescription());
        }
    }

    private void handleUpdateProfile() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Update Profile Contacts");
        System.out.print("Enter New Email (Leave blank to keep '" + customer.getEmail() + "'): ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter New Phone (Leave blank to keep '" + customer.getPhone() + "'): ");
        String phone = scanner.nextLine().trim();

        boolean changed = false;
        if (!email.isEmpty() && !email.equals(customer.getEmail())) {
            customer.setEmail(email);
            changed = true;
        }
        if (!phone.isEmpty() && !phone.equals(customer.getPhone())) {
            customer.setPhone(phone);
            changed = true;
        }

        if (!changed) {
            ConsoleHelper.printWarning("No changes entered. Update cancelled.");
            holdConsole();
            return;
        }

        try {
            boolean success = customerService.updateProfile(customer);
            if (success) {
                ConsoleHelper.printSuccess("Profile details updated successfully in bank registry.");
            }
        } catch (ValidationException | SQLException e) {
            ConsoleHelper.printError(e.getMessage());
            // Reload customer model from db to revert local fields if update failed
            try {
                this.customer = customerService.getProfile(customer.getCustomerId());
            } catch (SQLException ex) {
                // Ignore
            }
        }
        holdConsole();
    }

    private void handleChangePassword() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("Security Password Desk");
        System.out.print("Enter Current Password: ");
        String currPass = scanner.nextLine().trim();
        System.out.print("Enter New Password (min 8 chars): ");
        String newPass = scanner.nextLine().trim();

        try {
            boolean success = customerService.changePassword(customer.getCustomerId(), currPass, newPass);
            if (success) {
                ConsoleHelper.printSuccess("Password updated successfully.");
            }
        } catch (InvalidLoginException | ValidationException | SQLException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        holdConsole();
    }

    private String getStatusColor(String status) {
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return ConsoleHelper.GREEN + ConsoleHelper.BOLD + status + ConsoleHelper.RESET;
        } else if ("FROZEN".equalsIgnoreCase(status)) {
            return ConsoleHelper.RED + ConsoleHelper.BOLD + status + ConsoleHelper.RESET;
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
