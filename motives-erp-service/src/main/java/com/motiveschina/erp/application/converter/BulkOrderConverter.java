package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.BulkBomVo;
import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.BulkQuotationItemVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItemRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkOrderConverter {

    private final ModelMapper modelMapper;

    private final BulkBomRepository bulkBomRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkQuotationItemRepository bulkQuotationItemRepository;

    public BulkOrderDto toDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) {
            return null;
        }

        return modelMapper.map(bulkOrder, BulkOrderDto.class)
            .setQuotationItem(Optional.ofNullable(bulkOrder.getQuotationItemId())
                .flatMap(bulkQuotationItemRepository::findById).map((element) -> modelMapper.map(element, BulkQuotationItemVo.class))
                .orElse(null))
            .setBom(Optional.ofNullable(bulkOrder.getBomId())
                .flatMap(bulkBomRepository::findById).map((element) -> modelMapper.map(element, BulkBomVo.class))
                .orElse(null))
            .setBudget(Optional.ofNullable(bulkOrder.getBudgetId())
                .flatMap(bulkBudgetRepository::findById).map((element) -> modelMapper.map(element, BulkBudgetVo.class))
                .orElse(null))
            ;
    }

    public BulkOrderDto.BulkOrderItemDto toDto(BulkOrderItem item) {
        if (item == null) {
            return null;
        }
        return modelMapper.map(item, BulkOrderDto.BulkOrderItemDto.class);
    }

    public Optional<BulkOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkOrderRepository.findById(id).map(this::toVo);
    }

    public BulkOrderVo toVo(BulkOrder bulkOrder) {
        if (bulkOrder == null) {
            return null;
        }
        return modelMapper.map(bulkOrder, BulkOrderVo.class);
    }

}

