package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.customer.id = :customerId AND s.contract IS NULL")
    List<ProductionSchedule> findAvailableForContract(@Param("factoryId") Long factoryId, @Param("customerId") Long customerId);

    List<ProductionSchedule> findByContractId(@Param("contractId") Long contractId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    List<ProductionSchedule> findByBulkOrderId(Long bulkOrderId);

    Optional<ProductionSchedule> findByBulkOrderIdAndFactoryId(Long bulkOrderId, Long factoryId);

    List<ProductionSchedule> findByStatus(ProductionScheduleStatus status);

    @Query("SELECT COUNT(s) FROM ProductionSchedule s WHERE s.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);

    long countByBulkOrderId(Long bulkOrderId);
}
