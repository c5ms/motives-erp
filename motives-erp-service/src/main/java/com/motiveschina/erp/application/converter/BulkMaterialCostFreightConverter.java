package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkMaterialCostFreightDto;
import com.motiveschina.erp.domain.bulk.cost.BulkFreightCost;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialCostFreightConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;

    public BulkMaterialCostFreightDto toDto(BulkFreightCost entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostFreightDto();
        dto.setId(entity.getId());
        dto.setMaterialCostId(entity.getMaterialCost() != null ? entity.getMaterialCost().getId() : null);
        dto.setMaterialShipmentId(entity.getMaterialShipmentId());
        dto.setDeliveryBookingFeeId(entity.getDeliveryBookingFeeId());
        dto.setFeeType(entity.getFeeType());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmountOriginal(entity.getAllocatedAmountOriginal());
        dto.setAllocatedAmountUsd(entity.getAllocatedAmountUsd());
        dto.setPayerId(entity.getPayerId());

        MaterialShipment shipment = entity.getMaterialShipment();
        if (shipment != null) {
            if (shipment.getPurchaseOrder() != null && shipment.getPurchaseOrder().getNo() != null) {
                dto.setMaterialShipmentNo(shipment.getPurchaseOrder().getNo().toString());
            }

            Long deliveryRequestId = shipment.getDeliveryRequestId();
            if (deliveryRequestId != null) {
                Optional<DeliveryRequest> requestOpt = deliveryRequestRepository.findById(deliveryRequestId);
                if (requestOpt.isPresent()) {
                    DeliveryRequest request = requestOpt.get();
                    Long deliveryBookingId = request.getDeliveryBookingId();
                    if (deliveryBookingId != null) {
                        Optional<DeliveryBooking> bookingOpt = deliveryBookingRepository.findById(deliveryBookingId);
                        if (bookingOpt.isPresent() && bookingOpt.get().getNo() != null) {
                            dto.setDeliveryBookingNo(bookingOpt.get().getNo().toString());
                        }
                    }
                }
            }

            if (shipment.getMaterialBatch() != null && shipment.getMaterialBatch().getMaterialReceipt() != null) {
                var receipt = shipment.getMaterialBatch().getMaterialReceipt();
                if (receipt.getNo() != null) {
                    dto.setMaterialReceiptNo(receipt.getNo().toString());
                }
            }
        }

        return dto;
    }
}
