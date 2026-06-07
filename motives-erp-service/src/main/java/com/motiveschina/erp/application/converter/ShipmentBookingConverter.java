package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.ShipmentBookingAction;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentBookingConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;
    private final ShipmentFeeConverter shipmentFeeConverter;

    public ShipmentBookingDto toQueryResult(ShipmentBooking entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ShipmentBookingDto.class,
            ShipmentBooking.Fields.company,
            ShipmentBooking.Fields.fees);

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setFinalCustomerId(Optional.ofNullable(entity.getFinalCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setFinalCustomerVo(Optional.ofNullable(entity.getFinalCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(entity, ShipmentBookingAction.class));

        return dto;
    }

    public ShipmentBookingDto toDto(ShipmentBooking booking) {
        if (booking == null) return null;
        var dto = modelMapper.map(booking, ShipmentBookingDto.class);
        dto.setFees(toFeeDtos(booking.getFees()));

        dto.setCompanyId(Optional.ofNullable(booking.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(booking.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setConsigneeType(booking.getConsigneeType());
        dto.setConsigneeCustomerId(Optional.ofNullable(booking.getConsigneeCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeCustomerVo(Optional.ofNullable(booking.getConsigneeCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setConsigneeFactoryId(Optional.ofNullable(booking.getConsigneeFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setConsigneeFactoryVo(Optional.ofNullable(booking.getConsigneeFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setFinalCustomerId(Optional.ofNullable(booking.getFinalCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setFinalCustomerVo(Optional.ofNullable(booking.getFinalCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setTotalEstimatedQty(booking.getTotalEstimatedQty());
        dto.setTotalEstimatedWeight(booking.getTotalEstimatedWeight());
        dto.setTotalEstimatedVolume(booking.getTotalEstimatedVolume());
        dto.setTotalActualQty(booking.getTotalActualQty());
        dto.setTotalActualWeight(booking.getTotalActualWeight());
        dto.setTotalActualVolume(booking.getTotalActualVolume());

        dto.setAction(actionManager.getPermission(booking, ShipmentBookingAction.class));
        return dto;
    }

    private List<ShipmentFeeDto> toFeeDtos(List<ShipmentFee> fees) {
        if (fees == null || fees.isEmpty()) return List.of();
        return fees.stream().map(this::toFeeDto).toList();
    }

    public ShipmentFeeDto toFeeDto(ShipmentFee fee) {
        if (fee == null) return null;
        var dto = modelMapper.map(fee, ShipmentFeeDto.class);
        dto.setBulkShipmentOrderId(fee.getBookingId());
        if (fee.getForwarder() != null) {
            dto.setForwarderId(fee.getForwarder().getId());
            dto.setForwarderVo(modelMapper.map(fee.getForwarder(), com.motiveschina.erp.application.model.vo.ForwarderVo.class));
        }
        if (fee.getCompany() != null) {
            dto.setCompanyId(fee.getCompany().getId());
            dto.setCompanyVo(modelMapper.map(fee.getCompany(), com.motiveschina.erp.application.model.vo.CompanyVo.class));
        }
        return dto;
    }
}
