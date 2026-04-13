package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import java.util.Optional;

public interface BulkShipmentCostSummaryRepository extends DomainRepository<BulkShipmentCostSummary, Long> {

    Optional<BulkShipmentCostSummary> findByShipmentCostId(Long shipmentCostId);

    void deleteByShipmentCostId(Long shipmentCostId);
}