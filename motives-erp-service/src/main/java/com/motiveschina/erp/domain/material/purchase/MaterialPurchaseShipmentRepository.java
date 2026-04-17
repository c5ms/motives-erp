package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseShipmentRepository extends DomainRepository<MaterialPurchaseShipment, Long> {

    List<MaterialPurchaseShipment> findByDeliveryRequestId(Long deliveryRequestId);

    boolean existsByDeliveryRequestIdAndReceiptItem_Id(Long deliveryRequestId, Long receiptItemId);

    boolean existsByReceiptItem_Id(Long receiptItemId);

    boolean existsByReceiptItem_IdIn(List<Long> receiptItemIds);

    boolean existsByContractId(Long contractId);
}
