package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.SalesOrderExecution;
import com.motiveschina.erp.domain.order.SalesOrderExecutionRepository;
import com.motiveschina.erp.domain.order.SalesOrderMaterial;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderExecutionConverter {

    private final SalesOrderExecutionRepository salesOrderExecutionRepository;

    public Optional<SalesOrderExecutionDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderExecutionRepository.findById(id).map(this::toDto);
    }

    public SalesOrderExecutionDto toDto(SalesOrderExecution execution) {
        if (execution == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var salesOrderMaterialConverter = SpringUtil.getBean(SalesOrderMaterialConverter.class);

        return SalesOrderExecutionDto.builder()
            .id(execution.getId())
            .version(execution.getVersion())
            .no(execution.getNo())
            .customerId(execution.getCustomerId())
            .customer(customerConverter.toVo(execution.getCustomerId()).orElse(null))
            .styleNo(execution.getStyleNo())
            .name(execution.getName())
            .status(execution.getStatus())
            .mrpStatus(execution.getMrpStatus())
            .budgetStatus(execution.getBudgetStatus())
            .remark(execution.getRemark())
            .sizes(execution.getSizes())
            .colors(execution.getColors())
            .customerOrderNos(execution.getCustomerOrderNos())
            .materialDemandCount(execution.getMaterials().size())
            .materialCompletedCount((int) execution.getMaterials().stream().filter(SalesOrderMaterial::isCompleted).count())
            .fabrics(
                execution.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.FABRIC)
                    .map(salesOrderMaterialConverter::toDto)
                    .toList()
            )
            .accessories(
                execution.getMaterials().stream()
                    .filter(material -> material.getCategory() == MaterialCategory.ACCESSORY)
                    .map(salesOrderMaterialConverter::toDto)
                    .toList()
            )
            .createAt(execution.getCreateAt())
            .updateAt(execution.getUpdateAt())
            .build();
    }
}

