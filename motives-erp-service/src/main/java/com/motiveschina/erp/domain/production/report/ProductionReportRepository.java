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

    Optional<ProductionReport> findByBulkOrder_IdAndReportDateAndFactoryIdAndSchedule_Id(@Param("bulkOrderId") Long bulkOrderId, @Param("reportDate") LocalDate reportDate, @Param("factoryId") Long factoryId, @Param("scheduleId") Long scheduleId);

    List<ProductionReport> findBySchedule_Id(Long scheduleId);

    boolean existsBySchedule_Id(Long scheduleId);


}
