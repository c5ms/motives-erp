package com.motiveschina.erp.domain.bulk.quotation;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkQuotationItemRepository extends DomainRepository<BulkQuotationItem, Long> {

}

