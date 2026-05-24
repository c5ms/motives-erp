package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentFeeAllocationRepository extends DomainRepository<ShipmentFeeAllocation, Long> {

    List<ShipmentFeeAllocation> findByLogisticsAcceptanceId(Long acceptanceId);

    List<ShipmentFeeAllocation> findByBulkShipmentId(Long shipmentId);

    List<ShipmentFeeAllocation> findByMaterialExportId(Long materialExportId);

    @Modifying
    @Query("DELETE FROM ShipmentFeeAllocation a WHERE a.logisticsFee.id = :feeId")
    void deleteByLogisticsFeeId(@Param("feeId") Long feeId);

    void deleteByLogisticsAcceptanceId(Long acceptanceId);

    List<ShipmentFeeAllocation> findByBulkShipmentIdIn(List<Long> shipmentIds);

    List<ShipmentFeeAllocation> findByMaterialExportIdIn(List<Long> materialExportIds);

    List<ShipmentFeeAllocation> findByShipmentOrderId(Long shipmentOrderId);

    List<ShipmentFeeAllocation> findByShipmentFeeId(Long shipmentFeeId);

    void deleteByShipmentOrderId(Long shipmentOrderId);

    @Query("SELECT a FROM ShipmentFeeAllocation a " +
        "LEFT JOIN FETCH a.logisticsFee f " +
        "LEFT JOIN FETCH f.forwarder " +
        "LEFT JOIN FETCH f.company " +
        "LEFT JOIN FETCH a.logisticsAcceptance b " +
        "LEFT JOIN FETCH f.settlement s " +
        "LEFT JOIN FETCH s.payer " +
        "WHERE a.bulkShipmentId IN :shipmentIds")
    List<ShipmentFeeAllocation> findByBulkShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Query("SELECT a FROM ShipmentFeeAllocation a " +
        "LEFT JOIN FETCH a.logisticsFee f " +
        "LEFT JOIN FETCH f.company " +
        "LEFT JOIN FETCH a.materialExport m " +
        "WHERE a.materialExportId IN :shipmentIds " +
        "AND (a.bulkShipmentCostId IS NULL OR a.bulkShipmentCostId = :costId)")
    List<ShipmentFeeAllocation> findByMaterialExportIdInWithFeeAndNotUsed(
        @Param("shipmentIds") List<Long> shipmentIds,
        @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE ShipmentFeeAllocation a SET a.bulkShipmentCostId = :costId WHERE a.id IN :ids")
    void occupyByIds(@Param("ids") List<Long> ids, @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE ShipmentFeeAllocation a SET a.bulkShipmentCostId = NULL WHERE a.bulkShipmentCostId = :costId")
    void releaseByBulkShipmentCostId(@Param("costId") Long costId);

}
