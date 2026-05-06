package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SampleProductionReportRepository extends DomainRepository<SampleProductionReport, Long> {

    @Query("SELECT r FROM SampleProductionReport r WHERE r.schedule.id = :scheduleId ORDER BY r.id")
    List<SampleProductionReport> findBySchedule_Id(@Param("scheduleId") Long scheduleId);
}
