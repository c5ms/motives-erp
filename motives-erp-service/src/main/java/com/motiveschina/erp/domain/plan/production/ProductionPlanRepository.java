package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductionPlanRepository extends DomainRepository<ProductionPlan, Long> {

    Optional<ProductionPlan> findBySalesOrderId(@Param("salesOrderId") Long orderId);

    List<ProductionPlan> findByScheduleStatus(@Param("scheduleStatus") ProductionScheduleStatus scheduleStatus);

}
