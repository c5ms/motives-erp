package com.motiveschina.erp.domain.plan.material;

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

    List<MaterialSchedule> findByBulkOrderId(Long bulkOrderId);

    List<MaterialSchedule> findByBulkMaterialId(Long id);
}
