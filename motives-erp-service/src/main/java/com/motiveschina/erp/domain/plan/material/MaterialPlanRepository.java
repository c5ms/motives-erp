package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialPlanRepository extends DomainRepository<MaterialPlan, Long> {

    Optional<MaterialPlan> findBySalesOrderIdAndSalesOrderMaterialId(@Param("salesOrderId") Long salesOrderId, @Param("salesOrderMaterialId") Long salesOrderMaterialId);

    List<MaterialPlan> findBySalesOrderMaterialId(@Param("salesOrderMaterialId") Long salesOrderMaterialId);

}
