package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseRepository extends DomainRepository<MaterialPurchase, Long> {

    List<MaterialPurchase> findBySupplierIdAndContractIdIsNull(@Param("supplierId") Long supplierId);

    List<MaterialPurchase> findByRequestId(Long requestId);

    long countByBulkMaterialId(Long bulkMaterialId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    boolean existsByBulkMaterialId(Long bulkMaterialId);

    List<MaterialPurchase> findByContractId(Long contractId);

    @Query("SELECT mp FROM MaterialPurchase mp WHERE mp.status = :status " +
        "AND (:receiveFactoryId IS NULL OR mp.receiveFactory.id = :receiveFactoryId) " +
        "AND (:supplierId IS NULL OR mp.supplier.id = :supplierId) " +
        "AND (:materialCategory IS NULL OR mp.materialCategory = :materialCategory)")
    List<MaterialPurchase> findAvailableForReceipt(@Param("receiveFactoryId") Long receiveFactoryId,
                                                  @Param("supplierId") Long supplierId,
                                                  @Param("materialCategory") MaterialCategory materialCategory,
                                                  @Param("status") MaterialPurchaseStatus status);
}
