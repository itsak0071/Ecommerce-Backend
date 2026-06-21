package com.ajay.ecommerce_platform.service;

import com.ajay.ecommerce_platform.model.Users;
import com.ajay.ecommerce_platform.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserRepo repo;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public Users register(Users user) {

        user.setPassword(encoder.encode(user.getPassword()));

        // Default Local User
        user.setRole("ROLE_USER");
        user.setProvider("LOCAL");

        repo.save(user);

        return user;
    }

    public Users saveOAuthUser(String username, String provider) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("OAuth user identity is missing");
        }

        Users existingUser = repo.findByUsername(username);

        if (existingUser != null) {
            return existingUser;
        }

        Users user = new Users();

        user.setUsername(username);
        user.setPassword(encoder.encode("oauthuser"));

        user.setProvider(provider);
        user.setRole("ROLE_USER");

        return repo.save(user);
    }

    public String verify(Users user) {
        return "TEMP_LOGIN_DISABLED";
    }
}
