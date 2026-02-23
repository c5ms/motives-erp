package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleOrderDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SampleOrderItemVo;
import com.motiveschina.erp.application.model.vo.SampleOrderVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrderCharge;
import com.motiveschina.erp.domain.develop.order.SampleOrderItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class SampleOrderConverter {

    private final ModelMapper modelMapper;

    public SampleOrderDto toDto(SampleOrder order) {
        if (order == null) return null;
        return modelMapper.map(order, SampleOrderDto.class);
    }

    public SampleOrderVo toVo(SampleOrder order) {
        if (order == null) return null;
        var vo = modelMapper.map(order, SampleOrderVo.class);
        if (order.getCustomer() != null) vo.setCustomer(modelMapper.map(order.getCustomer(), CustomerVo.class));
        if (order.getStyle() != null) vo.setStyle(modelMapper.map(order.getStyle(), StyleVo.class));
        if (order.getItems() != null) vo.setItems(order.getItems().stream().map(this::toItemVo).toList());
        return vo;
    }

    public SampleOrderItemVo toItemVo(SampleOrderItem item) {
        return item == null ? null : modelMapper.map(item, SampleOrderItemVo.class);
    }

    public SampleOrderDto.SampleOrderItemDto toDto(SampleOrderItem item) {
        return item == null ? null : modelMapper.map(item, SampleOrderDto.SampleOrderItemDto.class);
    }

    public SampleOrderDto.SampleOrderChargeDto toDto(SampleOrderCharge charge) {
        return charge == null ? null : modelMapper.map(charge, SampleOrderDto.SampleOrderChargeDto.class);
    }
}
