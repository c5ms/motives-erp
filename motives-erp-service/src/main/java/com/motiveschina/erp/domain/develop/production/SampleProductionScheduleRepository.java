package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SampleProductionScheduleRepository extends DomainRepository<SampleProductionSchedule, Long> {

    @Query("SELECT s FROM SampleProductionSchedule s WHERE s.sampleOrder.id = :sampleOrderId")
    Optional<SampleProductionSchedule> findBySampleOrderId(@Param("sampleOrderId") Long sampleOrderId);

    @Query("SELECT s FROM SampleProductionSchedule s LEFT JOIN FETCH s.sampleOrder o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.style LEFT JOIN FETCH s.factory LEFT JOIN FETCH s.reports WHERE s.id = :id")
    Optional<SampleProductionSchedule> findByIdWithOrderAndReports(@Param("id") Long id);
}
