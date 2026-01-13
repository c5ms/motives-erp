package com.motiveschina.erp.domain.common.user;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DingDeptRepository extends DomainRepository<DingDept, Long> {

    Optional<DingDept> findByDeptId(Long deptId);

    Optional<DingDept> getByDeptId(Long deptId);

    List<DingDept> findByParentId(Long parentId);
}
