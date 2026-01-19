package com.motiveschina.erp.domain.bulk.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkOrderItemRepository extends DomainRepository<BulkOrderItem, Long> {

}

