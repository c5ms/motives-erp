package com.motiveschina.erp.domain.sys.user.identity;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 钉钉用户仓库接口。
 * 提供用户实体的持久化操作，包括按钉钉用户ID查询等。
 */
public interface DingUserRepository extends DomainRepository<DingUser, Long> {

    Optional<DingUser> findByUserId(String userId);

    List<DingUser> findByUserIdIn(List<String> userIds);
}