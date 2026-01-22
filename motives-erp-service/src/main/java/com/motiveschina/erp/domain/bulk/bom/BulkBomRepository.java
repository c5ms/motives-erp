package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkBomRepository extends DomainRepository<BulkBom, Long> {
}
