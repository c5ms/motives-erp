package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.sys.security.CurrentUser;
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

    void allowPurchase(String identity) {
        purchaseResponsible.add(identity);
    }

}
