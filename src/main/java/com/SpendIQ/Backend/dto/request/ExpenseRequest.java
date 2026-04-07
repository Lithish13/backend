package com.SpendIQ.Backend.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseRequest {
    private String title;
    private Double amount;
    
    // Accept either yyyy-MM-dd or full ISO string
    private String date; 
    
    private String category;

    public ExpenseRequest() {}

    public ExpenseRequest(String title, Double amount, String date, String category) {
        this.title = title;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public LocalDateTime getParsedDate() {
        if (date == null || date.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            // Try parsing as ISO-8601 full date time (e.g. 2026-04-08T10:15:30)
            return LocalDateTime.parse(date);
        } catch (Exception e) {
            try {
                // Try parsing as simple date (e.g. 2026-04-08)
                return LocalDate.parse(date).atStartOfDay();
            } catch (Exception e2) {
                return LocalDateTime.now();
            }
        }
    }
}
