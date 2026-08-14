package com.banking.service;

import com.banking.dao.UserDAO;
import com.banking.model.User;
import org.mindrot.jbcrypt.BCrypt;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public boolean registerUser(
            String fullName,
            String email,
            String phone,
            String password) {

        // Basic validation
        if (fullName == null || fullName.isBlank()) {
            System.out.println("Name cannot be empty.");
            return false;
        }

        if (email == null || email.isBlank()) {
            System.out.println("Email cannot be empty.");
            return false;
        }

        if (phone == null || phone.isBlank()) {
            System.out.println("Phone cannot be empty.");
            return false;
        }

        if (password == null || password.length() < 8) {
            System.out.println("Password must contain at least 8 characters.");
            return false;
        }

        // Hash password
        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        User user = new User(
                fullName,
                email,
                phone,
                passwordHash
        );

        return userDAO.createUser(user);
    }

    public User login(String email, String password) {

        User user = userDAO.findByEmail(email);

        if (user == null) {
            return null;
        }

        if (BCrypt.checkpw(password, user.getPasswordHash())) {
            return user;
        }

        return null;
    }
}