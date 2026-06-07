package com.motiveschina.erp.domain.material.receive;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialReceiptRepository extends DomainRepository<MaterialReceipt, Long> {

    List<MaterialReceipt> findByPurchaseSettlement_Id(Long settlementId);

    @Query("SELECT r FROM MaterialReceipt r WHERE r.purchaseOrder.id = :contractId AND r.status = 'EFFECTIVE' AND r.status = 'EFFECTIVE' AND r.purchaseSettlement IS NULL")
    List<MaterialReceipt> findAvailableForSettlement(@Param("contractId") Long contractId);

    List<MaterialReceipt> findByBulkShipmentOrderId(Long bulkShipmentOrderId);

    List<MaterialReceipt> findByImportOrderId(Long importOrderId);
}
