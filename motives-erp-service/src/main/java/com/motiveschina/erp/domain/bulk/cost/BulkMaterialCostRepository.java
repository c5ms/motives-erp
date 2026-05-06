package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BulkMaterialCostRepository extends DomainRepository<BulkMaterialCost, Long> {

    List<BulkMaterialCost> findByBulkShipmentCost_Id(Long bulkShipmentCostId);

    List<BulkMaterialCost> findByBulkShipment_IdIn(List<Long> bulkShipmentIds);

    @Query("SELECT m FROM BulkMaterialCost m " +
           "LEFT JOIN FETCH m.company " +
           "LEFT JOIN FETCH m.supplier " +
           "LEFT JOIN FETCH m.factory " +
           "LEFT JOIN FETCH m.material " +
           "LEFT JOIN FETCH m.bulkShipment s " +
           "LEFT JOIN FETCH m.bulkOrder " +
           "WHERE m.bulkShipmentCost.id = :costId")
    List<BulkMaterialCost> findByBulkShipmentCost_IdWithDetails(@Param("costId") Long costId);

    @Query("SELECT m FROM BulkMaterialCost m " +
           "LEFT JOIN FETCH m.material " +
           "LEFT JOIN FETCH m.supplier " +
           "LEFT JOIN FETCH m.factory " +
           "LEFT JOIN FETCH m.company " +
           "WHERE m.bulkShipmentId IN :bulkShipmentIds")
    List<BulkMaterialCost> findByBulkShipmentIdInWithDetails(@Param("bulkShipmentIds") List<Long> bulkShipmentIds);
}
