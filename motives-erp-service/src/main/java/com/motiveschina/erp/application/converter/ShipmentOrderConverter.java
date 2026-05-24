package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentFee;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialExportRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {

    private final ModelMapper modelMapper;
    private final ExportOrderRepository shipmentOrderRepository;
    private final MaterialExportRepository materialExportRepository;


    public ShipmentOrderDto toQueryResult(ShipmentOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ShipmentOrderDto.class,
            ShipmentOrder.Fields.customer,
            ShipmentOrder.Fields.receiveFactory,
            ShipmentOrder.Fields.buyer,
            ShipmentOrder.Fields.sellers,
            ShipmentOrder.Fields.fees);

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setReceiveFactoryId(Optional.ofNullable(entity.getReceiveFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setReceiveFactory(Optional.ofNullable(entity.getReceiveFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setBuyerId(Optional.ofNullable(entity.getBuyer())
            .map(DomainRoot::getId).orElse(null));
        dto.setBuyer(Optional.ofNullable(entity.getBuyer())
            .map(b -> BeanUtil.copyProperties(b, CompanyVo.class)).orElse(null));

        dto.setSellerId(Optional.ofNullable(entity.getSellers())
            .map(DomainRoot::getId).orElse(null));
        dto.setSeller(Optional.ofNullable(entity.getSellers())
            .map(s -> BeanUtil.copyProperties(s, CompanyVo.class)).orElse(null));

        return dto;
    }

    public ShipmentOrderDto toDto(ShipmentOrder booking) {
        if (booking == null) return null;
        var dto = modelMapper.map(booking, ShipmentOrderDto.class);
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

    private BigDecimal calculateAdjustedTotalValue(ShipmentOrder booking) {
        if (booking.getBuyer() == null || !booking.getBuyer().getIsOverseas()) {
            return null;
        }
        return null;
    }

    private List<ShipmentFeeDto> toFeeDtos(List<ShipmentFee> fees) {
        if (fees == null || fees.isEmpty()) return List.of();
        return fees.stream().map(this::toFeeDto).toList();
    }

    public ShipmentFeeDto toFeeDto(ShipmentFee fee) {
        if (fee == null) return null;
        var dto = modelMapper.map(fee, ShipmentFeeDto.class);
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

    public ShipmentOrderGoodDto toGoodDto(ShipmentOrderGood good) {
        if (good == null) return null;
        var dto = new ShipmentOrderGoodDto();
        dto.setId(good.getId());
        dto.setVersion(good.getVersion());
        dto.setShipmentOrderId(good.getShipmentOrder() != null ? good.getShipmentOrder().getId() : null);
        dto.setGoodType(good.getGoodType());
        dto.setPackingUnit(good.getPackingUnit());
        dto.setEstimatedQty(good.getEstimatedQty());
        dto.setEstimatedWeight(good.getEstimatedWeight());
        dto.setEstimatedVolume(good.getEstimatedVolume());
        dto.setActualQty(good.getActualQty());
        dto.setActualWeight(good.getActualWeight());
        dto.setActualVolume(good.getActualVolume());
        dto.setIsStocked(good.getIsStocked());
        return dto;
    }

}
