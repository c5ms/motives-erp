package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.domain.order.SalesOrderExecution;
import com.motiveschina.erp.domain.order.SalesOrderExecutionRepository;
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

        var customerVo = execution.getCustomerId() != null
            ? SpringUtil.getBean(CustomerConverter.class).toVo(execution.getCustomerId()).orElse(null)
            : null;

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
            .build();
    }
}

