package com.motiveschina.erp.domain.purchase.plan;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialScheduleRepository extends DomainRepository<MaterialSchedule, Long> {

    List<MaterialSchedule> findBySupplierIdAndContractIdIsNull(@Param("supplierId") Long supplierId);

    List<MaterialSchedule> findByPlanId(Long planId);

    long countByBulkMaterialId(Long bulkMaterialId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    boolean existsByBulkMaterialId(Long bulkMaterialId);

    List<MaterialSchedule> findByContractId(Long contractId);

    List<MaterialSchedule> findByReceiveFactoryIdAndStatus(@Param("receiveFactoryId") Long receiveFactoryId, @Param("status") MaterialScheduleStatus status);
}
