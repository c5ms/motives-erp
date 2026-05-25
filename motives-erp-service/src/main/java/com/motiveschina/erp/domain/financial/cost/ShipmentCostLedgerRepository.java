package com.motiveschina.erp.domain.financial.cost;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShipmentCostLedgerRepository extends DomainRepository<ShipmentCostLedger, Long> {

    List<ShipmentCostLedger> findByShipmentId(Long shipmentId);

    @Query("SELECT c FROM ShipmentCostLedger c " +
        "LEFT JOIN FETCH c.ownerCompany " +
        "LEFT JOIN FETCH c.counterpartyCompany " +
        "WHERE c.shipment.id IN :shipmentIds")
    List<ShipmentCostLedger> findByShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Modifying
    @Query("DELETE FROM ShipmentCostLedger c WHERE c.shipment.id = :shipmentId")
    void deleteByShipmentId(@Param("shipmentId") Long shipmentId);

    @Modifying
    @Query("DELETE FROM ShipmentCostLedger c WHERE c.shipment.bulkCost.id = :costId")
    void deleteByShipmentCostId(@Param("costId") Long costId);

    @Modifying
    @Query("DELETE FROM ShipmentCostLedger c WHERE c.shipment.id = :bulkShipmentId")
    void deleteByBulkShipmentId(@Param("bulkShipmentId") Long bulkShipmentId);
}
