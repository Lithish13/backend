package com.SpendIQ.Backend.service;

import com.SpendIQ.Backend.dto.response.ExpenseResponse;
import com.SpendIQ.Backend.model.Budget;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.BudgetRepository;
import com.SpendIQ.Backend.repository.UserRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AIService {

    private final ChatClient chatClient;
    
    @Autowired
    private ExpenseService expenseService;
    
    @Autowired
    private BudgetRepository budgetRepository;
    
    @Autowired
    private UserRepository userRepository;

    public AIService(ChatClient.Builder chatClientBuilder) {
        // We configure the default options for the chat client during initialization
        this.chatClient = chatClientBuilder.build();
    }

    public String getAIResponse(String systemPrompt, String userPrompt, String userEmail) {
        String context = getUserContext(userEmail);
        
        String finalPrompt = systemPrompt + "\n\n" + 
                           "CONTEXT DATA ABOUT USER:\n" + context + "\n\n" +
                           "USER QUESTION: " + userPrompt + "\n\n" +
                           "Remember the RULES: If the question asks for something outside of the CONTEXT DATA above, reply EXACTLY with: 'I can only answer questions related to your SpendIQ financial data.'";

        return chatClient.prompt()
                .user(finalPrompt)
                .call()
                .content();
    }

    private String getUserContext(String email) {
        try {
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) return "No user found.";

            List<ExpenseResponse> expenses = expenseService.getExpensesByUser(email);
            Budget budget = budgetRepository.findByUserId(user.getId()).orElse(null);

            StringBuilder context = new StringBuilder();
            context.append("User: ").append(user.getName()).append("\n");
            context.append("Budget: ₹").append(budget != null ? budget.getAmount() : 0).append("\n");
            context.append("Expenses:\n");
            
            if (expenses.isEmpty()) {
                context.append("- None recorded.\n");
            } else {
                for (ExpenseResponse e : expenses) {
                    context.append(String.format("- %s: ₹%.2f on %s (Category: %s)\n", 
                        e.getTitle(), e.getAmount(), e.getDate(), e.getCategory()));
                }
            }
            
            double totalSpent = expenses.stream().mapToDouble(ExpenseResponse::getAmount).sum();
            context.append("Total Spending: ₹").append(totalSpent).append("\n");

            return context.toString();
        } catch (Exception e) {
            return "Context Error: " + e.getMessage();
        }
    }
}
