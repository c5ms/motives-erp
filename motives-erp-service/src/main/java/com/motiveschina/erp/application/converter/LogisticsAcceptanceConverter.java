package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsAcceptanceDto;
import com.motiveschina.erp.application.model.dto.LogisticsFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptance;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsFee;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import com.motiveschina.erp.framework.utils.AmountUtil;

@Component
@RequiredArgsConstructor
public class LogisticsAcceptanceConverter {

    private final ModelMapper modelMapper;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final MaterialShipmentRepository materialShipmentRepository;


    public LogisticsAcceptanceDto toDto(LogisticsAcceptance booking) {
        if (booking == null) return null;
        var dto = modelMapper.map(booking, LogisticsAcceptanceDto.class);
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

    private BigDecimal calculateAdjustedTotalValue(LogisticsAcceptance booking) {
        if (booking.getBuyer() == null || !booking.getBuyer().getIsOverseas()) {
            return null;
        }
        List<ShipmentOrder> shipmentOrders = shipmentOrderRepository.findByLogisticsAcceptanceId(booking.getId());
        if (shipmentOrders.isEmpty()) {
            return null;
        }
        List<Long> requestIds = shipmentOrders.stream().map(ShipmentOrder::getId).toList();
        List<MaterialShipment> shipments = materialShipmentRepository.findByShipmentOrderIdIn(requestIds);
        return shipments.stream()
            .map(MaterialShipment::getTotalAmount)
            .filter(Objects::nonNull)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<LogisticsFeeDto> toFeeDtos(List<LogisticsFee> fees) {
        if (fees == null || fees.isEmpty()) return List.of();
        return fees.stream().map(this::toFeeDto).toList();
    }

    public LogisticsFeeDto toFeeDto(LogisticsFee fee) {
        if (fee == null) return null;
        var dto = modelMapper.map(fee, LogisticsFeeDto.class);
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
