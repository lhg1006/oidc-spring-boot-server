package com.oidc.server.provider;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Interface for providing user authentication details.
 * Implement this interface to integrate your own user management system.
 */
public interface UserProvider {

    /**
     * Load user by username for authentication.
     *
     * @param username the username identifying the user
     * @return UserDetails object containing user information
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException if user not found
     */
    UserDetails loadUserByUsername(String username);

    /**
     * Check if this provider can handle the given username.
     * Useful when multiple providers are registered.
     *
     * @param username the username to check
     * @return true if this provider can handle the username
     */
    default boolean supports(String username) {
        return true;
    }
}
