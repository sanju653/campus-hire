package com.smartplacement.smartplacement.security;

import com.smartplacement.smartplacement.entity.RefreshToken;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.repository.UserRepository;
import com.smartplacement.smartplacement.service.RefreshTokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String registrationId = oauthToken.getAuthorizedClientRegistrationId().toUpperCase(); // GOOGLE or GITHUB
        OAuth2User oauthUser = oauthToken.getPrincipal();
        Map<String, Object> attributes = oauthUser.getAttributes();

        String email = extractEmail(registrationId, attributes);
        String[] names = extractNames(registrationId, attributes);
        String firstName = names[0];
        String lastName = names[1];

        if (email == null || email.isBlank()) {
            String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                    .queryParam("error", "Could not retrieve email from " + registrationId)
                    .build()
                    .encode()
                    .toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
            return;
        }

        String normalizedEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        if (user == null) {
            user = User.builder()
                    .email(normalizedEmail)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .firstName(firstName)
                    .lastName(lastName)
                    .role("STUDENT")
                    .emailVerified(true)
                    .accountStatus("ACTIVE")
                    .authProvider(registrationId)
                    .build();
            user = userRepository.save(user);
            log.info("Created new OAuth2 user ({}): {}", registrationId, normalizedEmail);
        } else {
            String status = user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE";
            if ("SUSPENDED".equalsIgnoreCase(status) || "DEACTIVATED".equalsIgnoreCase(status)) {
                String msg = "SUSPENDED".equalsIgnoreCase(status)
                        ? "Your account is suspended. Please contact an administrator."
                        : "Your account has been deactivated. Please contact an administrator.";
                String errorUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                        .queryParam("error", msg)
                        .build()
                        .encode()
                        .toUriString();
                getRedirectStrategy().sendRedirect(request, response, errorUrl);
                return;
            }
            if (!Boolean.TRUE.equals(user.getEmailVerified())) {
                user.setEmailVerified(true);
                userRepository.save(user);
            }
        }

        String roleName = user.getRole() != null ? user.getRole() : "STUDENT";
        String jwt = jwtService.generateToken(user.getEmail(), roleName);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/oauth2/redirect")
                .queryParam("token", jwt)
                .queryParam("refreshToken", refreshToken.getToken())
                .queryParam("userId", user.getId())
                .queryParam("email", user.getEmail())
                .queryParam("firstName", user.getFirstName())
                .queryParam("lastName", user.getLastName())
                .queryParam("role", roleName)
                .build()
                .encode()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String extractEmail(String provider, Map<String, Object> attrs) {
        Object emailAttr = attrs.get("email");
        if (emailAttr instanceof String emailStr && !emailStr.isBlank()) {
            return emailStr;
        }
        // Fallback when GitHub user keeps email private
        if ("GITHUB".equals(provider)) {
            Object login = attrs.get("login");
            if (login instanceof String loginStr && !loginStr.isBlank()) {
                return loginStr + "@users.noreply.github.com";
            }
        }
        return null;
    }

    private String[] extractNames(String provider, Map<String, Object> attrs) {
        if ("GOOGLE".equals(provider)) {
            String given = stringOrEmpty(attrs.get("given_name"));
            String family = stringOrEmpty(attrs.get("family_name"));
            if (!given.isBlank()) {
                return new String[]{given, family.isBlank() ? "-" : family};
            }
        }

        String fullName = stringOrEmpty(attrs.get("name"));
        if (!fullName.isBlank()) {
            String[] parts = fullName.trim().split("\\s+", 2);
            return new String[]{parts[0], parts.length > 1 ? parts[1] : "-"};
        }

        String login = stringOrEmpty(attrs.get("login"));
        return new String[]{login.isBlank() ? "User" : login, "-"};
    }

    private String stringOrEmpty(Object val) {
        return val instanceof String s ? s : "";
    }
}
