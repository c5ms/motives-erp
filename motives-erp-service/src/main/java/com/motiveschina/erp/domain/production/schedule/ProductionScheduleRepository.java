package com.motiveschina.erp.domain.production.schedule;

import com.motiveschina.erp.domain.core.model.MaterialCheckProgress;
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

    List<ProductionSchedule> findByContract_Id(@Param("contractId") Long contractId);

    boolean existsByBulkOrderId(Long bulkOrderId);

    Optional<ProductionSchedule> findByBulkOrderId(Long bulkOrderId);

    List<ProductionSchedule> findByStatus(ProductionScheduleStatus status);

    List<ProductionSchedule> findByStatusAndIsShipped(ProductionScheduleStatus status, Boolean isShipped);

    List<ProductionSchedule> findByStatusAndIsShippedAndMaterialCheckProgress(
        ProductionScheduleStatus status, 
        Boolean isShipped, 
        MaterialCheckProgress materialCheckProgress
    );

    @Query("SELECT COUNT(s) FROM ProductionSchedule s WHERE s.emlHead.id = :emlHeadId")
    long countByEmlHeadId(@Param("emlHeadId") Long emlHeadId);

    List<ProductionSchedule> findByEmlHeadId(@Param("emlHeadId") Long emlHeadId);

    @Query("SELECT s FROM ProductionSchedule s WHERE s.factory.id = :factoryId AND s.emlHead IS NULL")
    List<ProductionSchedule> findByFactoryIdAndEmlHeadIsNull(@Param("factoryId") Long factoryId);

}
