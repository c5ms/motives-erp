package com.motiveschina.erp.framework.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.Collections;

/**
 * 身份标识令牌（未认证）
 * 
 * 登录前创建的认证令牌，包含身份标识和凭证。
 */
public class IdentificationToken extends AbstractAuthenticationToken {

    private final Identification identification;
    private final String credential;

    public IdentificationToken(Identification identification, String credential) {
        super(Collections.emptyList());
        this.identification = identification;
        this.credential = credential;
    }

    @Override
    public Object getCredentials() {
        return credential;
    }

    @Override
    public Object getPrincipal() {
        return identification;
    }

    @Override
    public String getName() {
        if (identification == null) {
            return null;
        }
        return identification.getIdentifier();
    }
}