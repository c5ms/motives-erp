package com.motiveschina.erp.domain.production.report;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductionReportRepository extends DomainRepository<ProductionReport, Long> {

    @Query("select r from ProductionReport r where r.bulkOrder.id = :bulkOrderId order by r.reportDate desc,r.factory.id asc")
    List<ProductionReport> findByBulkOrderId(@Param("bulkOrderId") Long bulkOrderId);

    Optional<ProductionReport> findByBulkOrderIdAndReportDateAndFactoryIdAndScheduleId(@Param("bulkOrderId") Long bulkOrderId, @Param("reportDate") LocalDate reportDate, @Param("factoryId") Long factoryId, @Param("scheduleId") Long scheduleId);

    List<ProductionReport> findByScheduleId(Long scheduleId);


}
