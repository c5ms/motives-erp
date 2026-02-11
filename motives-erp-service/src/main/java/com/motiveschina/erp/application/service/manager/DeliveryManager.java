package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeliveryManager {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;

}
