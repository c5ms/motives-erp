package com.motiveschina.erp.domain.material.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialShipmentRepository extends DomainRepository<MaterialShipment, Long> {

    List<MaterialShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<MaterialShipment> findByDeliveryRequestIdIn(List<Long> deliveryRequestIds);

    List<MaterialShipment> findByReceiptItem_Id(Long receiptItemId);

    List<MaterialShipment> findByReceiptItem_IdIn(List<Long> receiptItemIds);

    boolean existsByDeliveryRequestIdAndReceiptItem_Id(Long deliveryRequestId, Long receiptItemId);

    boolean existsByReceiptItem_Id(Long receiptItemId);

    boolean existsByReceiptItem_IdIn(List<Long> receiptItemIds);

    boolean existsByContractId(Long contractId);
}
