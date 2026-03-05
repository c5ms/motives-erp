package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface DingUserRoleRepository extends DomainRepository<DingUserRole, Long> {

    List<DingUserRole> findByDingUserId(Long dingUserId);

    void deleteByDingUserId(Long dingUserId);

    void deleteByRoleId(Long roleId);
}
