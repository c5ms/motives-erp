package com.motiveschina.erp.domain.shipment.bulk;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkShipmentItemRepository extends DomainRepository<BulkShipmentItem, Long> {
}
