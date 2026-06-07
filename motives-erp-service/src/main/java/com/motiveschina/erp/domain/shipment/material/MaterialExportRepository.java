package com.motiveschina.erp.domain.shipment.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialExportRepository extends DomainRepository<MaterialExport, Long> {

    List<MaterialExport> findByExportOrderId(Long exportOrderId);


    List<MaterialExport> findByMaterialBatch_Id(Long materialBatchId);

    List<MaterialExport> findByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByExportOrderIdAndMaterialBatch_Id(Long exportOrderId, Long materialBatchId);

    boolean existsByMaterialBatch_Id(Long materialBatchId);


    boolean existsByPurchaseOrder_Id(Long contractId);

    List<MaterialExport> findByBulkShipmentOrderId(Long bulkShipmentOrderId);

    List<MaterialExport> findByExportOrderIdAndMaterial_Id(Long exportOrderId, Long materialId);

    MaterialExport findByPurchaseScheduleId(Long purchaseScheduleId);

    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM MaterialExport m WHERE m.purchaseScheduleId = :scheduleId")
    boolean existsByPurchaseScheduleId(@Param("scheduleId") Long scheduleId);

    List<MaterialExport> findByMaterialExportOrderId(Long materialExportOrderId);

    @Query("SELECT DISTINCT ms.emlHead FROM MaterialExport ms WHERE ms.materialExportOrderId = :orderId AND ms.emlHead IS NOT NULL")
    List<com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead> findDistinctEmlHeadsByMaterialExportOrderId(@Param("orderId") Long orderId);

    @Query("SELECT DISTINCT ms.emlHead FROM MaterialExport ms WHERE ms.exportOrderId = :exportOrderId AND ms.emlHead IS NOT NULL")
    List<com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead> findDistinctEmlHeadsByExportOrderId(@Param("exportOrderId") Long exportOrderId);

    /**
     * 查询已完成出口单中指向指定手册的料件复出运记录
     */
    @Query("SELECT ms FROM MaterialExport ms " +
           "JOIN ExportOrder eo ON eo.id = ms.exportOrderId " +
           "WHERE ms.materialImport IS NOT NULL " +
           "AND ms.emlHead.id = :emlHeadId " +
           "AND eo.status = 'COMPLETED'")
    List<MaterialExport> findCompletedMaterialImportShipmentsByEmlHead(@Param("emlHeadId") Long emlHeadId);
}
