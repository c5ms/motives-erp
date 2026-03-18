package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeliveryBookingConverter {

    private final ModelMapper modelMapper;


    public DeliveryBookingDto toDto(DeliveryBooking booking) {
        if (booking == null) return null;
        var dto = modelMapper.map(booking, DeliveryBookingDto.class);
        if (booking.getBuyer() != null) {
            dto.setBuyerId(booking.getBuyer().getId());
            dto.setBuyer(modelMapper.map(booking.getBuyer(), CompanyVo.class));
        }
        if (booking.getSellers() != null) {
            dto.setSellerId(booking.getSellers().getId());
            dto.setSeller(modelMapper.map(booking.getSellers(), CompanyVo.class));
        }
        return dto;
    }

}
