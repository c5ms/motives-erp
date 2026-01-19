package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactoryMaterialRemainderRepository extends DomainRepository<FactoryMaterialRemainder, Long> {

    List<FactoryMaterialRemainder> findByProductionScheduleId(Long productionScheduleId);
}
