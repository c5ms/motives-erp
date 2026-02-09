package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionStockOrderDto;
import com.motiveschina.erp.application.model.dto.ProductionStockOrderRemainderDto;
import com.motiveschina.erp.application.model.dto.ProductionStockOrderItemDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.material.ProductionStockOrder;
import com.motiveschina.erp.domain.production.material.ProductionStockOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionStockOrderConverter {

    private final ProductionStockOrderRepository productionStockOrderRepository;

    public Optional<ProductionStockOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionStockOrderRepository.findById(id).map(this::toDto);
    }

    public ProductionStockOrderDto toDto(ProductionStockOrder order) {
        if (order == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var scheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkShipmentRepository = SpringUtil.getBean(BulkShipmentRepository.class);
        var remainderDtos = order.getRemainders() == null ? Collections.<ProductionStockOrderRemainderDto>emptyList()
            : order.getRemainders().stream().map(r -> ProductionStockOrderRemainderDto.builder()
            .id(r.getId())
            .version(r.getVersion())
            .productionScheduleId(r.getProductionSchedule() != null ? r.getProductionSchedule().getId() : null)
            .productionSchedule(scheduleConverter.toVo(r.getProductionSchedule() != null ? r.getProductionSchedule().getId() : null).orElse(null))
            .bulkOrderId(r.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(r.getBulkOrderId()).orElse(null))
            .shipmentQty(r.getShipmentQty())
            .build()
        ).toList();

        List<ProductionStockOrderItemDto> itemDtos = order.getItems() == null ? Collections.emptyList()
            : order.getItems().stream().map(item -> ProductionStockOrderItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .inventoryId(item.getInventoryId())
            .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
            .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
            .receiveQty(item.getReceiveQty())
            .consumeQty(item.getConsumeQty())
            .remainQty(item.getRemainQty())
            .actualBaseUnitQty(item.getActualBaseUnitQty())
            .actualPurchaseUnitQty(item.getActualPurchaseUnitQty())
            .businessDescription(item.getBusinessDescription())
            .factoryDescription(item.getFactoryDescription())
            .build()
        ).toList();

        // 获取关联的大货出运单号
        String bulkShipmentNo = null;
        if (order.getBulkShipmentId() != null) {
            bulkShipmentNo = bulkShipmentRepository.findById(order.getBulkShipmentId())
                .map(s -> s.getNo() != null ? s.getNo().toString() : null)
                .orElse(null);
        }

        return ProductionStockOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .factoryId(order.getFactory() != null ? order.getFactory().getId() : null)
            .factory(factoryConverter.toVo(order.getFactory() != null ? order.getFactory().getId() : null).orElse(null))
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .styleNo(order.getStyleNo())
            .remark(order.getRemark())
            .status(order.getStatus())
            .remainders(remainderDtos)
            .items(itemDtos)
            .bulkShipmentId(order.getBulkShipmentId())
            .bulkShipmentNo(bulkShipmentNo)
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }
}

