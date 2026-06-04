package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeptRepository extends DomainRepository<Dept, Long> {

    List<Dept> findByActiveTrue();

    Optional<Dept> findByDeptCode(String deptCode);

    Optional<Dept> findByDingDeptId(Long dingDeptId);
}
