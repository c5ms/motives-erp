package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeliveryRequestConverter {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;


    public DeliveryRequestDto toDto(DeliveryRequest request) {
        if (request == null) return null;
        var bulks = bulkShipmentRepository.findByDeliveryRequestId(request.getId());
        Long firstBulkShipmentId = null;
        String bulkShipmentNo = null;
        for (BulkShipment s : bulks) {
            firstBulkShipmentId = s.getId();
            bulkShipmentNo = s.getInvoiceNo();
            break;
        }
        String invoiceNo;
        if (request.getGoodType() == com.motiveschina.erp.domain.delivery.core.DeliveryGoodType.MATERIAL) {
            invoiceNo = request.getInvoiceNo();
        } else {
            var invoiceNos = request.getInvoiceNos();
            invoiceNo = (invoiceNos != null && !invoiceNos.isEmpty())
                ? String.join("/", invoiceNos) : null;
        }
        var deliveryBookingId = request.getDeliveryBookingId();
        var dto = BeanUtil.copyProperties(request, DeliveryRequestDto.class);
        dto.setDeliveryType(request.getGoodType());
        dto.setTradeMode(request.getTradeMode());
        dto.setCustomerVo(Optional.ofNullable(request.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setNo(request.getNo() != null ? request.getNo().toString() : null);
        dto.setBulkShipmentId(firstBulkShipmentId);
        dto.setBulkShipmentNo(bulkShipmentNo);
        dto.setInvoiceNo(invoiceNo);
        dto.setDeliveryOrderId(deliveryBookingId);
        dto.setDeliveryBookingVo(Optional.ofNullable(deliveryBookingId).flatMap(deliveryBookingRepository::findById).map(b -> BeanUtil.copyProperties(b, DeliveryBookingVo.class)).orElse(null));
        return dto;
    }
}
