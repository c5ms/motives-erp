package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ProductionMaterialReceiptRepository extends DomainRepository<ProductionMaterialReceipt, Long> {

    @Query("select coalesce(sum(item.receiveQty), 0) from ProductionMaterialReceiptItem item where item.purchaseId = :purchaseId and  item.receipt.status  = :status")
    BigDecimal sumReceivedQty(@Param("purchaseId") Long purchaseId, @Param("status") ProductionMaterialReceiptStatus status);

}
