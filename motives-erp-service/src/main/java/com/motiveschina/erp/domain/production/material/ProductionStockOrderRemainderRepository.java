package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionStockOrderRemainderRepository extends DomainRepository<ProductionStockOrderRemainder, Long> {

    List<ProductionStockOrderRemainder> findByProductionScheduleId(Long productionScheduleId);
}
