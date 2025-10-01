package com.oidc.server.provider;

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

    @Override
    public Map<String, Object> mapClaims(Authentication authentication) {
        Map<String, Object> claims = new HashMap<>();

        // Add username
        claims.put("preferred_username", authentication.getName());

        // Add roles
        var roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("roles", roles);

        return claims;
    }
}
