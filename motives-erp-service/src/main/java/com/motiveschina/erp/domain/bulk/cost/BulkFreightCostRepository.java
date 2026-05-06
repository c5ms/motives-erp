package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkFreightCostRepository extends DomainRepository<BulkFreightCost, Long> {

    List<BulkFreightCost> findByMaterialCostId(Long materialCostId);

    void deleteByMaterialCostId(Long materialCostId);
}
