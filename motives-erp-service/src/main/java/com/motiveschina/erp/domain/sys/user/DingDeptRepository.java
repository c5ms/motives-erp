package com.motiveschina.erp.domain.sys.user.identity;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 钉钉部门仓库接口。
 * 提供部门实体的持久化操作，包括按钉钉部门ID查询、按父部门ID查询子部门等。
 */
@Repository
public interface DingDeptRepository extends DomainRepository<DingDept, Long> {

    Optional<DingDept> findByDeptId(Long deptId);

    List<DingDept> findByParentId(Long parentId);
}