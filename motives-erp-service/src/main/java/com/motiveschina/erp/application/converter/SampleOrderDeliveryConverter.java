package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SampleOrderDeliveryDto;
import com.motiveschina.erp.application.model.vo.SampleOrderDeliveryVo;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class SampleOrderDeliveryConverter {

    private final ModelMapper modelMapper;

    public SampleOrderDeliveryDto toDto(SampleOrderDelivery delivery) {
        if (delivery == null) return null;
        var dto = modelMapper.map(delivery, SampleOrderDeliveryDto.class);
        dto.setSampleOrderId(delivery.getSampleOrder() != null ? delivery.getSampleOrder().getId() : null);
        return dto;
    }

    public SampleOrderDeliveryVo toVo(SampleOrderDelivery delivery) {
        if (delivery == null) return null;
        return modelMapper.map(delivery, SampleOrderDeliveryVo.class);
    }
}
