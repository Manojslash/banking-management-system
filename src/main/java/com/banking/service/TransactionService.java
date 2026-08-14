package com.banking.service;

import com.banking.dao.TransactionDAO;
import com.banking.model.Transaction;

import java.util.List;

public class TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public List<Transaction> getTransactionHistory(int accountId) {

        if (accountId <= 0) {
            System.out.println("Invalid account ID.");
            return List.of();
        }

        return transactionDAO.findByAccountId(accountId);
    }
}