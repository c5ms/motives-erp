package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionRequestDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionRequestConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final ModelMapper modelMapper;

    public ProductionRequestDto toDto(ProductionRequest plan) {
        if (plan == null) return null;
        var qty = plan.getQuantity();
        return modelMapper.map(plan, ProductionRequestDto.class)
            .setBulkOrder(Optional.ofNullable(plan.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setDemand(qty != null ? qty.getDemand() : null)
            .setScheduled(qty != null ? qty.getScheduled() : null)
            .setProduced(qty != null ? qty.getProduced() : null)
            .setStyleId(plan.getStyle() != null ? plan.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(plan.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
    }
}
