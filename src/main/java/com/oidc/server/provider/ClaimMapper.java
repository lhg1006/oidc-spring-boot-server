package com.oidc.server.provider;

import org.springframework.security.core.Authentication;

import java.util.Map;

/**
 * Interface for mapping custom claims to JWT tokens.
 * Implement this interface to add your application-specific claims.
 */
public interface ClaimMapper {

    /**
     * Map custom claims for the authenticated user.
     *
     * @param authentication the authentication object containing user details
     * @return Map of claim names to claim values
     */
    Map<String, Object> mapClaims(Authentication authentication);

    /**
     * Get the scope/audience for which these claims are applicable.
     * Return null or empty to apply to all scopes.
     *
     * @return scope identifier or null for all scopes
     */
    default String getScope() {
        return null;
    }
}
