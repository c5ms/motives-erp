package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.framework.core.DomainRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentFeeRepository extends DomainRepository<ShipmentFee, Long> {

    List<ShipmentFee> findByBookingId(Long bookingId);

    List<ShipmentFee> findByBookingIdIn(List<Long> bookingIds);

    void deleteByBookingId(Long bookingId);

    List<ShipmentFee> findByBulkShipmentOrderId(Long bulkShipmentOrderId);

    List<ShipmentFee> findByBulkShipmentOrderIdIn(List<Long> bulkShipmentOrderIds);

    void deleteByBulkShipmentOrderId(Long bulkShipmentOrderId);
}
