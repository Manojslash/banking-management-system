package com.banking.service;

import com.banking.dao.AccountDAO;
import com.banking.model.Account;
import java.util.List;
import java.math.BigDecimal;

public class AccountService {

    private final AccountDAO accountDAO = new AccountDAO();

    public boolean createAccount(
            int userId,
            String accountType) {

        // Validate account type
        if (!accountType.equals("SAVINGS") &&
            !accountType.equals("CURRENT")) {

            System.out.println("Invalid account type.");
            return false;
        }

        // Generate account number
        String accountNumber = generateAccountNumber();

        // New accounts start with zero balance
        BigDecimal initialBalance = BigDecimal.ZERO;

        Account account = new Account(
                userId,
                accountNumber,
                accountType,
                initialBalance,
                "ACTIVE"
        );

        boolean created = accountDAO.createAccount(account);

        if (created) {
            System.out.println(
                    "Account created successfully!"
            );

            System.out.println(
                    "Account Number: " + accountNumber
            );
        }

        return created;
    }

    public boolean deposit(
            int userId,
            int accountId,
            BigDecimal amount,
            String description) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println(
                    "Deposit amount must be greater than zero."
            );

            return false;
        }

        if (!accountDAO.belongsToUser(accountId, userId)) {

            System.out.println(
                    "You do not own this account."
            );

            return false;
        }

        if (description == null || description.isBlank()) {
            description = "Cash deposit";
        }

        return accountDAO.deposit(
                accountId,
                amount,
                description
        );
    }

        public boolean withdraw(
            int userId,
            int accountId,
            BigDecimal amount,
            String description) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            System.out.println(
                    "Withdrawal amount must be greater than zero."
            );

            return false;
        }

        if (!accountDAO.belongsToUser(accountId, userId)) {

            System.out.println(
                    "You do not own this account."
            );

            return false;
        }

        if (description == null || description.isBlank()) {
            description = "Cash withdrawal";
        }

        return accountDAO.withdraw(
                accountId,
                amount,
                description
        );
    }
    public boolean transfer(
        int userId,
        int senderAccountId,
        int receiverAccountId,
        BigDecimal amount,
        String description) {

    if (senderAccountId == receiverAccountId) {

        System.out.println(
                "Sender and receiver cannot be the same."
        );

        return false;
    }

    if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0) {

        System.out.println(
                "Transfer amount must be greater than zero."
        );

        return false;
    }

    if (!accountDAO.belongsToUser(
            senderAccountId,
            userId)) {

        System.out.println(
                "You do not own the sender account."
        );

        return false;
    }

    if (description == null || description.isBlank()) {
        description = "Fund transfer";
    }

    return accountDAO.transfer(
            senderAccountId,
            receiverAccountId,
            amount,
            description
    );
}
            public Account getAccount(int accountId) {

            if (accountId <= 0) {
                System.out.println("Invalid account ID.");
                return null;
            }

            return accountDAO.findById(accountId);
        }

        private String generateAccountNumber() {

            long number =
                    1000000000L +
                    (long) (Math.random() * 900000000L);

            return String.valueOf(number);
        }
        public List<Account> getUserAccounts(int userId) {

            if (userId <= 0) {
                System.out.println("Invalid user ID.");
                return List.of();
            }

            return accountDAO.findByUserId(userId);
        }
        public boolean belongsToUser(int accountId, int userId) {

        return accountDAO.belongsToUser(
                accountId,
                userId
        );
    }
}