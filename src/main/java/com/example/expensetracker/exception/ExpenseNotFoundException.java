package com.example.expensetracker.exception;

// Unchecked, so callers don't have to declare it and @Transactional rolls back on it
public class ExpenseNotFoundException extends RuntimeException {

    public ExpenseNotFoundException(Long id) {
        super("Expense with id=" + id + " not found");
    }
}
