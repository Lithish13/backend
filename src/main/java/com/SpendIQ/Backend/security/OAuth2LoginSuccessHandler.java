package com.SpendIQ.Backend.security;
import com.SpendIQ.Backend.model.User;
import com.SpendIQ.Backend.repository.UserRepository;
import com.SpendIQ.Backend.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        OAuth2AuthenticationToken oAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = oAuth2AuthenticationToken.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Dynamically find the correct frontend URL based on the incoming request, fallback to the first provided URL
        String originHeader = request.getHeader("Origin");
        String refererHeader = request.getHeader("Referer");
        String effectiveFrontendUrl = null;

        String[] allowedUrls = frontendUrl.split(",");
        
        if (originHeader != null) {
            for (String allowed : allowedUrls) {
                if (originHeader.startsWith(allowed.trim())) {
                    effectiveFrontendUrl = allowed.trim();
                    break;
                }
            }
        } else if (refererHeader != null) {
             for (String allowed : allowedUrls) {
                if (refererHeader.startsWith(allowed.trim())) {
                    effectiveFrontendUrl = allowed.trim();
                    break;
                }
            }
        }
        
        if (effectiveFrontendUrl == null && allowedUrls.length > 0) {
             // Fallback to the first URL in the list if origin/referer headers are stripped
             effectiveFrontendUrl = allowedUrls[0].trim();
             // Prefer finding the correct localhost dynamically from properties when running locally
             for(String url : allowedUrls) {
                  if(url.contains("localhost:5173")) {
                       effectiveFrontendUrl = url.trim();
                       break;
                  }
             }
        }


        if (email == null) {
             response.sendRedirect(effectiveFrontendUrl + "/login?error=OAuth2_Email_Missing");
             return;
        }

        // Find or create the user in the database
        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            // First time login via Google -> Register them
            user = new User();
            user.setEmail(email);
            user.setName(name != null ? name : "Google User");
            // Set a random impossible password for OAuth users so they can't login via standard form
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            userRepository.save(user);
        }

        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        String jwtToken = jwtUtil.generateToken(customUserDetails);

        // Redirect back to frontend auth callback with the JWT token
        String redirectUrl = effectiveFrontendUrl + "/auth/callback?token=" + jwtToken;
        
        // Print it for debugging
        System.out.println("OAuth2 Login Success. Redirecting to: " + redirectUrl);
        
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}