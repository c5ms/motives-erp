package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.SalesOrderExecution;
import com.motiveschina.erp.domain.order.SalesOrderExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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

        // todo 删除这些开发用的临时数据
        execution.setSizes(List.of("s", "m", "l", "xl", "xxl"));
        execution.setColors(List.of("红", "蓝", "绿"));

        return SalesOrderExecutionDto.builder()
            .id(execution.getId())
            .version(execution.getVersion())
            .customerId(execution.getCustomerId())
            .customer(customerConverter.toVo(execution.getCustomerId()).orElse(null))
            .styleNo(execution.getStyleNo())
            .name(execution.getName())
            .status(execution.getStatus())
            .remark(execution.getRemark())
            .sizes(execution.getSizes())
            .colors(execution.getColors())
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
            .build();
    }
}

