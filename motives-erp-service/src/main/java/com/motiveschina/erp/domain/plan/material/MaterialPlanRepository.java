package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MaterialPlanRepository extends DomainRepository<MaterialPlan, Long> {

    Optional<MaterialPlan> findBySalesOrderIdAndSalesOrderMaterialId(@Param("salesOrderId") Long salesOrderId, @Param("salesOrderMaterialId") Long salesOrderMaterialId);

    List<MaterialPlan> findBySalesOrderMaterialId(Long salesOrderMaterialId);

    List<MaterialPlan> findBySalesOrderMaterialIdIn(List<Long> materials);

    int countBySalesOrderId(Long id);
}

