package com.banking.dao;

import com.banking.model.User;
import com.banking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private static final String INSERT_USER_SQL =
            "INSERT INTO users (full_name, email, phone, password_hash) " +
            "VALUES (?, ?, ?, ?)";

    public boolean createUser(User user) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_USER_SQL)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getPasswordHash());

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Error creating user:");
            e.printStackTrace();
            return false;
        }
    }

    public User findByEmail(String email) {

        String sql = "SELECT user_id, full_name, email, phone, password_hash " +
                    "FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    User user = new User();

                    user.setUserId(resultSet.getInt("user_id"));
                    user.setFullName(resultSet.getString("full_name"));
                    user.setEmail(resultSet.getString("email"));
                    user.setPhone(resultSet.getString("phone"));
                    user.setPasswordHash(resultSet.getString("password_hash"));

                    return user;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding user:");
            e.printStackTrace();
        }

        return null;
    }
}