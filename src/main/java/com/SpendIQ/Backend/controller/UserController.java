package com.SpendIQ.Backend.controller;

import com.SpendIQ.Backend.dto.response.UserResponse;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.UserRepository;
import com.SpendIQ.Backend.dto.request.UpdateProfileRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String email = authentication.getName();
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            UserResponse userResponse = new UserResponse(
                user.getId(), 
                user.getName(), 
                user.getEmail()
            );
            return ResponseEntity.ok(userResponse);
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String email = authentication.getName();
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (request.getName() != null && !request.getName().isEmpty()) {
                user.setName(request.getName());
            }

            userRepository.save(user);
            
            return ResponseEntity.ok(new UserResponse(
                user.getId(), 
                user.getName(), 
                user.getEmail()
            ));
        }

        return ResponseEntity.notFound().build();
    }
}
