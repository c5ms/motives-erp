package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    List<ProductionSchedule> findByFactoryIdAndContracted(@Param("factoryId") Long factoryId, @Param("contracted") Boolean contracted);

    List<ProductionSchedule> findByPlanId(@Param("planId") Long planId);

    @Query("SELECT DISTINCT s.factory FROM ProductionSchedule s WHERE s.plan.id = :planId")
    List<Factory> findFactoryIdsByPlanId(@Param("planId") Long planId);

}
