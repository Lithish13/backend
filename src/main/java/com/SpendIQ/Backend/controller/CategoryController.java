package com.SpendIQ.Backend.controller;

import com.SpendIQ.Backend.model.Category;
import com.SpendIQ.Backend.service.CategoryService;
import com.SpendIQ.Backend.dto.response.CategoryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        List<CategoryResponse> categoryResponses = categories.stream()
                .map(category -> new CategoryResponse(
                        category.getName(),
                        category.getColor(),
                        category.getBg(),
                        category.getIcon()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(categoryResponses);
    }
}
