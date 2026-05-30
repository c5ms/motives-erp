package com.motiveschina.erp.domain.sys.user.position;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

/**
 * 用户采购职责仓库接口。
 * 提供用户采购职责关联的持久化操作，包括按用户ID查询职责、按岗位ID查询用户等。
 */
public interface UserPurchaseResponsibilityRepository extends DomainRepository<UserPurchaseResponsibility, Long> {

    List<UserPurchaseResponsibility> findByUserId(Long userId);

    List<UserPurchaseResponsibility> findByPositionId(Long positionId);

    void deleteByUserId(Long userId);
}