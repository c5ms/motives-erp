package com.motiveschina.erp.domain.financial.profit;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShipmentProfitLedgerRepository extends DomainRepository<ShipmentProfitLedger, Long> {

    List<ShipmentProfitLedger> findByShipmentId(Long shipmentId);

    List<ShipmentProfitLedger> findBySourceAcceptanceId(Long sourceAcceptanceId);

    List<ShipmentProfitLedger> findByMaterialShipmentId(Long materialShipmentId);

    @Query("SELECT p FROM ShipmentProfitLedger p " +
        "LEFT JOIN FETCH p.ownerCompany " +
        "LEFT JOIN FETCH p.ownerFactory " +
        "WHERE p.shipment.id IN :shipmentIds")
    List<ShipmentProfitLedger> findByShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.shipment.id = :shipmentId")
    void deleteByShipmentId(@Param("shipmentId") Long shipmentId);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.materialShipmentId = :materialShipmentId")
    void deleteByMaterialShipmentId(@Param("materialShipmentId") Long materialShipmentId);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.sourceAcceptanceId = :sourceAcceptanceId")
    void deleteBySourceAcceptanceId(@Param("sourceAcceptanceId") Long sourceAcceptanceId);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.shipment.id IN :shipmentIds")
    void deleteByShipmentIdIn(@Param("shipmentIds") List<Long> shipmentIds);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.materialShipmentId IN :materialShipmentIds")
    void deleteByMaterialShipmentIdIn(@Param("materialShipmentIds") List<Long> materialShipmentIds);

    @Modifying
    @Query("DELETE FROM ShipmentProfitLedger p WHERE p.exportOrderId = :exportOrderId")
    void deleteByExportOrderId(@Param("exportOrderId") Long exportOrderId);
}
