package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DeliveryBookingConverter {

    private final ModelMapper modelMapper;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialShipmentRepository materialShipmentRepository;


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
        dto.setFees(toFeeDtos(booking.getFees()));
        dto.setAdjustedTotalValue(calculateAdjustedTotalValue(booking));
        return dto;
    }

    private BigDecimal calculateAdjustedTotalValue(DeliveryBooking booking) {
        if (booking.getBuyer() == null || !booking.getBuyer().getIsOverseas()) {
            return null;
        }
        List<DeliveryRequest> requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        if (requests.isEmpty()) {
            return null;
        }
        List<Long> requestIds = requests.stream().map(DeliveryRequest::getId).toList();
        List<MaterialShipment> shipments = materialShipmentRepository.findByDeliveryRequestIdIn(requestIds);
        return shipments.stream()
            .map(MaterialShipment::getAdjustedAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<DeliveryBookingFeeDto> toFeeDtos(List<DeliveryBookingFee> fees) {
        if (fees == null || fees.isEmpty()) return List.of();
        return fees.stream().map(this::toFeeDto).toList();
    }

    public DeliveryBookingFeeDto toFeeDto(DeliveryBookingFee fee) {
        if (fee == null) return null;
        var dto = modelMapper.map(fee, DeliveryBookingFeeDto.class);
        if (fee.getForwarder() != null) {
            dto.setForwarderId(fee.getForwarder().getId());
            dto.setForwarderVo(modelMapper.map(fee.getForwarder(), ForwarderVo.class));
        }
        if (fee.getCompany() != null) {
            dto.setCompanyId(fee.getCompany().getId());
            dto.setCompanyVo(modelMapper.map(fee.getCompany(), CompanyVo.class));
        }
        return dto;
    }

}
