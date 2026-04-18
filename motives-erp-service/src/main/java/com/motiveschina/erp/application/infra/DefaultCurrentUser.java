package com.motiveschina.erp.application.infra;

import com.motiveschina.erp.domain.sys.user.CurrentUser;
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
    private final Set<String> purchaseResponsible = new HashSet<>();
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
    public boolean isAllowPurchase(String type) {
        return purchaseResponsible.contains(type);
    }

    @Override
    public boolean shouldFilterByPurchaseRole() {
        return !isAdmin && !isAnonymous;
    }

    void allowPurchase(String identity) {
        purchaseResponsible.add(identity);
    }

    void addPurchaseRoleId(Long roleId) {
        purchaseRoleIds.add(roleId);
    }
}
