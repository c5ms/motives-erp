package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeliveryBookingConverter {

    private final DeliveryBookingRepository deliveryBookingRepository;

    public Optional<DeliveryBookingDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return deliveryBookingRepository.findById(id).map(this::toDto);
    }

    public DeliveryBookingVo toVo(DeliveryBooking booking) {
        if (booking == null) return null;
        return DeliveryBookingVo.builder()
            .id(booking.getId())
            .no(booking.getNo())
            .status(booking.getStatus() != null ? booking.getStatus().name() : null)
            .build();
    }

    public Optional<DeliveryBookingVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return deliveryBookingRepository.findById(id).map(this::toVo);
    }

    public DeliveryBookingDto toDto(DeliveryBooking booking) {
        if (booking == null) return null;
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var forwarderConverter = SpringUtil.getBean(ForwarderConverter.class);
        var forwarderVo = booking.getForwarder() != null
            ? forwarderConverter.toVo(booking.getForwarder().getId()).orElse(null)
            : null;
        return DeliveryBookingDto.builder()
            .id(booking.getId())
            .version(booking.getVersion())
            .no(booking.getNo())
            .customerId(booking.getCustomer() != null ? booking.getCustomer().getId() : null)
            .customer(booking.getCustomer() != null ? customerConverter.toVo(booking.getCustomer().getId()).orElse(null) : null)
            .goodType(booking.getGoodType())
            .feeAllocationMethod(booking.getFeeAllocationMethod())
            .forwarderId(booking.getForwarder() != null ? booking.getForwarder().getId() : null)
            .forwarderVo(forwarderVo)
            .remark(booking.getRemark())
            .totalQuantity(booking.getTotalQuantity())
            .totalGrossWeight(booking.getTotalGrossWeight())
            .totalNetWeight(booking.getTotalNetWeight())
            .totalCarton(booking.getTotalCarton())
            .totalContainerQuantity(booking.getTotalContainerQuantity())
            .totalVolume(booking.getTotalVolume())
            .totalValue(booking.getTotalValue())
            .invoiceNos(booking.getInvoiceNos())
            .status(booking.getStatus())
            .bookedAt(booking.getBookedAt())
            .bookingNo(booking.getBookingNo())
            .bookingRemark(booking.getBookingRemark())
            .cargoReadyAt(booking.getCargoReadyAt())
            .cargoReadyRemark(booking.getCargoReadyRemark())
            .shippedAt(booking.getShippedAt())
            .shippedRemark(booking.getShippedRemark())
            .deliveredAt(booking.getDeliveredAt())
            .deliveredRemark(booking.getDeliveredRemark())
            .fees(toFeeDtos(booking.getFees()))
            .createAt(booking.getCreateAt())
            .updateAt(booking.getUpdateAt())
            .build();
    }

    private List<DeliveryBookingFeeDto> toFeeDtos(List<DeliveryBookingFee> fees) {
        if (fees == null || fees.isEmpty()) return Collections.emptyList();
        return fees.stream().map(this::toFeeDto).toList();
    }

    private DeliveryBookingFeeDto toFeeDto(DeliveryBookingFee fee) {
        if (fee == null) return null;
        return DeliveryBookingFeeDto.builder()
            .id(fee.getId())
            .version(fee.getVersion())
            .deliveryBookingId(fee.getDeliveryBooking() != null ? fee.getDeliveryBooking().getId() : null)
            .feeType(fee.getFeeType())
            .expectedAmount(fee.getExpectedAmount())
            .actualAmount(fee.getActualAmount())
            .remark(fee.getRemark())
            .build();
    }
}
