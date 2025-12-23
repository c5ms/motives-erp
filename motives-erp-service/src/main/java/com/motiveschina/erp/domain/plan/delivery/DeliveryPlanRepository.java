package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryPlanRepository extends DomainRepository<DeliveryPlan, Long> {

    Optional<DeliveryPlan> findBySalesOrderId(@Param("salesOrderId") Long salesOrderId);

    List<DeliveryPlan> findByCustomerId(@Param("customerId") Long customerId);

}

