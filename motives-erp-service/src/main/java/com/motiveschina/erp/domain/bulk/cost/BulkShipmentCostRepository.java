package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkShipmentCostRepository extends DomainRepository<BulkShipmentCost, Long> {


    @Query("SELECT d FROM BulkShipmentCost d " +
           "LEFT JOIN FETCH d.payer " +
           "WHERE d.bulkCost.id = :bulkShipmentCostId")
    List<BulkShipmentCost> findByBulkShipmentCost_IdWithPayer(@Param("bulkShipmentCostId") Long bulkShipmentCostId);
}
