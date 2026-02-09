package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkShipmentConverter {

    private final BulkShipmentRepository bulkShipmentRepository;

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
        var scheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);

        List<BulkShipmentItemDto> itemDtos = shipment.getItems() == null ? Collections.emptyList()
            : shipment.getItems().stream().map(item -> toItemDto(item, bulkOrderConverter, factoryConverter, scheduleConverter)).toList();

        return BulkShipmentDto.builder()
            .id(shipment.getId())
            .version(shipment.getVersion())
            .no(shipment.getNo())
            .customerId(shipment.getCustomer() != null ? shipment.getCustomer().getId() : null)
            .customer(customerConverter.toVo(shipment.getCustomer() != null ? shipment.getCustomer().getId() : null).orElse(null))
            .invoiceNo(shipment.getInvoiceNo())
            .productNames(shipment.getProductNames())
            .styleNos(shipment.getStyleNos())
            .quantity(shipment.getQuantity())
            .grossWeight(shipment.getGrossWeight())
            .netWeight(shipment.getNetWeight())
            .actualShipDate(shipment.getActualShipDate())
            .paymentMethod(shipment.getPaymentMethod())
            .transportType(shipment.getTransportType())
            .incoterms(shipment.getIncoterms())
            .totalAmount(shipment.getTotalAmount())
            .currency(shipment.getCurrency())
            .remark(shipment.getRemark())
            .status(shipment.getStatus())
            .deliveryStatus(shipment.getDeliveryStatus())
            .materialRemainStatus(shipment.getMaterialRemainStatus())
            .items(itemDtos)
            .createAt(shipment.getCreateAt())
            .updateAt(shipment.getUpdateAt())
            .build();
    }

    private BulkShipmentItemDto toItemDto(BulkShipmentItem item,
                                          BulkOrderConverter bulkOrderConverter,
                                          FactoryConverter factoryConverter,
                                          ProductionScheduleConverter scheduleConverter) {
        if (item == null) {
            return null;
        }
        return BulkShipmentItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .bulkShipmentId(item.getBulkShipment() != null ? item.getBulkShipment().getId() : null)
            .productionScheduleId(item.getProductionScheduleId())
            .productionSchedule(scheduleConverter.toVo(item.getProductionScheduleId()).orElse(null))
            .bulkOrderId(item.getBulkOrder() != null ? item.getBulkOrder().getId() : null)
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrder() != null ? item.getBulkOrder().getId() : null).orElse(null))
            .factoryId(item.getFactory() != null ? item.getFactory().getId() : null)
            .factory(factoryConverter.toVo(item.getFactory() != null ? item.getFactory().getId() : null).orElse(null))
            .customerShipDate(item.getCustomerShipDate())
            .quantity(item.getQuantity())
            .grossWeight(item.getGrossWeight())
            .netWeight(item.getNetWeight())
            .packingPacking(item.getPackingPacking())
            .remark(item.getRemark())
            .build();
    }
}
