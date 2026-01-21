package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetConverter {

    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkBudgetItemRepository bulkBudgetItemRepository;

    public Optional<BulkBudgetDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkBudgetRepository.findById(id).map(budget -> toDto(budget, true));
    }

    public BulkBudgetDto toDto(BulkBudget budget) {
        return toDto(budget, true);
    }

    public BulkBudgetDto toSimpleDto(BulkBudget budget) {
        return toDto(budget, false);
    }

    public BulkBudgetDto toDto(BulkBudget budget, boolean withDetail) {
        if (budget == null) {
            return null;
        }

        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkBudgetMaterialConverter = SpringUtil.getBean(BulkBudgetMaterialConverter.class);

        var dto = BulkBudgetDto.builder()
            .id(budget.getId())
            .version(budget.getVersion())
            .no(budget.getNo())
            .customerId(budget.getCustomer().getId())
            .customer(customerConverter.toVo(budget.getCustomer()))
            .styleNo(budget.getStyleNo())
            .status(budget.getStatus())
            .remark(budget.getRemark())
            .fabricFee(budget.getFabricFee())
            .accessoryFee(budget.getAccessoryFee())
            .exchangeRate(budget.getExchangeRate())
            .taxRate(budget.getTaxRate())
            .createAt(budget.getCreateAt())
            .updateAt(budget.getUpdateAt())
            .build();

        if (withDetail) {
            var bulkBudgetItemConverter = SpringUtil.getBean(BulkBudgetItemConverter.class);
            dto.setMaterials(
                budget.getMaterials().stream()
                    .map(bulkBudgetMaterialConverter::toDto)
                    .toList()
            );
            dto.setItems(
                bulkBudgetItemRepository.findByBudgetId(budget.getId()).stream()
                    .map(bulkBudgetItemConverter::toDto)
                    .toList()
            );
        }

        return dto;
    }
}

