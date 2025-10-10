package com.oidc.server.provider;

import com.oidc.server.repository.OidcUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Default ClaimMapper implementation with basic user information.
 * Provides username, email, and roles.
 */
@Component
@ConditionalOnProperty(name = "oidc.default-claim-mapper.enabled", havingValue = "true", matchIfMissing = true)
public class DefaultClaimMapper implements ClaimMapper {

    @Autowired
    private OidcUserRepository userRepository;

    @Override
    public Map<String, Object> mapClaims(Authentication authentication) {
        Map<String, Object> claims = new HashMap<>();

        String username = authentication.getName();

        // Add username
        claims.put("preferred_username", username);

        // Add roles
        var roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("roles", roles);

        // Fetch user from database to get email and role
        userRepository.findByUsername(username).ifPresent(user -> {
            claims.put("email", user.getEmail());
            claims.put("role", user.getRole());
        });

        return claims;
    }
}
