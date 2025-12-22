package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialScheduleRepository extends DomainRepository<MaterialSchedule, Long> {

    List<MaterialSchedule> findBySupplierIdAndOrdered(@Param("supplierId") Long supplierId, @Param("ordered") Boolean ordered);

    List<MaterialSchedule> findByPlanId(@Param("planId") Long planId);

    @Query("SELECT DISTINCT s.supplier FROM MaterialSchedule s WHERE s.plan.id = :planId")
    List<Supplier> findSuppliersByPlanId(@Param("planId") Long planId);

}
