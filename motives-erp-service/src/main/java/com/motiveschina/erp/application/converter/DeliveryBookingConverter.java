package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeliveryBookingConverter {

    private final ModelMapper modelMapper;


    public DeliveryBookingDto toDto(DeliveryBooking booking) {
        if (booking == null) return null;
        return new DeliveryBookingDto()
            .setId(booking.getId())
            .setVersion(booking.getVersion())
            .setNo(booking.getNo())
            .setCustomerId(booking.getCustomer() != null ? booking.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(booking.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setGoodType(booking.getGoodType())
            .setFeeAllocationMethod(booking.getFeeAllocationMethod())
            .setForwarderId(booking.getForwarder() != null ? booking.getForwarder().getId() : null)
            .setForwarderVo(Optional.ofNullable(booking.getForwarder()).map(f -> modelMapper.map(f, ForwarderVo.class)).orElse(null))
            .setRemark(booking.getRemark())
            .setTotalPlanQuantity(booking.getTotalPlanQuantity())
            .setTotalStockedQuantity(booking.getTotalStockedQuantity())
            .setTotalGrossWeight(booking.getTotalGrossWeight())
            .setTotalNetWeight(booking.getTotalNetWeight())
            .setTotalCarton(booking.getTotalCarton())
            .setTotalContainerQuantity(booking.getTotalContainerQuantity())
            .setTotalVolume(booking.getTotalVolume())
            .setTotalValue(booking.getTotalValue())
            .setInvoiceNos(booking.getInvoiceNos())
            .setStatus(booking.getStatus())
            .setBookedAt(booking.getBookedAt())
            .setBookingNo(booking.getBookingNo())
            .setBookingRemark(booking.getBookingRemark())
            .setCargoReadyAt(booking.getCargoReadyAt())
            .setCargoReadyRemark(booking.getCargoReadyRemark())
            .setShippedAt(booking.getShippedAt())
            .setShippedRemark(booking.getShippedRemark())
            .setDeliveredAt(booking.getDeliveredAt())
            .setDeliveredRemark(booking.getDeliveredRemark())
            .setFees(toFeeDtos(booking.getFees()))
            .setCreateAt(booking.getCreateAt())
            .setUpdateAt(booking.getUpdateAt());
    }

    private List<DeliveryBookingFeeDto> toFeeDtos(List<DeliveryBookingFee> fees) {
        if (fees == null || fees.isEmpty()) return Collections.emptyList();
        return fees.stream().map(this::toFeeDto).toList();
    }

    private DeliveryBookingFeeDto toFeeDto(DeliveryBookingFee fee) {
        if (fee == null) return null;
        return new DeliveryBookingFeeDto()
            .setId(fee.getId())
            .setVersion(fee.getVersion())
            .setDeliveryBookingId(fee.getDeliveryBooking() != null ? fee.getDeliveryBooking().getId() : null)
            .setForwarderId(fee.getForwarder() != null ? fee.getForwarder().getId() : null)
            .setForwarderVo(Optional.ofNullable(fee.getForwarder()).map(f -> modelMapper.map(f, ForwarderVo.class)).orElse(null))
            .setFeeType(fee.getFeeType())
            .setCurrency(fee.getCurrency())
            .setExpectedAmount(fee.getExpectedAmount())
            .setActualAmount(fee.getActualAmount())
            .setRemark(fee.getRemark());
    }
}
