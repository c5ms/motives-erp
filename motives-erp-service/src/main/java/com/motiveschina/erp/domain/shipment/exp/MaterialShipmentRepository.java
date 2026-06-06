package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialShipmentRepository extends DomainRepository<MaterialShipment, Long> {

    List<MaterialShipment> findByExportOrderId(Long exportOrderId);


    List<MaterialShipment> findByMaterialBatch_Id(Long materialBatchId);

    List<MaterialShipment> findByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByExportOrderIdAndMaterialBatch_Id(Long exportOrderId, Long materialBatchId);

    boolean existsByMaterialBatch_Id(Long materialBatchId);


    boolean existsByPurchaseOrder_Id(Long contractId);

    List<MaterialShipment> findByShipmentOrderId(Long shipmentOrderId);

    List<MaterialShipment> findByExportOrderIdAndMaterial_Id(Long exportOrderId, Long materialId);

    MaterialShipment findByPurchaseScheduleId(Long purchaseScheduleId);

    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM MaterialShipment m WHERE m.purchaseScheduleId = :scheduleId")
    boolean existsByPurchaseScheduleId(@Param("scheduleId") Long scheduleId);
}
