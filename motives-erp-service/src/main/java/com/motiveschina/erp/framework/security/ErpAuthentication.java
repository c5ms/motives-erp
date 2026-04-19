package com.motiveschina.erp.framework.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.Serial;
import java.util.stream.Collectors;

/**
 * ERP 认证对象（已认证）
 * 
 * 实现 Spring Security Authentication，存储认证后的用户信息。
 */
@Getter
@Setter
public class ErpAuthentication extends AbstractAuthenticationToken {
    @Serial
    private static final long serialVersionUID = 1L;

    private String credential;
    private UserDetails userDetails;
    private Identification identification;

    public ErpAuthentication(Identification identification, UserDetails userDetails, String credential) {
        super(userDetails.getPermissions().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
        this.identification = identification;
        this.userDetails = userDetails;
        this.credential = credential;
    }

    @Override
    public Object getPrincipal() {
        return userDetails;
    }

    @Override
    public boolean isAuthenticated() {
        return !userDetails.isAnonymous();
    }

    @Override
    public Object getCredentials() {
        return credential;
    }

    @Override
    public Object getDetails() {
        return identification;
    }

}