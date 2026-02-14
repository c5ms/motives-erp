package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.Optional;

public interface ProductionMaterialReturnRepository extends DomainRepository<ProductionMaterialReturn, Long> {

    Optional<ProductionMaterialReturn> findByProductionScheduleId(Long productionScheduleId);
}
