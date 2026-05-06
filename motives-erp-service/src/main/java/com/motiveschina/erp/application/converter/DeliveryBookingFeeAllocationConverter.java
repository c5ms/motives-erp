package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeAllocationDto;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFeeAllocation;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeliveryBookingFeeAllocationConverter {

    public DeliveryBookingFeeAllocationDto toDto(DeliveryBookingFeeAllocation entity) {
        if (entity == null) return null;

        var dto = new DeliveryBookingFeeAllocationDto();
        dto.setId(entity.getId());
        dto.setDeliveryBookingId(entity.getDeliveryBookingId());
        dto.setDeliveryBookingFeeId(entity.getDeliveryBookingFeeId());
        dto.setBulkShipmentId(entity.getBulkShipmentId());
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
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

        MaterialShipment materialShipment = entity.getMaterialShipment();
        if (materialShipment != null) {
            if (materialShipment.getPurchaseOrder() != null && materialShipment.getPurchaseOrder().getNo() != null) {
                dto.setInvoiceNo(materialShipment.getPurchaseOrder().getNo().toString());
            }
        }

        return dto;
    }
}
