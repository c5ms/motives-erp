package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryBookingFeeAllocationRepository extends DomainRepository<DeliveryBookingFeeAllocation, Long> {

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentId(Long shipmentId);

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingFeeId(Long feeId);

    void deleteByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentIdIn(List<Long> shipmentIds);

    @Query("SELECT a FROM DeliveryBookingFeeAllocation a " +
           "LEFT JOIN FETCH a.deliveryBookingFee f " +
           "LEFT JOIN FETCH f.forwarder " +
           "LEFT JOIN FETCH a.deliveryBooking b " +
           "LEFT JOIN FETCH f.settlement s " +
           "LEFT JOIN FETCH s.payer " +
           "WHERE a.bulkShipmentId IN :shipmentIds")
    List<DeliveryBookingFeeAllocation> findByBulkShipmentIdInWithDetails(@Param("shipmentIds") List<Long> shipmentIds);
}