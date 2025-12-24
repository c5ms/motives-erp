package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialScheduleRepository extends DomainRepository<MaterialSchedule, Long> {

    List<MaterialSchedule> findBySupplierIdAndContracted(@Param("supplierId") Long supplierId, @Param("contracted") Boolean contracted);

    List<MaterialSchedule> findByPlanId(@Param("planId") Long planId);

    long countBySalesOrderMaterialId(Long salesOrderMaterialId);
}
