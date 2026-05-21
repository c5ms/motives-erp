package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogisticsFeeAllocationRepository extends DomainRepository<LogisticsFeeAllocation, Long> {

    List<LogisticsFeeAllocation> findByLogisticsAcceptanceId(Long acceptanceId);

    List<LogisticsFeeAllocation> findByBulkShipmentId(Long shipmentId);

    List<LogisticsFeeAllocation> findByMaterialShipmentId(Long materialShipmentId);

    @Modifying
    @Query("DELETE FROM LogisticsFeeAllocation a WHERE a.logisticsFee.id = :feeId")
    void deleteByLogisticsFeeId(@Param("feeId") Long feeId);

    void deleteByLogisticsAcceptanceId(Long acceptanceId);

    List<LogisticsFeeAllocation> findByBulkShipmentIdIn(List<Long> shipmentIds);

    List<LogisticsFeeAllocation> findByMaterialShipmentIdIn(List<Long> materialShipmentIds);

    @Query("SELECT a FROM LogisticsFeeAllocation a " +
        "LEFT JOIN FETCH a.logisticsFee f " +
        "LEFT JOIN FETCH f.forwarder " +
        "LEFT JOIN FETCH f.company " +
        "LEFT JOIN FETCH a.logisticsAcceptance b " +
        "LEFT JOIN FETCH f.settlement s " +
        "LEFT JOIN FETCH s.payer " +
        "WHERE a.bulkShipmentId IN :shipmentIds")
    List<LogisticsFeeAllocation> findByBulkShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Query("SELECT a FROM LogisticsFeeAllocation a " +
        "LEFT JOIN FETCH a.logisticsFee f " +
        "LEFT JOIN FETCH f.company " +
        "LEFT JOIN FETCH a.materialShipment m " +
        "WHERE a.materialShipmentId IN :shipmentIds " +
        "AND (a.bulkShipmentCostId IS NULL OR a.bulkShipmentCostId = :costId)")
    List<LogisticsFeeAllocation> findByMaterialShipmentIdInWithFeeAndNotUsed(
        @Param("shipmentIds") List<Long> shipmentIds,
        @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE LogisticsFeeAllocation a SET a.bulkShipmentCostId = :costId WHERE a.id IN :ids")
    void occupyByIds(@Param("ids") List<Long> ids, @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE LogisticsFeeAllocation a SET a.bulkShipmentCostId = NULL WHERE a.bulkShipmentCostId = :costId")
    void releaseByBulkShipmentCostId(@Param("costId") Long costId);

}
