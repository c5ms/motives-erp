package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleOrderChargeDto;
import com.motiveschina.erp.application.model.dto.SampleOrderDto;
import com.motiveschina.erp.application.model.dto.SampleOrderItemDto;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrderCharge;
import com.motiveschina.erp.domain.develop.order.SampleOrderItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SampleOrderConverter {

    private final ModelMapper modelMapper;

    public SampleOrderDto toDto(SampleOrder order) {
        if (order == null) return null;
        var dto = modelMapper.map(order, SampleOrderDto.class);
        dto.setIsAllBomReady(order.isAllBomReady());
        return dto;
    }

    public SampleOrderItemDto toDto(SampleOrderItem item) {
        return item == null ? null : modelMapper.map(item, SampleOrderItemDto.class);
    }

    public SampleOrderChargeDto toDto(SampleOrderCharge charge) {
        return charge == null ? null : modelMapper.map(charge, SampleOrderChargeDto.class);
    }
}
