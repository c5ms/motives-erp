package com.motiveschina.erp.domain.purchase.order;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderEntryRepository extends DomainRepository<PurchaseOrderEntry, Long>, JpaRepository<PurchaseOrderEntry, Long> {

    List<PurchaseOrderEntry> findByPurchaseOrder_Id(Long contractId);
}

