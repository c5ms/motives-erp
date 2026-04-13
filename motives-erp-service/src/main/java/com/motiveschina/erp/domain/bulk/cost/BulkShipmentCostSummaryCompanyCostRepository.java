package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import java.util.List;

public interface BulkShipmentCostSummaryCompanyCostRepository extends DomainRepository<BulkShipmentCostSummaryCompanyCost, Long> {

    List<BulkShipmentCostSummaryCompanyCost> findBySummaryItemId(Long summaryItemId);

    void deleteBySummaryItemId(Long summaryItemId);
}