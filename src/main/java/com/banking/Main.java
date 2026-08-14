package com.banking;

import com.banking.model.Account;
import com.banking.model.User;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;
import com.banking.service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner =
            new Scanner(System.in);

    public static void main(String[] args) {

        UserService userService = new UserService();
    AccountService accountService = new AccountService();
    TransactionService transactionService = new TransactionService();
        System.out.println("========================================");
        System.out.println("        BANKING MANAGEMENT SYSTEM");
        System.out.println("========================================");

        // LOGIN
        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = userService.login(email, password);

        if (user == null) {
            System.out.println();
            System.out.println("Invalid email or password!");
            return;
        }

        System.out.println();
        System.out.println("Login successful!");
        System.out.println("Welcome, " + user.getFullName());

        showDashboard(user, accountService, transactionService);
    }

    private static void showDashboard(
            User user,
            AccountService accountService, TransactionService transactionService) {

        while (true) {

            System.out.println();
            System.out.println("========================================");
            System.out.println("           USER DASHBOARD");
            System.out.println("========================================");
            System.out.println("1. View Accounts");
            System.out.println("2. Create Account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. Transaction History");
            System.out.println("7. Logout");
            System.out.println("========================================");

            System.out.print("Enter your choice: ");

            String input = scanner.nextLine();

            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {

                case 1:
                    viewAccounts(user, accountService);
                    break;

                case 2:
                    createAccount(user, accountService);
                    break;

                case 3:
                    deposit(user, accountService);
                    break;

                case 4:
                    withdraw(user, accountService);
                    break;

                case 5:
                    transfer(user, accountService);
                    break;

                case 6:
                    transactionHistory(
                            user,
                            accountService,
                            transactionService
                    );
                    break;

                case 7:
                    System.out.println();
                    System.out.println("Logged out successfully.");
                    return;

                default:
                    System.out.println(
                            "Invalid choice. Please select 1-7."
                    );
            }
        }
    }

    // ==========================================
    // 1. VIEW ACCOUNTS
    // ==========================================

    private static void viewAccounts(
            User user,
            AccountService accountService) {

        List<Account> accounts =
                accountService.getUserAccounts(
                        user.getUserId()
                );

        System.out.println();
        System.out.println("----------- YOUR ACCOUNTS -----------");

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (Account account : accounts) {

            System.out.println(
                    "Account ID      : " +
                    account.getAccountId()
            );

            System.out.println(
                    "Account Number  : " +
                    account.getAccountNumber()
            );

            System.out.println(
                    "Account Type    : " +
                    account.getAccountType()
            );

            System.out.println(
                    "Balance         : ₹" +
                    account.getBalance()
            );

            System.out.println(
                    "Status          : " +
                    account.getStatus()
            );

            System.out.println("-------------------------------------");
        }
    }

    // ==========================================
    // 2. CREATE ACCOUNT
    // ==========================================

    private static void createAccount(
            User user,
            AccountService accountService) {

        System.out.println();
        System.out.println("----------- CREATE ACCOUNT -----------");
        System.out.println("1. SAVINGS");
        System.out.println("2. CURRENT");

        System.out.print("Choose account type: ");

        String choice = scanner.nextLine();

        String accountType;

        if (choice.equals("1")) {

            accountType = "SAVINGS";

        } else if (choice.equals("2")) {

            accountType = "CURRENT";

        } else {

            System.out.println("Invalid account type.");
            return;
        }

        boolean created =
                accountService.createAccount(
                        user.getUserId(),
                        accountType
                );

        if (created) {
            System.out.println(
                    "Account created successfully!"
            );
        } else {
            System.out.println(
                    "Account creation failed!"
            );
        }
    }

    // ==========================================
    // 3. DEPOSIT
    // ==========================================

    private static void deposit(
            User user,
            AccountService accountService) {

        System.out.println();
        System.out.println("-------------- DEPOSIT --------------");

        int accountId = readAccountId();

        if (accountId <= 0) {
            return;
        }

        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        System.out.print("Description: ");
        String description = scanner.nextLine();

        boolean deposited =
                accountService.deposit(
                user.getUserId(),
                accountId,
                amount,
                description
        );

        if (deposited) {
            System.out.println(
                    "Deposit successful!"
            );
        } else {
            System.out.println(
                    "Deposit failed!"
            );
        }
    }

    // ==========================================
    // 4. WITHDRAW
    // ==========================================

    private static void withdraw(
            User user,
            AccountService accountService) {

        System.out.println();
        System.out.println("------------- WITHDRAW -------------");

        int accountId = readAccountId();

        if (accountId <= 0) {
            return;
        }

        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        System.out.print("Description: ");
        String description = scanner.nextLine();

        boolean withdrawn =
                accountService.withdraw(
                    user.getUserId(),
                    accountId,
                    amount,
                    description
                );

        if (withdrawn) {
            System.out.println(
                    "Withdrawal successful!"
            );
        } else {
            System.out.println(
                    "Withdrawal failed!"
            );
        }
    }

    // ==========================================
    // 5. TRANSFER
    // ==========================================

    private static void transfer(
        User user,
        AccountService accountService) {

        System.out.println();
        System.out.println("-------------- TRANSFER --------------");

        System.out.print("Sender Account ID: ");

        int senderAccountId;

        try {
            senderAccountId =
                    Integer.parseInt(
                            scanner.nextLine()
                    );
        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid sender account ID."
            );

            return;
        }

        System.out.print("Receiver Account ID: ");

        int receiverAccountId;

        try {
            receiverAccountId =
                    Integer.parseInt(
                            scanner.nextLine()
                    );
        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid receiver account ID."
            );

            return;
        }

        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        System.out.print("Description: ");
        String description = scanner.nextLine();

        boolean transferred =
                accountService.transfer(
                    user.getUserId(),
                    senderAccountId,
                    receiverAccountId,
                    amount,
                    description
                );

        if (transferred) {
            System.out.println(
                    "Transfer successful!"
            );
        } else {
            System.out.println(
                    "Transfer failed!"
            );
        }
    }

    // ==========================================
    // 6. TRANSACTION HISTORY
    // ==========================================

    private static void transactionHistory(
            User user,
            AccountService accountService,
            TransactionService transactionService) {

        System.out.println();
        System.out.println("--------- TRANSACTION HISTORY ---------");

        List<Account> accounts =
                accountService.getUserAccounts(
                        user.getUserId()
                );

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (Account account : accounts) {

            System.out.println();
            System.out.println(
                    "Account: " +
                    account.getAccountNumber()
            );

            System.out.println(
                    "Type: " +
                    account.getAccountType()
            );

            System.out.println("---------------------------------------");

            List<Transaction> transactions =
                    transactionService.getTransactionHistory(
                            account.getAccountId()
                    );

            if (transactions.isEmpty()) {

                System.out.println(
                        "No transactions found."
                );

                continue;
            }

            for (Transaction transaction : transactions) {

                System.out.println(
                        "Date        : " +
                        transaction.getTransactionTime()
                );

                System.out.println(
                        "Type        : " +
                        transaction.getTransactionType()
                );

                System.out.println(
                        "Amount      : ₹" +
                        transaction.getAmount()
                );

                System.out.println(
                        "Description : " +
                        transaction.getDescription()
                );

                if (transaction.getRelatedAccountId() != null) {

                    System.out.println(
                            "Related Account ID : " +
                            transaction.getRelatedAccountId()
                    );
                }

                System.out.println("---------------------------------------");
            }
        }
    }

    // ==========================================
    // HELPER: ACCOUNT ID
    // ==========================================

    private static int readAccountId() {

        System.out.print("Account ID: ");

        try {

            return Integer.parseInt(
                    scanner.nextLine()
            );

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid account ID."
            );

            return -1;
        }
    }

    // ==========================================
    // HELPER: AMOUNT
    // ==========================================

    private static BigDecimal readAmount() {

        System.out.print("Amount: ₹");

        try {

            BigDecimal amount =
                    new BigDecimal(
                            scanner.nextLine()
                    );

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                System.out.println(
                        "Amount must be greater than zero."
                );

                return null;
            }

            return amount;

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid amount."
            );

            return null;
        }
    }
}