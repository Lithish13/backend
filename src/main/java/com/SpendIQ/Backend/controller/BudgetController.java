package com.SpendIQ.Backend.controller;

import com.SpendIQ.Backend.service.BudgetService;
import com.SpendIQ.Backend.dto.request.BudgetRequest;
import com.SpendIQ.Backend.dto.response.BudgetResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @GetMapping
    public ResponseEntity<BudgetResponse> getBudget() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        
        String userEmail = authentication.getName();

        try {
            BudgetResponse budgetData = budgetService.getBudgetByUser(userEmail);
            return ResponseEntity.ok(budgetData);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping
    public ResponseEntity<BudgetResponse> updateBudget(@RequestBody BudgetRequest budgetRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        
        String userEmail = authentication.getName();

        try {
            BudgetResponse updatedBudget = budgetService.updateBudget(userEmail, budgetRequest);
            return ResponseEntity.ok(updatedBudget);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
