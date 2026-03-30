package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import java.util.List;

public interface BulkMaterialCostRepository extends DomainRepository<BulkMaterialCost, Long> {

    List<BulkMaterialCost> findByShipmentCostId(Long shipmentCostId);
}
