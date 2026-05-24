package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.shipment.shipment.ShipmentFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShipmentFeeConverter {

    public ShipmentFeeDto toDto(ShipmentFee entity) {
        if (entity == null) return null;
        var dto = new ShipmentFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion() != null ? entity.getVersion().intValue() : null);
        dto.setShipmentOrderId(entity.getShipmentOrderId());
        dto.setCompanyId(entity.getCompanyId());
        if (entity.getCompany() != null) {
            var vo = new CompanyVo();
            vo.setId(entity.getCompany().getId());
            vo.setName(entity.getCompany().getName());
            vo.setShortName(entity.getCompany().getShortName());
            dto.setCompanyVo(vo);
        }
        dto.setForwarderId(entity.getForwarderId());
        if (entity.getForwarder() != null) {
            var vo = new ForwarderVo();
            vo.setId(entity.getForwarder().getId());
            vo.setName(entity.getForwarder().getName());
            vo.setShortName(entity.getForwarder().getShortName());
            dto.setForwarderVo(vo);
        }
        dto.setFeeType(entity.getFeeType() != null ? entity.getFeeType().name() : null);
        dto.setCurrency(entity.getCurrency());
        dto.setExpectedAmount(entity.getExpectedAmount());
        dto.setActualAmount(entity.getActualAmount());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public List<ShipmentFeeDto> toDtoList(List<ShipmentFee> entities) {
        return entities.stream().map(this::toDto).toList();
    }
}
