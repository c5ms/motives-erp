package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

    List<ProductionSchedule> findByFactoryIdAndStatusAndContracted(@Param("factoryId") Long factoryId, @Param("status") ProductionScheduleStatus status, @Param("contracted") Boolean contracted);

}
