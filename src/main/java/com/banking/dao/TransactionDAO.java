package com.banking.dao;

import com.banking.model.Transaction;
import com.banking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private static final String FIND_BY_ACCOUNT_SQL =
            "SELECT transaction_id, account_id, transaction_type, " +
            "amount, description, related_account_id, transaction_time " +
            "FROM transactions " +
            "WHERE account_id = ? " +
            "ORDER BY transaction_time DESC";

    public List<Transaction> findByAccountId(int accountId) {

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ACCOUNT_SQL)) {

            statement.setInt(1, accountId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Transaction transaction = new Transaction();

                    transaction.setTransactionId(
                            resultSet.getLong("transaction_id")
                    );

                    transaction.setAccountId(
                            resultSet.getInt("account_id")
                    );

                    transaction.setTransactionType(
                            resultSet.getString("transaction_type")
                    );

                    transaction.setAmount(
                            resultSet.getBigDecimal("amount")
                    );

                    transaction.setDescription(
                            resultSet.getString("description")
                    );

                    int relatedAccountId =
                            resultSet.getInt("related_account_id");

                    if (resultSet.wasNull()) {
                        transaction.setRelatedAccountId(null);
                    } else {
                        transaction.setRelatedAccountId(relatedAccountId);
                    }

                    transaction.setTransactionTime(
                            resultSet.getTimestamp("transaction_time")
                    );

                    transactions.add(transaction);
                }
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving transactions:");
            e.printStackTrace();
        }

        return transactions;
    }
}