package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRequestRepository extends DomainRepository<MaterialRequest, Long> {

    List<MaterialRequest> findByBulkOrderIdAndBulkMaterialId(@Param("bulkOrderId") Long bulkOrderId, @Param("bulkMaterialId") Long bulkMaterialId);

    List<MaterialRequest> findByPurchaseOrderId(@Param("purchaseOrderId") Long purchaseOrderId);

    List<MaterialRequest> findByBulkOrderId(Long id);

    List<MaterialRequest> findByBulkMaterialId(Long id);

    List<MaterialRequest> findByBulkBomId(@Param("bulkBomId") Long bulkBomId);

    boolean existsByBulkMaterialIdAndIsCompleted(Long bulkMaterialId, boolean isCompleted);
}
