package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeptRepository extends DomainRepository<Dept, Long> {

    List<Dept> findByActiveTrue();

    Optional<Dept> findByCode(String code);
}
