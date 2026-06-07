package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentFeeAllocationRepository extends DomainRepository<ShipmentFeeAllocation, Long> {

    void deleteByBulkShipmentOrderId(Long bulkShipmentOrderId);

    @Query("SELECT a FROM ShipmentFeeAllocation a " +
        "LEFT JOIN FETCH a.shipmentFee f " +
        "LEFT JOIN FETCH f.forwarder " +
        "LEFT JOIN FETCH f.company " +
        "LEFT JOIN FETCH f.settlement s " +
        "LEFT JOIN FETCH s.payer " +
        "WHERE a.bulkShipmentId IN :shipmentIds")
    List<ShipmentFeeAllocation> findByBulkShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Query("SELECT a FROM ShipmentFeeAllocation a " +
        "LEFT JOIN FETCH a.shipmentFee f " +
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

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
           "FROM ShipmentFeeAllocation a " +
           "WHERE a.shipmentFeeId IN :feeIds")
    boolean existsByShipmentFeeIdIn(@Param("feeIds") List<Long> feeIds);

}
