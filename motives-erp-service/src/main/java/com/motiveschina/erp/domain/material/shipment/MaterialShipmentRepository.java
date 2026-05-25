package com.motiveschina.erp.domain.material.shipment;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialShipmentRepository extends DomainRepository<MaterialShipment, Long> {

    List<MaterialShipment> findByShipmentOrderId(Long shipmentOrderId);

    List<MaterialShipment> findByShipmentOrderIdIn(List<Long> shipmentOrderIds);

    List<MaterialShipment> findByCustomsAcceptanceId(Long customsAcceptanceId);

    List<MaterialShipment> findByMaterialBatch_Id(Long materialBatchId);

    List<MaterialShipment> findByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByShipmentOrderIdAndMaterialBatch_Id(Long shipmentOrderId, Long materialBatchId);

    boolean existsByMaterialBatch_Id(Long materialBatchId);

    boolean existsByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByPurchaseOrder_Id(Long contractId);
}
