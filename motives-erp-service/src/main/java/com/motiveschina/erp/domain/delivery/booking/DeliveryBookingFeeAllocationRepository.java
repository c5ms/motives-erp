package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryBookingFeeAllocationRepository extends DomainRepository<DeliveryBookingFeeAllocation, Long> {

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentId(Long shipmentId);

    List<DeliveryBookingFeeAllocation> findByMaterialPurchaseShipmentId(Long materialShipmentId);

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingFeeId(Long feeId);

    @Modifying
    @Query("DELETE FROM DeliveryBookingFeeAllocation a WHERE a.deliveryBookingFee.id = :feeId")
    void deleteByDeliveryBookingFeeId(@Param("feeId") Long feeId);

    void deleteByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentIdIn(List<Long> shipmentIds);

    List<DeliveryBookingFeeAllocation> findByMaterialPurchaseShipmentIdIn(List<Long> materialShipmentIds);

    @Query("SELECT a FROM DeliveryBookingFeeAllocation a " +
           "LEFT JOIN FETCH a.deliveryBookingFee f " +
           "LEFT JOIN FETCH f.forwarder " +
           "LEFT JOIN FETCH f.company " +
           "LEFT JOIN FETCH a.deliveryBooking b " +
           "LEFT JOIN FETCH f.settlement s " +
           "LEFT JOIN FETCH s.payer " +
           "WHERE a.bulkShipmentId IN :shipmentIds")
    List<DeliveryBookingFeeAllocation> findByBulkShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Query("SELECT a FROM DeliveryBookingFeeAllocation a " +
           "LEFT JOIN FETCH a.deliveryBookingFee f " +
           "LEFT JOIN FETCH f.forwarder " +
           "LEFT JOIN FETCH f.company " +
           "LEFT JOIN FETCH a.materialPurchaseShipment m " +
           "WHERE a.materialPurchaseShipmentId IN :shipmentIds")
    List<DeliveryBookingFeeAllocation> findByMaterialPurchaseShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);

    @Query("SELECT a FROM DeliveryBookingFeeAllocation a " +
           "LEFT JOIN FETCH a.deliveryBookingFee f " +
           "LEFT JOIN FETCH f.company " +
           "LEFT JOIN FETCH a.materialPurchaseShipment m " +
           "WHERE a.materialPurchaseShipmentId IN :shipmentIds " +
           "AND (a.bulkShipmentCostId IS NULL OR a.bulkShipmentCostId = :costId)")
    List<DeliveryBookingFeeAllocation> findByMaterialPurchaseShipmentIdInWithFeeAndNotUsed(
        @Param("shipmentIds") List<Long> shipmentIds, 
        @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE DeliveryBookingFeeAllocation a SET a.bulkShipmentCostId = :costId WHERE a.id IN :ids")
    void occupyByIds(@Param("ids") List<Long> ids, @Param("costId") Long costId);

    @Modifying
    @Query("UPDATE DeliveryBookingFeeAllocation a SET a.bulkShipmentCostId = NULL WHERE a.bulkShipmentCostId = :costId")
    void releaseByBulkShipmentCostId(@Param("costId") Long costId);

    @Query("SELECT a FROM DeliveryBookingFeeAllocation a " +
           "LEFT JOIN FETCH a.deliveryBookingFee f " +
           "LEFT JOIN FETCH f.company " +
           "LEFT JOIN FETCH a.materialPurchaseShipment m " +
           "WHERE a.materialPurchaseShipmentId IN :shipmentIds")
    List<DeliveryBookingFeeAllocation> findByMaterialPurchaseShipmentIdInWithFee(@Param("shipmentIds") List<Long> shipmentIds);
}