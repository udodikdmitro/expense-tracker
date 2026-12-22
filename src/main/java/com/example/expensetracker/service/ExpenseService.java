package com.example.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.expensetracker.exception.ExpenseNotFoundException;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.repository.ExpenseRepository;

@Service
// Default for all methods; the ones that change data override it with @Transactional
@Transactional(readOnly = true)
public class ExpenseService {

    // Used when a date filter is missing. Not LocalDate.MIN/MAX: PostgreSQL's DATE can't store those years.
    private static final LocalDate MIN_DATE = LocalDate.of(1, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(9999, 12, 31);

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    /** Every filter is optional: null (or a blank category) means "no restriction". */
    public List<Expense> findAll(String category, LocalDate from, LocalDate to) {
        String categoryFilter = blankToNull(category);
        if (categoryFilter == null) {
            return repository.findByDateBetweenOrderByDateDescIdDesc(fromOrMin(from), toOrMax(to));
        }
        return repository.findByCategoryAndDateBetweenOrderByDateDescIdDesc(
                categoryFilter, fromOrMin(from), toOrMax(to));
    }

    public Expense findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    /** Sum of the expenses that findAll returns for the same filters. */
    public BigDecimal total(String category, LocalDate from, LocalDate to) {
        return repository.sumAmount(blankToNull(category), fromOrMin(from), toOrMax(to));
    }

    @Transactional
    public Expense create(Expense expense) {
        // With an id, save() would update that existing row instead of inserting a new one
        expense.setId(null);
        return repository.save(expense);
    }

    @Transactional
    public Expense update(Long id, Expense changes) {
        Expense existing = findById(id);
        existing.setAmount(changes.getAmount());
        existing.setCategory(changes.getCategory());
        existing.setDescription(changes.getDescription());
        existing.setDate(changes.getDate());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        // deleteById silently ignores a missing row, so look it up first to report "not found"
        repository.delete(findById(id));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static LocalDate fromOrMin(LocalDate from) {
        return from != null ? from : MIN_DATE;
    }

    private static LocalDate toOrMax(LocalDate to) {
        return to != null ? to : MAX_DATE;
    }
}
