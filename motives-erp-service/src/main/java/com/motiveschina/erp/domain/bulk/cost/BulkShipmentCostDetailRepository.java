package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentCostDetailRepository extends DomainRepository<BulkShipmentCostDetail, Long> {

    List<BulkShipmentCostDetail> findByShipmentCostId(Long shipmentCostId);

    @Query("SELECT d FROM BulkShipmentCostDetail d " +
           "LEFT JOIN FETCH d.payer " +
           "WHERE d.shipmentCost.id = :shipmentCostId")
    List<BulkShipmentCostDetail> findByShipmentCostIdWithPayer(@Param("shipmentCostId") Long shipmentCostId);

    void deleteByShipmentCostId(Long shipmentCostId);

    void deleteByBulkShipmentId(Long bulkShipmentId);
}