package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends DomainRepository<Group, Long> {

    List<Group> findByActiveTrue();

    Optional<Group> findByDeptCode(String deptCode);
}