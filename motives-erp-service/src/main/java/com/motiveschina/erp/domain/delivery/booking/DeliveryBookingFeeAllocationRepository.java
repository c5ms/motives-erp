package com.motiveschina.erp.domain.delivery.booking;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryBookingFeeAllocationRepository extends DomainRepository<DeliveryBookingFeeAllocation, Long> {

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentId(Long shipmentId);

    List<DeliveryBookingFeeAllocation> findByDeliveryBookingFeeId(Long feeId);

    void deleteByDeliveryBookingId(Long bookingId);

    List<DeliveryBookingFeeAllocation> findByBulkShipmentIdIn(List<Long> shipmentIds);
}