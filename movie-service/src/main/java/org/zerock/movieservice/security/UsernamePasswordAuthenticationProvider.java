package org.zerock.movieservice.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.zerock.movieservice.delegator.AuthenticationDelegator;

@Component
public class UsernamePasswordAuthenticationProvider implements AuthenticationProvider {

    private final AuthenticationDelegator delegator;

    public UsernamePasswordAuthenticationProvider(AuthenticationDelegator delegator) {
        this.delegator = delegator;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String userId =  authentication.getName();
        String password = authentication.getCredentials().toString();

        delegator.restAuth(userId, password);
        return new UsernamePasswordAuthenticationToken(userId, password);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
