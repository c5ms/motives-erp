package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeAllocationDto;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocation;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeliveryBookingFeeAllocationConverter {

    public DeliveryBookingFeeAllocationDto toDto(DeliveryBookingFeeAllocation entity) {
        if (entity == null) return null;

        var dto = new DeliveryBookingFeeAllocationDto();
        dto.setId(entity.getId());
        dto.setDeliveryBookingId(Optional.ofNullable(entity.getDeliveryBooking()).map(DomainRoot::getId).orElse(null));
        dto.setDeliveryBookingFeeId(Optional.ofNullable(entity.getDeliveryBookingFee()).map(DomainRoot::getId).orElse(null));
        dto.setBulkShipmentId(Optional.ofNullable(entity.getBulkShipment()).map(DomainRoot::getId).orElse(null));
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmount(entity.getAllocatedAmount());

        DeliveryBookingFee fee = entity.getDeliveryBookingFee();
        if (fee != null) {
            dto.setFeeType(fee.getFeeType());
            if (fee.getForwarder() != null) {
                dto.setForwarderName(fee.getForwarder().getShortName() != null 
                    ? fee.getForwarder().getShortName() 
                    : fee.getForwarder().getName());
            }
        }

        BulkShipment shipment = entity.getBulkShipment();
        if (shipment != null) {
            dto.setInvoiceNo(shipment.getInvoiceNo());
        }

        return dto;
    }
}