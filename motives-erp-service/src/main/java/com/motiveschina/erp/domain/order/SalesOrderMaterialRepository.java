package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOrderMaterialRepository extends DomainRepository<SalesOrderMaterial, Long> {
}

