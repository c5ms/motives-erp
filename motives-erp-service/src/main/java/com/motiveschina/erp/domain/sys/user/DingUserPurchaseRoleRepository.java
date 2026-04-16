package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface DingUserPurchaseRoleRepository extends DomainRepository<DingUserPurchaseRole, Long> {

    List<DingUserPurchaseRole> findByDingUserId(Long dingUserId);

    List<DingUserPurchaseRole> findByPurchaseRoleId(Long purchaseRoleId);

    void deleteByDingUserId(Long dingUserId);
}
