package com.motiveschina.erp.domain.sys.group;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemGroupRepository extends DomainRepository<SystemGroup, Long> {

    List<SystemGroup> findByActiveTrue();
}