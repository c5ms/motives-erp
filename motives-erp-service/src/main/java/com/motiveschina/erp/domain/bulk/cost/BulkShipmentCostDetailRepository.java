package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentCostDetailRepository extends DomainRepository<BulkShipmentCostDetail, Long> {

    List<BulkShipmentCostDetail> findByShipmentCostId(Long shipmentCostId);

    void deleteByShipmentCostId(Long shipmentCostId);

    void deleteByBulkShipmentId(Long bulkShipmentId);
}