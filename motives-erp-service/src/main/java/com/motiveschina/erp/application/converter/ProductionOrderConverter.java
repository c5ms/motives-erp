package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.domain.production.ProductionOrder;
import com.motiveschina.erp.domain.production.ProductionOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionOrderConverter {

    private final ProductionOrderRepository productionOrderRepository;

    public Optional<ProductionOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionOrderRepository.findById(id).map(this::toDto);
    }

    public ProductionOrderDto toDto(ProductionOrder order) {
        if (order == null) {
            return null;
        }

        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var itemConverter = SpringUtil.getBean(ProductionOrderItemConverter.class);

        return ProductionOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .factoryId(order.getFactory() != null ? order.getFactory().getId() : null)
            .factory(factoryConverter.toVo(order.getFactory() != null ? order.getFactory().getId() : null).orElse(null))
            .productionMode(order.getProductionMode())
            .type(order.getType())
            .deliveryDate(order.getDeliveryDate())
            .remark(order.getRemark())
            .unitPrice(order.getFee() != null ? order.getFee().getUnitPrice() : null)
            .totalAmount(order.getFee() != null ? order.getFee().getTotalAmount() : null)
            .status(order.getStatus())
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .items(order.getItems() != null ? order.getItems().stream().map(itemConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }
}
