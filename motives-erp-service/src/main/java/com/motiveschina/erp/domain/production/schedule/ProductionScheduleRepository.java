package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.contractStatus = :contractStatus AND s.customer.id = :customerId")
    List<ProductionSchedule> findByFactoryIdAndContractStatusAndCustomerId(@Param("factoryId") Long factoryId, @Param("contractStatus") ProductionScheduleContractStatus contractStatus, @Param("customerId") Long customerId);

    List<ProductionSchedule> findByRequestId(@Param("planId") Long planId);

    List<ProductionSchedule> findByContractId(@Param("contractId") Long contractId);

    @Query("SELECT DISTINCT s.factory FROM ProductionSchedule s WHERE s.request.id = :requestId")
    List<Factory> findFactoryIdsByRequestId(@Param("requestId") Long requestId);

    List<ProductionSchedule> findByBulkOrderId(Long bulkOrderId);

    @Query("SELECT s FROM ProductionSchedule s WHERE s.request.id = :planId AND s.factory.id = :factoryId")
    List<ProductionSchedule> findByPlanIdAndFactoryId(@Param("planId") Long planId, @Param("factoryId") Long factoryId);

    @Query("""
        SELECT s FROM ProductionSchedule s
        WHERE s.bulkOrderId IN :bulkOrderIds
          AND s.factory.id = :factoryId
          AND s.isCompleted = true
          AND s.materialRemainderStatus = :status
          AND (:excludeIds IS NULL OR s.id NOT IN :excludeIds)
        """)
    List<ProductionSchedule> findAvailableForRemain(@Param("bulkOrderIds") List<Long> bulkOrderIds,
                                                    @Param("factoryId") Long factoryId,
                                                    @Param("status") ProductionScheduleMaterialRemainStatus status,
                                                    @Param("excludeIds") List<Long> excludeIds);

    @Query("SELECT s FROM ProductionSchedule s WHERE s.bulkOrderId IN :bulkOrderIds")
    List<ProductionSchedule> findAllInBulkOrders(@Param("bulkOrderIds") List<Long> bulkOrderIds);

    @Query("SELECT DISTINCT s FROM ProductionSchedule s LEFT JOIN FETCH s.request LEFT JOIN FETCH s.factory LEFT JOIN FETCH s.customer WHERE s.bulkOrderId IN :bulkOrderIds")
    List<ProductionSchedule> findAllInBulkOrdersWithDetails(@Param("bulkOrderIds") List<Long> bulkOrderIds);
}
