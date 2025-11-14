package com.motiveschina.erp.framework.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.Serial;
import java.util.stream.Collectors;

@Getter
@Setter
public class MotivesAuthentication extends AbstractAuthenticationToken {
    @Serial
    private static final long serialVersionUID = 1L;

    private String credential;
    private Subject subject;
    private Principal principal;

    public MotivesAuthentication(Principal principal, String credential, Subject subject) {
        super(subject.getAuthorities().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
        this.subject = subject;
        this.credential = credential;
        this.principal = principal;
    }

    @Override
    public Principal getPrincipal() {
        return principal;
    }

    @Override
    public boolean isAuthenticated() {
        return !subject.isAnonymous();
    }

    @Override
    public String getCredentials() {
        return credential;
    }

    @Override
    public Subject getDetails() {
        return subject;
    }

}
