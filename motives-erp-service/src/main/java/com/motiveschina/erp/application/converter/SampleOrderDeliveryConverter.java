package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleOrderDeliveryDto;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import org.springframework.stereotype.Component;

@Component
public class SampleOrderDeliveryConverter {

    public SampleOrderDeliveryDto toDto(SampleOrderDelivery delivery) {
        if (delivery == null) return null;
        var dto = BeanUtil.copyProperties(delivery, SampleOrderDeliveryDto.class);
        dto.setSampleOrderId(delivery.getSampleOrder() != null ? delivery.getSampleOrder().getId() : null);
        return dto;
    }

}
