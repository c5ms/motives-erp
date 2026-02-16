package com.motiveschina.erp.domain.sys.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialTypeRepository extends DomainRepository<MaterialType, Long> {

    MaterialType findByCode(String code);
}
