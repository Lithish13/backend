package com.SpendIQ.Backend.dto.request;

public class UpdateProfileRequest {
    private String name;
    private String currency;
    private Double monthlyBudget;

    public UpdateProfileRequest() {}

    public UpdateProfileRequest(String name, String currency, Double monthlyBudget) {
        this.name = name;
        this.currency = currency;
        this.monthlyBudget = monthlyBudget;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; }
}
