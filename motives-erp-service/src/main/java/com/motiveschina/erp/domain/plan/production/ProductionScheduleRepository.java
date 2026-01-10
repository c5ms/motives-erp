package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.contractStatus = :contractStatus AND EXISTS (SELECT 1 FROM BulkOrder o WHERE o.id = s.bulkOrderId AND o.customer.id = :customerId)")
    List<ProductionSchedule> findByFactoryIdAndContractStatusAndCustomerId(@Param("factoryId") Long factoryId, @Param("contractStatus") ProductionScheduleContractStatus contractStatus, @Param("customerId") Long customerId);

    List<ProductionSchedule> findByPlanId(@Param("planId") Long planId);

    List<ProductionSchedule> findByContractId(@Param("contractId") Long contractId);

    @Query("SELECT DISTINCT s.factory FROM ProductionSchedule s WHERE s.plan.id = :planId")
    List<Factory> findFactoryIdsByPlanId(@Param("planId") Long planId);

    List<ProductionSchedule> findByBulkOrderIdIn(@Param("bulkOrderIds") Set<Long> bulkOrderIds);

}
