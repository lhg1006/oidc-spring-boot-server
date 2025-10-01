package com.oidc.server.config;

import com.oidc.server.provider.ClaimMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.List;
import java.util.Map;

@Configuration
public class TokenCustomizerConfig {

    private final List<ClaimMapper> claimMappers;

    public TokenCustomizerConfig(List<ClaimMapper> claimMappers) {
        this.claimMappers = claimMappers;
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {
        return context -> {
            if (context.getTokenType().getValue().equals("id_token") ||
                    context.getTokenType().getValue().equals("access_token")) {

                var claims = context.getClaims();
                var authentication = context.getPrincipal();

                // Apply all registered claim mappers
                for (ClaimMapper mapper : claimMappers) {
                    Map<String, Object> customClaims = mapper.mapClaims(authentication);
                    if (customClaims != null) {
                        customClaims.forEach(claims::claim);
                    }
                }
            }
        };
    }
}
