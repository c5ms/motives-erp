package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentFeeRepository extends DomainRepository<ShipmentFee, Long> {

    List<ShipmentFee> findByBookingId(Long bookingId);

    List<ShipmentFee> findByBookingIdIn(List<Long> bookingIds);

    void deleteByBookingId(Long bookingId);

    List<ShipmentFee> findByShipmentOrderId(Long shipmentOrderId);

    List<ShipmentFee> findByShipmentOrderIdIn(List<Long> shipmentOrderIds);

    void deleteByShipmentOrderId(Long shipmentOrderId);
}
