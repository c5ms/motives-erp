package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends DomainRepository<Material, Long> {
}

