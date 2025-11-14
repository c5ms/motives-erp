package com.motiveschina.erp.framework.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.Collections;

public class PrincipalAuthenticationToken extends AbstractAuthenticationToken {

    private final Principal principal;
    private final String credential;

    public PrincipalAuthenticationToken(Principal principal, String credential) {
        super(Collections.emptyList());
        this.principal = principal;
        this.credential = credential;
    }

    @Override
    public String getCredentials() {
        return credential;
    }

    @Override
    public Principal getPrincipal() {
        return principal;
    }

    @Override
    public String getName() {
        if (null == principal) {
            return null;
        }
        return principal.getName();
    }
}
