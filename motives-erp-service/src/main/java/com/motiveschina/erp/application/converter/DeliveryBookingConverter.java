package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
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
    private final CustomerRepository customerRepository;
    private final ForwarderRepository forwarderRepository;
    private final ModelMapper modelMapper;

    public DeliveryBookingVo toVo(DeliveryBooking booking) {
        if (booking == null) return null;
        return DeliveryBookingVo.builder()
            .id(booking.getId())
            .no(booking.getNo())
            .status(booking.getStatus())
            .currency(booking.getCurrency())
            .totalAmount(booking.getTotalAmount())
            .remark(booking.getRemark())
            .totalQuantity(booking.getTotalQuantity())
            .bookedAt(booking.getBookedAt())
            .build();
    }

    public Optional<DeliveryBookingVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return deliveryBookingRepository.findById(id).map(this::toVo);
    }

    public DeliveryBookingDto toDto(DeliveryBooking booking) {
        if (booking == null) return null;
        var customerId = booking.getCustomer() != null ? booking.getCustomer().getId() : null;
        var forwarderId = booking.getForwarder() != null ? booking.getForwarder().getId() : null;
        return new DeliveryBookingDto()
            .setId(booking.getId())
            .setVersion(booking.getVersion())
            .setNo(booking.getNo())
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setGoodType(booking.getGoodType())
            .setFeeAllocationMethod(booking.getFeeAllocationMethod())
            .setForwarderId(forwarderId)
            .setForwarderVo(Optional.ofNullable(forwarderId).flatMap(forwarderRepository::findById).map(f -> modelMapper.map(f, ForwarderVo.class)).orElse(null))
            .setRemark(booking.getRemark())
            .setTotalQuantity(booking.getTotalQuantity())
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
            .setFeeType(fee.getFeeType())
            .setExpectedAmount(fee.getExpectedAmount())
            .setActualAmount(fee.getActualAmount())
            .setRemark(fee.getRemark());
    }
}
