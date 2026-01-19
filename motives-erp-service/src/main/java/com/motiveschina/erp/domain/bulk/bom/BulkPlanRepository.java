package com.motiveschina.erp.domain.bulk.bom;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;

public interface BulkPlanRepository extends DomainRepository<BulkPlan, Long> {
    List<BulkPlan> findByOrdersIn(List<BulkOrder> orders);
}
