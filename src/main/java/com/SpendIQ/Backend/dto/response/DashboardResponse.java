package com.SpendIQ.Backend.dto.response;

import java.util.List;

public class DashboardResponse {
    private Double totalSpent;
    private Double budgetAmount;
    private Double budgetLeft;
    private List<ExpenseResponse> recentExpenses;
    private String topCategory;

    public DashboardResponse() {}

    public DashboardResponse(Double totalSpent, Double budgetAmount, Double budgetLeft, List<ExpenseResponse> recentExpenses, String topCategory) {
        this.totalSpent = totalSpent;
        this.budgetAmount = budgetAmount;
        this.budgetLeft = budgetLeft;
        this.recentExpenses = recentExpenses;
        this.topCategory = topCategory;
    }

    public DashboardResponse(double totalSpent, double budgetAmount, double budgetLeft, List<ExpenseResponse> recentExpenses) {
        this.totalSpent = totalSpent;
        this.budgetAmount = budgetAmount;
        this.budgetLeft = budgetLeft;
        this.recentExpenses = recentExpenses;
    }

    public Double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(Double totalSpent) { this.totalSpent = totalSpent; }
    public Double getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(Double budgetAmount) { this.budgetAmount = budgetAmount; }
    public Double getBudgetLeft() { return budgetLeft; }
    public void setBudgetLeft(Double budgetLeft) { this.budgetLeft = budgetLeft; }
    public List<ExpenseResponse> getRecentExpenses() { return recentExpenses; }
    public void setRecentExpenses(List<ExpenseResponse> recentExpenses) { this.recentExpenses = recentExpenses; }
    public String getTopCategory() { return topCategory; }
    public void setTopCategory(String topCategory) { this.topCategory = topCategory; }
}
