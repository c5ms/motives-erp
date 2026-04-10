package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseFeeRepository extends DomainRepository<MaterialPurchaseFee, Long> {

    List<MaterialPurchaseFee> findByBulkOrder_IdOrderByIdDesc(Long bulkOrderId);
}
