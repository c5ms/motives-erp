package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import org.springframework.stereotype.Component;

@Component
public class DeliveryBookingConverter {

    public DeliveryBookingDto toDto(DeliveryBooking booking) {
        if (booking == null) return null;
        var dto = BeanUtil.copyProperties(booking, DeliveryBookingDto.class);
        if (booking.getBuyer() != null) {
            dto.setBuyerId(booking.getBuyer().getId());
            dto.setBuyer(BeanUtil.copyProperties(booking.getBuyer(), CompanyVo.class));
        }
        if (booking.getSellers() != null) {
            dto.setSellerId(booking.getSellers().getId());
            dto.setSeller(BeanUtil.copyProperties(booking.getSellers(), CompanyVo.class));
        }
        return dto;
    }

}
