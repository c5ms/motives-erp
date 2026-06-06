package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

/**
 * 用户-采购岗位授权仓库接口。
 * 提供用户采购岗位关联的持久化操作，支持按部门维度查询。
 */
public interface PurchaseResponsibilityRepository extends DomainRepository<PurchaseResponsibility, Long> {
    List<PurchaseResponsibility> findByUserId(Long userId);
    List<PurchaseResponsibility> findByUserIdAndDeptId(Long userId, Long deptId);
    List<PurchaseResponsibility> findByDeptId(Long deptId);
    List<PurchaseResponsibility> findByPositionId(Long positionId);
    void deleteByUserId(Long userId);
    void deleteByUserIdAndDeptId(Long userId, Long deptId);
}
