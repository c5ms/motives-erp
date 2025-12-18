package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductionScheduleRepository extends DomainRepository<ProductionSchedule, Long> {

}
