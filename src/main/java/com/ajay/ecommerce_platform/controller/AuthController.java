package com.ajay.ecommerce_platform.controller;

import com.ajay.ecommerce_platform.model.Users;
import com.ajay.ecommerce_platform.repo.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepo userRepo;

    public AuthController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        Users user = userRepo.findByUsername(authentication.getName());

        if (user == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return ResponseEntity.ok(
                new AuthUserResponse(
                        user.getUsername(),
                        user.getRole(),
                        "ROLE_ADMIN".equals(user.getRole())
                )
        );
    }

    public record AuthUserResponse(
            String username,
            String role,
            boolean admin
    ) {
    }
}
