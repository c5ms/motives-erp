package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRole;
import com.motiveschina.erp.domain.sys.user.DingUserPurchaseRoleRepository;
import com.motiveschina.erp.framework.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRolePermissionService {

    private final DingUserPurchaseRoleRepository dingUserPurchaseRoleRepository;

    public Set<Long> getCurrentUserPurchaseRoleIds() {
        if (SecurityUtils.isAdmin() || SecurityUtils.isAnonymous()) {
            return null;
        }

        DingUser currentUser = ServiceUtils.getDingUser();
        List<DingUserPurchaseRole> userPurchaseRoles = dingUserPurchaseRoleRepository.findByDingUserId(currentUser.getId());
        
        return userPurchaseRoles.stream()
            .map(DingUserPurchaseRole::getPurchaseRoleId)
            .collect(Collectors.toSet());
    }

    public boolean isAdmin() {
        return SecurityUtils.isAdmin();
    }

    public boolean isAnonymous() {
        return SecurityUtils.isAnonymous();
    }

    public boolean shouldFilterByPurchaseRole() {
        return !isAdmin() && !isAnonymous();
    }
}
