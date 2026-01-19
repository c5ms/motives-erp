package com.motiveschina.erp.domain.common.user;


import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;


public interface DingUserRepository extends DomainRepository<DingUser, Long> {
    Optional<DingUser> findByUserId(String userId);

    List<DingUser> findByUserIdIn(List<String> userIds);
}
