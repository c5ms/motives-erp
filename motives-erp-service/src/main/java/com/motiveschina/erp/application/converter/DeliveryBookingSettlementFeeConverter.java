package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementFeeDto;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementFee;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DeliveryBookingSettlementFeeConverter {

    public DeliveryBookingSettlementFeeDto toDto(DeliveryBookingSettlementFee fee) {
        if (fee == null) return null;
        
        var dto = BeanUtil.copyProperties(fee, DeliveryBookingSettlementFeeDto.class,
            DeliveryBookingSettlementFee.Fields.deliveryBookingFee);

        dto.setDeliveryBookingFeeId(Optional.ofNullable(fee.getDeliveryBookingFee())
            .map(DomainRoot::getId).orElse(null));

        var bookingFee = fee.getDeliveryBookingFee();
        dto.setCurrency(bookingFee != null ? bookingFee.getCurrency()
            : Optional.ofNullable(fee.getSettlement()).map(DeliveryBookingSettlement::getCurrency).orElse(null));
        dto.setBookingFeeSettled(bookingFee != null
            ? Boolean.TRUE.equals(bookingFee.getIsSettled())
            : false);
        dto.setSettlementPaid(Boolean.TRUE.equals(Optional.ofNullable(fee.getSettlement())
            .map(DeliveryBookingSettlement::getIsPaid).orElse(false)));

        return dto;
    }

    public DeliveryBookingSettlementFee toEntity(DeliveryBookingSettlementFeeDto dto) {
        if (dto == null) return null;
        return BeanUtil.copyProperties(dto, DeliveryBookingSettlementFee.class,
            DeliveryBookingSettlementFee.Fields.settlement,
            DeliveryBookingSettlementFee.Fields.deliveryBookingFee);
    }
}