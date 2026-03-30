package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkShipmentItemRepository extends DomainRepository<BulkShipmentItem, Long> {
}