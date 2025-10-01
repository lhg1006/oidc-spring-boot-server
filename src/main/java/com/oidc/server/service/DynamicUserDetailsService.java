package com.oidc.server.service;

import com.oidc.server.provider.UserProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dynamic UserDetailsService that delegates to registered UserProvider implementations.
 */
@Service
public class DynamicUserDetailsService implements UserDetailsService {

    private final List<UserProvider> userProviders;

    public DynamicUserDetailsService(List<UserProvider> userProviders) {
        this.userProviders = userProviders;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        for (UserProvider provider : userProviders) {
            if (provider.supports(username)) {
                try {
                    return provider.loadUserByUsername(username);
                } catch (UsernameNotFoundException e) {
                    // Continue to next provider
                }
            }
        }
        throw new UsernameNotFoundException("User not found: " + username);
    }
}
