package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.framework.security.Identification;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.Serial;
import java.util.stream.Collectors;

/**
 * ERP 认证对象（已认证）
 * <p>
 * 实现 Spring Security Authentication，存储认证后的用户信息。
 */
@Getter
@Setter
public class ErpAuthentication extends AbstractAuthenticationToken {
    @Serial
    private static final long serialVersionUID = 1L;

    private String credential;
    private CurrentUser currentUser;
    private Identification identification;

    public ErpAuthentication(Identification identification, CurrentUser currentUser, String credential) {
        super(currentUser.getPermissions().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
        this.identification = identification;
        this.currentUser = currentUser;
        this.credential = credential;
    }

    @Override
    public Object getPrincipal() {
        return currentUser;
    }

    @Override
    public boolean isAuthenticated() {
        return !currentUser.isAnonymous();
    }

    @Override
    public Object getCredentials() {
        return credential;
    }

    @Override
    public Object getDetails() {
        return currentUser;
    }

}
