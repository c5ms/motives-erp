package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkOtherCostRepository extends DomainRepository<BulkOtherCost, Long> {

    List<BulkOtherCost> findByCostId(Long costId);

    List<BulkOtherCost> findByOtherFeeId(Long otherFeeId);

    void deleteByCostIdAndOtherFeeId(Long costId, Long otherFeeId);

    void deleteByCostId(Long costId);
}
