package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseShipmentRepository extends DomainRepository<MaterialPurchaseShipment, Long> {

    List<MaterialPurchaseShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<MaterialPurchaseShipment> findByDeliveryRequestIdIn(List<Long> deliveryRequestIds);

    List<MaterialPurchaseShipment> findByReceiptItem_Id(Long receiptItemId);

    List<MaterialPurchaseShipment> findByReceiptItem_IdIn(List<Long> receiptItemIds);

    boolean existsByDeliveryRequestIdAndReceiptItem_Id(Long deliveryRequestId, Long receiptItemId);

    boolean existsByReceiptItem_Id(Long receiptItemId);

    boolean existsByReceiptItem_IdIn(List<Long> receiptItemIds);

    boolean existsByContractId(Long contractId);
}
