package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryRequestConverter {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final CustomerConverter customerConverter;

    public Optional<DeliveryRequestDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return deliveryRequestRepository.findById(id).map(this::toDto);
    }

    public Optional<DeliveryRequestVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return deliveryRequestRepository.findById(id).map(this::toVo);
    }

    public DeliveryRequestVo toVo(DeliveryRequest request) {
        if (request == null) return null;
        return DeliveryRequestVo.builder()
            .id(request.getId())
            .no(request.getNo() != null ? request.getNo().toString() : null)
            .build();
    }

    public DeliveryRequestDto toDto(DeliveryRequest request) {
        if (request == null) return null;
        var bulks = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
        Long firstBulkShipmentId = null;
        String bulkShipmentNo = null;
        for (BulkShipment s : bulks) {
            if (firstBulkShipmentId == null) {
                firstBulkShipmentId = s.getId();
                bulkShipmentNo = s.getNo() != null ? s.getNo().toString() : null;
                break;
            }
        }
        var invoiceNos = request.getInvoiceNos();
        var invoiceNosList = invoiceNos != null && !invoiceNos.isEmpty() ? new ArrayList<>(invoiceNos) : null;
        var invoiceNo = invoiceNos != null && !invoiceNos.isEmpty() ? invoiceNos.get(0) : null;
        var deliveryBookingVo = request.getDeliveryBookingId() != null
            ? deliveryBookingConverter.toVo(request.getDeliveryBookingId()).orElse(null)
            : null;
        var customerVo = request.getCustomer() != null ? customerConverter.toVo(request.getCustomer().getId()).orElse(null) : null;
        return DeliveryRequestDto.builder()
            .id(request.getId())
            .version(request.getVersion())
            .deliveryType(request.getGoodType())
            .customerId(request.getCustomer() != null ? request.getCustomer().getId() : null)
            .customerVo(customerVo)
            .shipDate(request.getShipDate())
            .portOfLoading(request.getPortOfLoading())
            .portOfDestination(request.getPortOfDestination())
            .no(request.getNo() != null ? request.getNo().toString() : null)
            .shipper(request.getShipper())
            .consignee(request.getConsignee())
            .notifier(request.getNotifier())
            .loadingContact(request.getLoadingContact())
            .totalQuantity(request.getTotalQuantity())
            .totalGrossWeight(request.getTotalGrossWeight())
            .totalNetWeight(request.getTotalNetWeight())
            .totalCarton(request.getTotalCarton())
            .totalVolume(request.getTotalVolume())
            .totalValue(request.getTotalValue())
            .transportType(request.getTransportType())
            .containerType(request.getContainerType())
            .containerQuantity(request.getContainerQuantity())
            .packingDescription(request.getPackingDescription())
            .remark(request.getRemark())
            .invoiceNos(invoiceNosList)
            .bulkShipmentId(firstBulkShipmentId)
            .bulkShipmentNo(bulkShipmentNo)
            .invoiceNo(invoiceNo)
            .deliveryOrderId(request.getDeliveryBookingId())
            .deliveryBookingVo(deliveryBookingVo)
            .status(request.getStatus())
            .createAt(request.getCreateAt())
            .updateAt(request.getUpdateAt())
            .build();
    }
}
