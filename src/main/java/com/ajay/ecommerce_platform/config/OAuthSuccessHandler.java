package com.ajay.ecommerce_platform.config;

import com.ajay.ecommerce_platform.service.JWTService;
import com.ajay.ecommerce_platform.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final JWTService jwtService;

    public OAuthSuccessHandler(UserService userService,
                               JWTService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String provider = "OAUTH2";

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            provider = oauthToken.getAuthorizedClientRegistrationId().toUpperCase();
        }

        String username = oauthUser.getAttribute("email");

        if (username == null || username.isBlank()) {
            username = oauthUser.getAttribute("login");
        }

        if (username == null || username.isBlank()) {
            Object id = oauthUser.getAttribute("id");
            username = provider.toLowerCase() + "_" + id;
        }

        userService.saveOAuthUser(username, provider);

        String token = jwtService.generateToken(username);

        System.out.println("JWT Token : " + token);

        response.sendRedirect(
                "http://localhost:5173/oauth-success?token=" +
                        URLEncoder.encode(token, StandardCharsets.UTF_8)
        );
    }
}
