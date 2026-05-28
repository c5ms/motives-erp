package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemGroupRepository extends DomainRepository<SystemGroup, Long> {

    List<SystemGroup> findByActiveTrue();

    Optional<SystemGroup> findByCode(String code);
}
