package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.context.CurrentUser;
import com.motiveschina.erp.domain.sys.user.DingUser;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;

import java.util.HashSet;
import java.util.Set;

@With
@Getter
@RequiredArgsConstructor
public class DefaultCurrentUser implements CurrentUser {

    private final DingUser dingUser;
    private final Set<Long> purchaseRoleIds = new HashSet<>();
    private final boolean isAdmin;
    private final boolean isAnonymous;

    @Override
    public long getId() {
        return dingUser.getId();
    }

    @Override
    public long getDeptId() {
        return dingUser.getDeptId();
    }

    @Override
    public Set<Long> getPurchaseRoleIds() {
        return purchaseRoleIds;
    }

    @Override
    public boolean shouldFilterByPurchaseRole() {
        return !isAdmin && !isAnonymous;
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

    void addPurchaseRoleId(Long roleId) {
        purchaseRoleIds.add(roleId);
    }
}
