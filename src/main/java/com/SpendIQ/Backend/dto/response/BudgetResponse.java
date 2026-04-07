package com.SpendIQ.Backend.dto.response;

public class BudgetResponse {
    private Double monthlyBudget;

    public BudgetResponse() {}

    public BudgetResponse(Double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public Double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; }
}
