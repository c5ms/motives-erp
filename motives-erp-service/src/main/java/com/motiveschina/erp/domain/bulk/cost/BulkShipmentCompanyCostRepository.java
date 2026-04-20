package com.motiveschina.erp.domain.bulk.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BulkShipmentCompanyCostRepository extends DomainRepository<BulkShipmentCompanyCost, Long> {

    List<BulkShipmentCompanyCost> findByShipmentId(Long shipmentId);

    @Query("SELECT c FROM BulkShipmentCompanyCost c " +
           "LEFT JOIN FETCH c.company " +
           "WHERE c.shipment.id IN :shipmentIds")
    List<BulkShipmentCompanyCost> findByShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Modifying
    @Query("DELETE FROM BulkShipmentCompanyCost c WHERE c.shipment.id = :shipmentId")
    void deleteByShipmentId(@Param("shipmentId") Long shipmentId);

    @Modifying
    @Query("DELETE FROM BulkShipmentCompanyCost c WHERE c.shipment.shipmentCost.id = :costId")
    void deleteByShipmentCostId(@Param("costId") Long costId);
}