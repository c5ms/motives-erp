package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkMaterialCostFreightDto;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostFreight;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BulkMaterialCostFreightConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;

    public BulkMaterialCostFreightDto toDto(BulkMaterialCostFreight entity) {
        if (entity == null) return null;

        var dto = new BulkMaterialCostFreightDto();
        dto.setId(entity.getId());
        dto.setMaterialCostId(entity.getMaterialCost() != null ? entity.getMaterialCost().getId() : null);
        dto.setMaterialPurchaseShipmentId(entity.getMaterialPurchaseShipmentId());
        dto.setDeliveryBookingFeeId(entity.getDeliveryBookingFeeId());
        dto.setFeeType(entity.getFeeType());
        dto.setFeeTypeCate(entity.getFeeTypeCate());
        dto.setCurrency(entity.getCurrency());
        dto.setAllocatedAmountOriginal(entity.getAllocatedAmountOriginal());
        dto.setAllocatedAmountUsd(entity.getAllocatedAmountUsd());
        dto.setPayerId(entity.getPayerId());
        dto.setPayerName(entity.getPayerName());

        MaterialPurchaseShipment shipment = entity.getMaterialPurchaseShipment();
        if (shipment != null) {
            if (shipment.getContract() != null && shipment.getContract().getNo() != null) {
                dto.setMaterialPurchaseShipmentNo(shipment.getContract().getNo().toString());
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

            if (shipment.getReceiptItem() != null && shipment.getReceiptItem().getReceipt() != null) {
                var receipt = shipment.getReceiptItem().getReceipt();
                if (receipt.getNo() != null) {
                    dto.setReceiptNo(receipt.getNo().toString());
                }
            }
        }

        return dto;
    }
}