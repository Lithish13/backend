package com.SpendIQ.Backend.service;

import com.SpendIQ.Backend.model.Budget;
import com.SpendIQ.Backend.model.Expense;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.BudgetRepository;
import com.SpendIQ.Backend.repository.ExpenseRepository;
import com.SpendIQ.Backend.repository.UserRepository;
import com.SpendIQ.Backend.dto.response.DashboardResponse;
import com.SpendIQ.Backend.dto.response.ExpenseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    public DashboardResponse getDashboardData(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Expense> expenses = expenseRepository.findByUserId(user.getId());
        
        Budget budget = budgetRepository.findByUserId(user.getId())
                .orElse(null);
        
        double totalSpent = expenses.stream().mapToDouble(Expense::getAmount).sum();
        double budgetAmount = (budget != null) ? budget.getAmount() : 0.0;
        double budgetLeft = Math.max(0, budgetAmount - totalSpent);
        
        // Calculate top category
        String topCategory = "None";
        if (!expenses.isEmpty()) {
            Map<String, Double> categoryTotals = expenses.stream()
                    .filter(e -> e.getCategory() != null)
                    .collect(Collectors.groupingBy(
                            e -> e.getCategory().getName(),
                            Collectors.summingDouble(Expense::getAmount)
                    ));

            topCategory = categoryTotals.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("None");
        }

        List<ExpenseResponse> recentExpenses = expenses.stream()
                .sorted((e1, e2) -> e2.getDate().compareTo(e1.getDate()))
                .limit(5)
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        expense.getTitle(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getCategory() != null ? expense.getCategory().getName() : null
                ))
                .collect(Collectors.toList());

        DashboardResponse response = new DashboardResponse(totalSpent, budgetAmount, budgetLeft, recentExpenses);
        response.setTopCategory(topCategory);
        return response;
    }
}
