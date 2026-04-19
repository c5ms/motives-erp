package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.DingUser;
import lombok.Getter;
import lombok.With;

import java.util.HashSet;
import java.util.Set;

@With
@Getter
public class DefaultCurrentUser implements CurrentUser {

    private final DingUser dingUser;
    private final boolean isAdmin;
    private final boolean isAnonymous;

    private final Set<Long> purchaseRoles = new HashSet<>();
    private final Set<String> permissions = new HashSet<>();

    public DefaultCurrentUser(DingUser dingUser, boolean isAdmin, boolean isAnonymous) {
        this.dingUser = dingUser;
        this.isAdmin = isAdmin;
        this.isAnonymous = isAnonymous;
    }

    @Override
    public long getId() {
        return dingUser.getId();
    }

    @Override
    public long getDeptId() {
        return dingUser.getDeptId();
    }

    @Override
    public String getUserId() {
        return dingUser.getUserId();
    }

    @Override
    public String getName() {
        return dingUser.getName();
    }

    @Override
    public boolean isAnonymous() {
        return this.isAnonymous;
    }

    @Override
    public boolean isAdmin() {
        return this.isAdmin;
    }

    @Override
    public DingUser getDingUser() {
        return this.dingUser;
    }

    void addPurchaseRole(Long role) {
        purchaseRoles.add(role);
    }

    void addPermission(String permission) {
        permissions.add(permission);
    }
}
