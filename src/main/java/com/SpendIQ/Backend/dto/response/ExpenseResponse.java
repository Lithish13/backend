package com.SpendIQ.Backend.dto.response;

import java.time.LocalDateTime;

public class ExpenseResponse {
    private Long id;
    private String title;
    private Double amount;
    private LocalDateTime date;
    private String category;

    public ExpenseResponse() {}

    public ExpenseResponse(Long id, String title, Double amount, LocalDateTime date, String category) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
