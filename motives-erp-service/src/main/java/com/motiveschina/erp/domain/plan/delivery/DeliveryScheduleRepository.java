package com.motiveschina.erp.domain.plan.delivery;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryScheduleRepository extends DomainRepository<DeliverySchedule, Long> {

    List<DeliverySchedule> findByPlanId(@Param("planId") Long planId);

    List<DeliverySchedule> findBySalesOrderId(@Param("salesOrderId") Long salesOrderId);

}

