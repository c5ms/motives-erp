package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseScheduleRepository extends DomainRepository<MaterialPurchaseSchedule, Long> {

    List<MaterialPurchaseSchedule> findBySupplierIdAndContractIsNull(@Param("supplierId") Long supplierId);

    List<MaterialPurchaseSchedule> findByRequestId(Long requestId);

    long countByBulkMaterialId(Long bulkMaterialId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    boolean existsByBulkMaterialId(Long bulkMaterialId);

    List<MaterialPurchaseSchedule> findByContractId(Long contractId);

    // 找可用于收料的采购计划（指定合同，未完全收货的）
    @Query("SELECT s FROM MaterialPurchaseSchedule s WHERE s.contract.id = :contractId AND s.isReceived = false")
    List<MaterialPurchaseSchedule> findAvailableForReceipt(@Param("contractId") Long contractId);

}
