package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetItemConverter {

    public BulkBudgetItemDto toDto(BulkBudgetItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);

        return BulkBudgetItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .budgetId(item.getBudget().getId())
            .bulkOrderId(item.getBulkOrder().getId())
            .bulkOrder(bulkOrderConverter.toDto(item.getBulkOrder()))
            .processingFee(item.getProcessingFee())
            .shippingFee(item.getShippingFee())
            .managementFee(item.getManagementFee())
            .otherFee(item.getOtherFee())
            .totalFee(item.getTotalFee())
            .unitPrice(item.getUnitPrice())
            .gp(item.getGp())
            .fabricFee(item.getFabricFee())
            .accessoryFee(item.getAccessoryFee())
            .fobCost(item.getFobCost())
            .commission(item.getCommission())
            .tax(item.getTax())
            .unitProfit(item.getUnitProfit())
            .build();
    }
}
