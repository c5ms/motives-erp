package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialPurchaseScheduleRepository extends DomainRepository<MaterialPurchaseSchedule, Long> {

    List<MaterialPurchaseSchedule> findBySupplierIdAndContractIsNull(@Param("supplierId") Long supplierId);

    List<MaterialPurchaseSchedule> findByRequestId(Long requestId);

    long countByBulkMaterial_Id(Long bulkMaterialId);

    boolean existsByBulkOrder_Id(Long bulkOrderId);

    boolean existsByBulkMaterial_Id(Long bulkMaterialId);

    List<MaterialPurchaseSchedule> findByContractId(Long contractId);

    List<MaterialPurchaseSchedule> findAllByContract(MaterialPurchaseContract contract);

    List<MaterialPurchaseSchedule> findByPurchaseOrder_Id(Long purchaseOrderId);

    void deleteByPurchaseOrder_Id(Long purchaseOrderId);

    List<MaterialPurchaseSchedule> findByContractEntryId(Long contractEntryId);

    List<MaterialPurchaseSchedule> findByBulkMaterial_IdIn(List<Long> bulkMaterialIds);
}
