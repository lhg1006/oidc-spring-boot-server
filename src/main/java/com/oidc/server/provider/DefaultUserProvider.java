package com.oidc.server.provider;

import com.oidc.server.entity.OidcUser;
import com.oidc.server.repository.OidcUserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Default UserProvider implementation using OidcUser entity.
 * This will be active unless you provide your own UserProvider implementation.
 */
@Component
@ConditionalOnProperty(name = "oidc.default-user-provider.enabled", havingValue = "true", matchIfMissing = true)
public class DefaultUserProvider implements UserProvider {

    private final OidcUserRepository userRepository;

    public DefaultUserProvider(OidcUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        OidcUser oidcUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(oidcUser.getUsername())
                .password(oidcUser.getPassword())
                .roles(oidcUser.getRole())
                .disabled(!oidcUser.getEnabled())
                .build();
    }
}
