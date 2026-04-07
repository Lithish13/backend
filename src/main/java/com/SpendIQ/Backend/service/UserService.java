package com.SpendIQ.Backend.service;

import com.SpendIQ.Backend.dto.request.SignupRequest;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${frontend.url}")
    private String frontendUrl;

    public User registerNewUser(SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Email already registered.");
        }

        User newUser = new User();
        newUser.setName(signupRequest.getName());
        newUser.setEmail(signupRequest.getEmail());
        newUser.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        return userRepository.save(newUser);
    }

    private String generateOTP() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000); 
        return String.valueOf(otp);
    }

    @Transactional
    public void createPasswordResetToken(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No user found with email: " + email));

        String otp = generateOTP();
        user.setResetToken(otp); 
        user.setResetTokenExpiry(java.time.LocalDateTime.now().plusMinutes(15)); 
        userRepository.save(user);
        
        // Print the OTP and Expiry to the console
        System.out.println("DEBUG: OTP generated for " + email + " is: " + user.getResetToken());
        System.out.println("DEBUG: OTP will expire at: " + user.getResetTokenExpiry());

        sendEmail(
                user.getEmail(),
                "Password Reset OTP - SpendIQ",
                "Hello " + user.getName() + ",\n\n" +
                "You have requested to reset your password. Here is your 6-digit OTP:\n\n" +
                otp + "\n\n" +
                "This OTP will expire in 15 minutes. If you did not request this, please ignore this email.\n\n" +
                "Thanks,\nThe SpendIQ Team"
        );
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
            throw new RuntimeException("Failed to send password reset email. Please try again later.");
        }
    }

    @Transactional
    public void resetPassword(String otp, String newPassword) {
        User user = userRepository.findByResetToken(otp)
                .orElseThrow(() -> new RuntimeException("Invalid OTP."));

        if (user.getResetTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
