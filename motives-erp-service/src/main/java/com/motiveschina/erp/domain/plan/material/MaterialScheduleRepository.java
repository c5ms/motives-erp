package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialScheduleRepository extends DomainRepository<MaterialSchedule, Long> {

    List<MaterialSchedule> findBySupplierIdAndContractIdIsNull(@Param("supplierId") Long supplierId);

    List<MaterialSchedule> findByPlanId(@Param("planId") Long planId);

    long countByBulkMaterialId(Long bulkMaterialId);

    List<MaterialSchedule> findByContractId(Long contractId);
}
