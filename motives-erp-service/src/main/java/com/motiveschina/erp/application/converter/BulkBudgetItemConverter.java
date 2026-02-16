package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.BulkBomVo;
import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.application.model.vo.BulkQuotationItemVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItemRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetItemConverter {

    private final BulkBomRepository bulkBomRepository;
    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkQuotationItemRepository bulkQuotationItemRepository;
    private final ModelMapper modelMapper;

    public BulkBudgetItemDto toDto(BulkBudgetItem item) {
        if (item == null) return null;
        var budget = item.getBudget();
        var bulkOrder = item.getBulkOrder();
        return modelMapper.map(item, BulkBudgetItemDto.class)
            .setBudgetId(budget != null ? budget.getId() : null)
            .setBulkOrderId(bulkOrder != null ? bulkOrder.getId() : null)
            .setBulkOrder(toBulkOrderDto(bulkOrder));
    }

    private BulkOrderDto toBulkOrderDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        return modelMapper.map(bulkOrder, BulkOrderDto.class)
            .setQuotationItem(Optional.ofNullable(bulkOrder.getQuotationItemId()).flatMap(bulkQuotationItemRepository::findById).map(e -> modelMapper.map(e, BulkQuotationItemVo.class)).orElse(null))
            .setBom(Optional.ofNullable(bulkOrder.getBomId()).flatMap(bulkBomRepository::findById).map(e -> modelMapper.map(e, BulkBomVo.class)).orElse(null))
            .setBudget(Optional.ofNullable(bulkOrder.getBudgetId()).flatMap(bulkBudgetRepository::findById).map(e -> modelMapper.map(e, BulkBudgetVo.class)).orElse(null));
    }
}
