package com.SpendIQ.Backend.service;

import com.SpendIQ.Backend.model.Category;
import com.SpendIQ.Backend.model.Expense;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.model.Budget;
import com.SpendIQ.Backend.repository.BudgetRepository;
import com.SpendIQ.Backend.repository.CategoryRepository;
import com.SpendIQ.Backend.repository.ExpenseRepository;
import com.SpendIQ.Backend.repository.UserRepository;
import com.SpendIQ.Backend.dto.request.ExpenseRequest;
import com.SpendIQ.Backend.dto.response.ExpenseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private JavaMailSender mailSender;

    public List<ExpenseResponse> getExpensesByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Expense> expenses = expenseRepository.findByUserId(user.getId());
        
        return expenses.stream().map(expense -> new ExpenseResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getDate(),
                expense.getCategory() != null ? expense.getCategory().getName() : null
        )).collect(Collectors.toList());
    }

    public ExpenseResponse addExpense(ExpenseRequest expenseRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository.findByName(expenseRequest.getCategory())
                .orElseGet(() -> {
                    Category newCategory = new Category();
                    newCategory.setName(expenseRequest.getCategory());
                    newCategory.setColor("text-gray-500");
                    newCategory.setBg("bg-gray-100");
                    newCategory.setIcon("shoppingbag");
                    return categoryRepository.save(newCategory);
                });

        Expense expense = new Expense();
        expense.setTitle(expenseRequest.getTitle());
        expense.setAmount(expenseRequest.getAmount());
        expense.setDate(expenseRequest.getParsedDate());
        expense.setCategory(category);
        expense.setUser(user);

        Expense savedExpense = expenseRepository.save(expense);

        checkBudgetAndSendAlert(user);

        return new ExpenseResponse(
                savedExpense.getId(),
                savedExpense.getTitle(),
                savedExpense.getAmount(),
                savedExpense.getDate(),
                savedExpense.getCategory().getName()
        );
    }
    
    public ExpenseResponse updateExpense(Long id, ExpenseRequest expenseRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
                
        if (!expense.getUser().getId().equals(user.getId())) {
             throw new RuntimeException("Unauthorized to update this expense");
        }
        
        Category category = categoryRepository.findByName(expenseRequest.getCategory())
                .orElseGet(() -> {
                    Category newCategory = new Category();
                    newCategory.setName(expenseRequest.getCategory());
                    newCategory.setColor("text-gray-500");
                    newCategory.setBg("bg-gray-100");
                    newCategory.setIcon("shoppingbag");
                    return categoryRepository.save(newCategory);
                });

        expense.setTitle(expenseRequest.getTitle());
        expense.setAmount(expenseRequest.getAmount());
        expense.setDate(expenseRequest.getParsedDate());
        expense.setCategory(category);

        Expense savedExpense = expenseRepository.save(expense);

        checkBudgetAndSendAlert(user);

        return new ExpenseResponse(
                savedExpense.getId(),
                savedExpense.getTitle(),
                savedExpense.getAmount(),
                savedExpense.getDate(),
                savedExpense.getCategory().getName()
        );
    }
    
    public void deleteExpense(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
                
        if (!expense.getUser().getId().equals(user.getId())) {
             throw new RuntimeException("Unauthorized to delete this expense");
        }
        
        expenseRepository.delete(expense);
    }

    private void checkBudgetAndSendAlert(User user) {
        Budget budget = budgetRepository.findByUserId(user.getId()).orElse(null);
        if (budget == null || budget.getAmount() <= 0) {
            return; 
        }

        List<Expense> expenses = expenseRepository.findByUserId(user.getId());
        double totalSpent = expenses.stream().mapToDouble(Expense::getAmount).sum();

        if (totalSpent > budget.getAmount()) {
            sendBudgetExceededEmail(user, budget.getAmount(), totalSpent, expenses);
        }
    }

    private void sendBudgetExceededEmail(User user, double budgetAmount, double totalSpent, List<Expense> expenses) {
        String topCategory = "None";
        double topCategoryAmount = 0.0;
        
        if (!expenses.isEmpty()) {
            Map<String, Double> categoryTotals = expenses.stream()
                    .filter(e -> e.getCategory() != null)
                    .collect(Collectors.groupingBy(
                            e -> e.getCategory().getName(),
                            Collectors.summingDouble(Expense::getAmount)
                    ));

            Map.Entry<String, Double> topEntry = categoryTotals.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);
                    
            if (topEntry != null) {
                topCategory = topEntry.getKey();
                topCategoryAmount = topEntry.getValue();
            }
        }

        double exceededBy = totalSpent - budgetAmount;

        String subject = "🚨 Budget Exceeded Alert - SpendIQ";
        String text = String.format(
                "Hello %s,\n\n" +
                "This is an automated alert from SpendIQ. You have exceeded your monthly budget.\n\n" +
                "📊 **Summary:**\n" +
                "- Monthly Budget: ₹%.2f\n" +
                "- Total Spent: ₹%.2f\n" +
                "- Exceeded By: ₹%.2f\n\n" +
                "💡 **Insights:**\n" +
                "- Your highest spending category is **%s**, where you spent ₹%.2f.\n\n" +
                "🛡️ **Tips to minimize spending:**\n" +
                "1. Review your recent transactions in the %s category to identify non-essential purchases.\n" +
                "2. Consider setting daily spending limits for yourself.\n" +
                "3. Try pausing recurring subscriptions you aren't currently using.\n\n" +
                "Stay on top of your finances by logging into SpendIQ today!\n\n" +
                "Best regards,\nThe SpendIQ Team",
                user.getName(), budgetAmount, totalSpent, exceededBy, topCategory, topCategoryAmount, topCategory
        );

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send budget alert email to " + user.getEmail() + ": " + e.getMessage());
        }
    }
}
