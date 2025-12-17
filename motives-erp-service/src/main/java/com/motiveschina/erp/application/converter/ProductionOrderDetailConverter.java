package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionOrderDetailDto;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemRepository;
import com.motiveschina.erp.domain.production.ProductionOrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionOrderDetailConverter {

    private final SalesOrderItemRepository salesOrderItemRepository;

    public ProductionOrderDetailDto toDto(ProductionOrderDetail detail) {
        if (detail == null) {
            return null;
        }

        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        Optional<SalesOrderItem> salesOrderItemOpt = Optional.empty();
        if (detail.getSalesOrderItemId() != null) {
            salesOrderItemOpt = salesOrderItemRepository.findById(detail.getSalesOrderItemId());
        }

        return ProductionOrderDetailDto.builder()
            .id(detail.getId())
            .version(detail.getVersion())
            .productionRequirementId(detail.getProductionRequirementId())
            .salesOrderId(detail.getSalesOrderId())
            .salesOrderItemId(detail.getSalesOrderItemId())
            .salesOrderItem(salesOrderItemOpt.map(salesOrderConverter::toItemVo).orElse(null))
            .quantity(detail.getQuantity() != null ? BigDecimal.valueOf(detail.getQuantity()) : null)
            .productionOrderItemId(detail.getProductionOrderItem() != null ? detail.getProductionOrderItem().getId() : null)
            .build();
    }
}
