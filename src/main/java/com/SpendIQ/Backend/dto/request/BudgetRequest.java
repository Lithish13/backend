package com.SpendIQ.Backend.dto.request;

public class BudgetRequest {
    private Double monthlyBudget;

    public BudgetRequest() {}

    public BudgetRequest(Double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public Double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; }
}
