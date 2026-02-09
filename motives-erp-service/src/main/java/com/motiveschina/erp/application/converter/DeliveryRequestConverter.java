package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequest;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryRequestConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;

    public Optional<DeliveryRequestDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return deliveryRequestRepository.findById(id).map(this::toDto);
    }

    public DeliveryRequestDto toDto(DeliveryRequest request) {
        if (request == null) {
            return null;
        }
        String bulkShipmentNo = null;
        String invoiceNo = null;
        if (request.getBulkShipmentId() != null) {
            var shipmentOpt = bulkShipmentRepository.findById(request.getBulkShipmentId());
            if (shipmentOpt.isPresent()) {
                var s = shipmentOpt.get();
                bulkShipmentNo = s.getNo() != null ? s.getNo().toString() : null;
                invoiceNo = s.getInvoiceNo();
            }
        }
        return DeliveryRequestDto.builder()
            .id(request.getId())
            .version(request.getVersion())
            .deliveryType(request.getDeliveryType())
            .bulkShipmentId(request.getBulkShipmentId())
            .bulkShipmentNo(bulkShipmentNo)
            .invoiceNo(invoiceNo)
            .deliveryOrderId(request.getDeliveryOrderId())
            .status(request.getStatus())
            .createAt(request.getCreateAt())
            .updateAt(request.getUpdateAt())
            .build();
    }
}
