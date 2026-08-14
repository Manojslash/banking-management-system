package com.banking.dao;

import com.banking.model.Account;
import com.banking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private static final String INSERT_ACCOUNT_SQL =
            "INSERT INTO accounts " +
            "(user_id, account_number, account_type, balance, status) " +
            "VALUES (?, ?, ?, ?, ?)";

    public boolean createAccount(Account account) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_ACCOUNT_SQL)) {

            statement.setInt(1, account.getUserId());
            statement.setString(2, account.getAccountNumber());
            statement.setString(3, account.getAccountType());
            statement.setBigDecimal(4, account.getBalance());
            statement.setString(5, account.getStatus());

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {

            System.out.println("Error creating account:");
            e.printStackTrace();

            return false;
        }
    }

    public boolean deposit( int accountId, BigDecimal amount, String description) {

        String updateBalanceSQL =
                "UPDATE accounts " +
                "SET balance = balance + ? " +
                "WHERE account_id = ? " +
                "AND status = 'ACTIVE'";

        String insertTransactionSQL =
                "INSERT INTO transactions " +
                "(account_id, transaction_type, amount, description) " +
                "VALUES (?, 'DEPOSIT', ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (
                PreparedStatement balanceStatement =
                        connection.prepareStatement(updateBalanceSQL);

                PreparedStatement transactionStatement =
                        connection.prepareStatement(insertTransactionSQL)
            ) {

                // Update balance
                balanceStatement.setBigDecimal(1, amount);
                balanceStatement.setInt(2, accountId);

                int balanceUpdated =
                        balanceStatement.executeUpdate();

                if (balanceUpdated != 1) {
                    connection.rollback();
                    return false;
                }

                // Record transaction
                transactionStatement.setInt(1, accountId);
                transactionStatement.setBigDecimal(2, amount);
                transactionStatement.setString(3, description);

                transactionStatement.executeUpdate();

                // Both operations succeeded
                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println("Deposit failed:");
            e.printStackTrace();

            return false;
        }
    }

    public boolean withdraw(
            int accountId,
            BigDecimal amount,
            String description) {

        String updateBalanceSQL =
                "UPDATE accounts " +
                "SET balance = balance - ? " +
                "WHERE account_id = ? " +
                "AND status = 'ACTIVE' " +
                "AND balance >= ?";

        String insertTransactionSQL =
                "INSERT INTO transactions " +
                "(account_id, transaction_type, amount, description) " +
                "VALUES (?, 'WITHDRAW', ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (
                PreparedStatement balanceStatement =
                        connection.prepareStatement(updateBalanceSQL);

                PreparedStatement transactionStatement =
                        connection.prepareStatement(insertTransactionSQL)
            ) {

                balanceStatement.setBigDecimal(1, amount);
                balanceStatement.setInt(2, accountId);
                balanceStatement.setBigDecimal(3, amount);

                int balanceUpdated =
                        balanceStatement.executeUpdate();

                // Covers both:
                // account doesn't exist/inactive
                // insufficient balance
                if (balanceUpdated != 1) {
                    connection.rollback();
                    return false;
                }

                transactionStatement.setInt(1, accountId);
                transactionStatement.setBigDecimal(2, amount);
                transactionStatement.setString(3, description);

                transactionStatement.executeUpdate();

                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println("Withdrawal failed:");
            e.printStackTrace();

            return false;
        }
    }
    public boolean transfer(
            int senderAccountId,
            int receiverAccountId,
            BigDecimal amount,
            String description) {

        if (senderAccountId == receiverAccountId) {
            System.out.println("Sender and receiver cannot be the same account.");
            return false;
        }

        String debitSQL =
                "UPDATE accounts " +
                "SET balance = balance - ? " +
                "WHERE account_id = ? " +
                "AND status = 'ACTIVE' " +
                "AND balance >= ?";

        String creditSQL =
                "UPDATE accounts " +
                "SET balance = balance + ? " +
                "WHERE account_id = ? " +
                "AND status = 'ACTIVE'";

        String transactionSQL =
                "INSERT INTO transactions " +
                "(account_id, transaction_type, amount, description, related_account_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (
                PreparedStatement debitStatement =
                        connection.prepareStatement(debitSQL);

                PreparedStatement creditStatement =
                        connection.prepareStatement(creditSQL);

                PreparedStatement transactionStatement =
                        connection.prepareStatement(transactionSQL)
            ) {

                // 1. Debit sender
                debitStatement.setBigDecimal(1, amount);
                debitStatement.setInt(2, senderAccountId);
                debitStatement.setBigDecimal(3, amount);

                int senderUpdated =
                        debitStatement.executeUpdate();

                if (senderUpdated != 1) {
                    connection.rollback();
                    return false;
                }

                // 2. Credit receiver
                creditStatement.setBigDecimal(1, amount);
                creditStatement.setInt(2, receiverAccountId);

                int receiverUpdated =
                        creditStatement.executeUpdate();

                if (receiverUpdated != 1) {
                    connection.rollback();
                    return false;
                }

                // 3. Record sender transaction
                transactionStatement.setInt(1, senderAccountId);
                transactionStatement.setString(2, "TRANSFER_OUT");
                transactionStatement.setBigDecimal(3, amount);
                transactionStatement.setString(4, description);
                transactionStatement.setInt(5, receiverAccountId);

                transactionStatement.executeUpdate();

                // 4. Record receiver transaction
                transactionStatement.setInt(1, receiverAccountId);
                transactionStatement.setString(2, "TRANSFER_IN");
                transactionStatement.setBigDecimal(3, amount);
                transactionStatement.setString(4, description);
                transactionStatement.setInt(5, senderAccountId);

                transactionStatement.executeUpdate();

                // Everything succeeded
                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println("Transfer failed:");
            e.printStackTrace();

            return false;
        }
    }
    public Account findById(int accountId) {

        String sql =
                "SELECT account_id, user_id, account_number, " +
                "account_type, balance, status " +
                "FROM accounts " +
                "WHERE account_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Account account = new Account();

                    account.setAccountId(
                            resultSet.getInt("account_id")
                    );

                    account.setUserId(
                            resultSet.getInt("user_id")
                    );

                    account.setAccountNumber(
                            resultSet.getString("account_number")
                    );

                    account.setAccountType(
                            resultSet.getString("account_type")
                    );

                    account.setBalance(
                            resultSet.getBigDecimal("balance")
                    );

                    account.setStatus(
                            resultSet.getString("status")
                    );

                    return account;
                }
            }

        } catch (SQLException e) {

            System.out.println("Error finding account:");
            e.printStackTrace();
        }

        return null;
    }
    public List<Account> findByUserId(int userId) {

        List<Account> accounts = new ArrayList<>();

        String sql =
                "SELECT account_id, user_id, account_number, " +
                "account_type, balance, status " +
                "FROM accounts " +
                "WHERE user_id = ? " +
                "ORDER BY account_id";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Account account = new Account();

                    account.setAccountId(
                            resultSet.getInt("account_id")
                    );

                    account.setUserId(
                            resultSet.getInt("user_id")
                    );

                    account.setAccountNumber(
                            resultSet.getString("account_number")
                    );

                    account.setAccountType(
                            resultSet.getString("account_type")
                    );

                    account.setBalance(
                            resultSet.getBigDecimal("balance")
                    );

                    account.setStatus(
                            resultSet.getString("status")
                    );

                    accounts.add(account);
                }
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving user accounts:");
            e.printStackTrace();
        }

        return accounts;
    }

    public boolean belongsToUser(int accountId, int userId) {

        String sql =
                "SELECT 1 FROM accounts " +
                "WHERE account_id = ? AND user_id = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {

            System.out.println("Error checking account ownership:");
            e.printStackTrace();

            return false;
        }
    }
}