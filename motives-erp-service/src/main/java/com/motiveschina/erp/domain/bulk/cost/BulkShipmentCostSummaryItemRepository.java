package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import java.util.List;

public interface BulkShipmentCostSummaryItemRepository extends DomainRepository<BulkShipmentCostSummaryItem, Long> {

    List<BulkShipmentCostSummaryItem> findBySummaryId(Long summaryId);

    void deleteBySummaryId(Long summaryId);
}