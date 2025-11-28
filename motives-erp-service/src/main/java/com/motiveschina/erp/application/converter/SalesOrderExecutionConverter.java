package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.SalesOrderExecution;
import com.motiveschina.erp.domain.order.SalesOrderExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderExecutionConverter {

    private final SalesOrderExecutionRepository salesOrderExecutionRepository;
    private final SalesOrderMaterialConverter salesOrderMaterialConverter;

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

        var customerVo = execution.getCustomerId() != null
            ? SpringUtil.getBean(CustomerConverter.class).toVo(execution.getCustomerId()).orElse(null)
            : null;

        List<com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto> fabrics = null;
        List<com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto> accessories = null;
        if (CollectionUtils.isNotEmpty(execution.getMaterials())) {
            var materialDtos = execution.getMaterials().stream()
                .map(salesOrderMaterialConverter::toDto)
                .collect(Collectors.toList());
            
            fabrics = materialDtos.stream()
                .filter(m -> m.getCategory() == MaterialCategory.FABRIC)
                .collect(Collectors.toList());
            
            accessories = materialDtos.stream()
                .filter(m -> m.getCategory() == MaterialCategory.ACCESSORY)
                .collect(Collectors.toList());
        }

        return SalesOrderExecutionDto.builder()
            .id(execution.getId())
            .version(execution.getVersion())
            .customerId(execution.getCustomerId())
            .customer(customerVo)
            .styleNo(execution.getStyleNo())
            .name(execution.getName())
            .status(execution.getStatus())
            .remark(execution.getRemark())
            .sizes(execution.getSizes())
            .colors(execution.getColors())
            .fabrics(fabrics)
            .accessories(accessories)
            .build();
    }
}

