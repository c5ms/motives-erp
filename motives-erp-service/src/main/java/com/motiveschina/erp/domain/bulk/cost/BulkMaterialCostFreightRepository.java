package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkMaterialCostFreightRepository extends DomainRepository<BulkMaterialCostFreight, Long> {

    List<BulkMaterialCostFreight> findByMaterialCostId(Long materialCostId);

    void deleteByMaterialCostId(Long materialCostId);
}