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
import java.util.stream.Collectors;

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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);

        return BulkShipmentDto.builder()
            .id(shipment.getId())
            .version(shipment.getVersion())
            .no(shipment.getNo())
            .shipmentDate(shipment.getShipmentDate())
            .bulkOrderId(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null)
            .bulkOrder(bulkOrderConverter.toVo(shipment.getBulkOrder() != null ? shipment.getBulkOrder().getId() : null).orElse(null))
            .factoryId(shipment.getFactory() != null ? shipment.getFactory().getId() : null)
            .factory(factoryConverter.toVo(shipment.getFactory() != null ? shipment.getFactory().getId() : null).orElse(null))
            .unitPrice(shipment.getUnitPrice())
            .totalQuantity(shipment.getTotalQuantity())
            .totalAmount(shipment.getTotalAmount())
            .currency(shipment.getCurrency())
            .remark(shipment.getRemark())
            .items(toItemDtos(shipment.getItems()))
            .createAt(shipment.getCreateAt())
            .updateAt(shipment.getUpdateAt())
            .build();
    }

    private List<BulkShipmentItemDto> toItemDtos(List<BulkShipmentItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public BulkShipmentItemDto toItemDto(BulkShipmentItem item) {
        if (item == null) {
            return null;
        }
        return BulkShipmentItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .size(item.getSize())
            .quantity(item.getQuantity())
            .remark(item.getRemark())
            .build();
    }
}