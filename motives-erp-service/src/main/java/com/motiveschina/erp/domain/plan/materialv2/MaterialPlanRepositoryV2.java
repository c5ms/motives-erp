package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialPlanRepositoryV2 extends DomainRepository<MaterialPlanV2, Long> {

    Optional<MaterialPlanV2> findBySalesOrderIdAndSalesOrderMaterialId(@Param("salesOrderId") Long salesOrderId, @Param("salesOrderMaterialId") Long salesOrderMaterialId);

}
