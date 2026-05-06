package com.motiveschina.erp.domain.purchase.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderFeeRepository extends DomainRepository<PurchaseOrderFee, Long> {

    List<PurchaseOrderFee> findByPurchaseOrder_Id(Long contractId);

    List<PurchaseOrderFee> findByPurchaseOrder_IdAndIsSettledFalse(Long contractId);
}
