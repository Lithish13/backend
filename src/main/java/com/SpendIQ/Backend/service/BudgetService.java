package com.SpendIQ.Backend.service;

import com.SpendIQ.Backend.model.Budget;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.BudgetRepository;
import com.SpendIQ.Backend.repository.UserRepository;
import com.SpendIQ.Backend.dto.request.BudgetRequest;
import com.SpendIQ.Backend.dto.response.BudgetResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    public BudgetResponse getBudgetByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Budget budget = budgetRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Budget newBudget = new Budget();
                    newBudget.setAmount(0.0);
                    newBudget.setUser(user);
                    return budgetRepository.save(newBudget);
                });

        return new BudgetResponse(budget.getAmount());
    }

    public BudgetResponse updateBudget(String userEmail, BudgetRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Budget budget = budgetRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Budget newBudget = new Budget();
                    newBudget.setUser(user);
                    return newBudget;
                });

        budget.setAmount(request.getMonthlyBudget());
        Budget savedBudget = budgetRepository.save(budget);

        return new BudgetResponse(savedBudget.getAmount());
    }
}
