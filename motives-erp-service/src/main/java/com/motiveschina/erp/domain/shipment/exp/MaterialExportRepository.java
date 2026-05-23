package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialExportRepository extends DomainRepository<MaterialExport, Long> {

    List<MaterialExport> findByExportOrderId(Long exportOrderId);

    List<MaterialExport> findByExportOrderIdIn(List<Long> exportOrderIds);

    List<MaterialExport> findByCustomsAcceptanceId(Long customsAcceptanceId);

    List<MaterialExport> findByMaterialBatch_Id(Long materialBatchId);

    List<MaterialExport> findByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByExportOrderIdAndMaterialBatch_Id(Long exportOrderId, Long materialBatchId);

    boolean existsByMaterialBatch_Id(Long materialBatchId);

    boolean existsByMaterialBatch_IdIn(List<Long> materialBatchIds);

    boolean existsByPurchaseOrder_Id(Long contractId);
}
