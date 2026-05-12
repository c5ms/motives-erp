package com.motiveschina.erp.domain.material.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialShipmentRepository extends DomainRepository<MaterialShipment, Long> {

    List<MaterialShipment> findByDeliveryRequestId(Long deliveryRequestId);

    List<MaterialShipment> findByDeliveryRequestIdIn(List<Long> deliveryRequestIds);

    List<MaterialShipment> findByCustomsDeclarationId(Long customsDeclarationId);

    List<MaterialShipment> findByMaterialBatch_Id(Long materialBatchId);

    List<MaterialShipment> findByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByDeliveryRequestIdAndMaterialBatch_Id(Long deliveryRequestId, Long materialBatchId);

    boolean existsByMaterialBatch_Id(Long materialBatchId);

    boolean existsByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByPurchaseOrder_Id(Long contractId);
}
