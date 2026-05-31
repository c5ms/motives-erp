package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 用户仓库接口。
 * 提供用户实体的持久化操作，包括按钉钉用户ID查询等。
 */
public interface UserRepository extends DomainRepository<User, Long> {

    Optional<User> findByDingUserId(String dingUserId);

    List<User> findByDingUserIdIn(List<String> dingUserIds);
}
