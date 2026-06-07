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

    List<MaterialShipment> findByMaterialExportOrderId(Long materialExportOrderId);

    @Query("SELECT DISTINCT ms.emlHead FROM MaterialShipment ms WHERE ms.materialExportOrderId = :orderId AND ms.emlHead IS NOT NULL")
    List<com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead> findDistinctEmlHeadsByMaterialExportOrderId(@Param("orderId") Long orderId);

    /**
     * 查询已完成出口单中指向指定手册的料件复出运记录
     */
    @Query("SELECT ms FROM MaterialShipment ms " +
           "JOIN ExportOrder eo ON eo.id = ms.exportOrderId " +
           "WHERE ms.materialImport IS NOT NULL " +
           "AND ms.emlHead.id = :emlHeadId " +
           "AND eo.status = 'COMPLETED'")
    List<MaterialShipment> findCompletedMaterialImportShipmentsByEmlHead(@Param("emlHeadId") Long emlHeadId);
}
