package com.motiveschina.erp.framework.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MotivesAuthenticationProvider implements AuthenticationProvider {

    private final List<Authenticator> authenticators;

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(PrincipalAuthenticationToken.class);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        var principalAuthenticationToken = (PrincipalAuthenticationToken) authentication;

        var principal = principalAuthenticationToken.getPrincipal();
        var credential = principalAuthenticationToken.getCredentials();

        var subject = authenticators.stream()
            .filter(authenticator -> authenticator.support(principal))
            .findFirst()
            .map(authenticator -> authenticator.authenticate(principal))
            .orElseThrow(() -> new AccessDeniedException("认证失败,不支持的用户类型"));

        log.info("用户认证完成:{}", subject);

        return new MotivesAuthentication(principal, credential, subject);
    }


}
