package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkShipmentConverter {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;

    public Optional<BulkShipmentDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkShipmentRepository.findById(id).map(this::toDto);
    }

    public BulkShipmentDto toDto(BulkShipment shipment) {
        if (shipment == null) {
            return null;
        }
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);

        return BulkShipmentDto.builder()
            .id(shipment.getId())
            .version(shipment.getVersion())
            .no(shipment.getNo())
            .customerId(shipment.getCustomer() != null ? shipment.getCustomer().getId() : null)
            .customer(customerConverter.toVo(shipment.getCustomer() != null ? shipment.getCustomer().getId() : null).orElse(null))
            .bulkOrderId(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null)
            .bulkOrder(bulkOrderConverter.toVo(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null).orElse(null))
            .factoryId(shipment.getFactory() != null ? shipment.getFactory().getId() : null)
            .factory(factoryConverter.toVo(shipment.getFactory() != null ? shipment.getFactory().getId() : null).orElse(null))
            .invoiceNo(shipment.getInvoiceNo())
            .shipDate(shipment.getShipDate())
            .paymentMethod(shipment.getPaymentMethod())
            .transportType(shipment.getTransportType())
            .incoterms(shipment.getIncoterms())
            .productionScheduleId(shipment.getProductionScheduleId())
            .deliveryRequestId(shipment.getDeliveryRequestId())
            .deliveryRequest(deliveryRequestConverter.toVo(shipment.getDeliveryRequestId()).orElse(null))
            .deliveryOrderId(shipment.getDeliveryBookingId())
            .productionSchedule(productionScheduleConverter.toVo(shipment.getProductionScheduleId()).orElse(null))
            .quantity(shipment.getQuantity())
            .grossWeight(shipment.getGrossWeight())
            .netWeight(shipment.getNetWeight())
            .totalGrossWeight(shipment.getTotalGrossWeight())
            .totalNetWeight(shipment.getTotalNetWeight())
            .totalVolume(shipment.getTotalVolume())
            .hangingMethod(shipment.getHangingMethod())
            .cartonType(shipment.getCartonType())
            .cartonQuantity(shipment.getCartonQuantity())
            .totalAmount(shipment.getTotalAmount())
            .packing(shipment.getPacking())
            .remark(shipment.getRemark())
            .status(shipment.getStatus())
            .isFinal(shipment.isFinal())
            .createAt(shipment.getCreateAt())
            .updateAt(shipment.getUpdateAt())
            .build();
    }
}
