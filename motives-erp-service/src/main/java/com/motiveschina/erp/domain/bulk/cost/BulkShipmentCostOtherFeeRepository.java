package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentCostOtherFeeRepository extends DomainRepository<BulkShipmentCostOtherFee, Long> {

    List<BulkShipmentCostOtherFee> findByCostId(Long costId);

    List<BulkShipmentCostOtherFee> findByOtherFeeId(Long otherFeeId);

    void deleteByCostIdAndOtherFeeId(Long costId, Long otherFeeId);

    void deleteByCostId(Long costId);
}