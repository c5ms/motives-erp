package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.TransportFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.shipment.logistics.TransportFee;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 运输费用转换器
 * 定位：数据转换层
 */
@Component
public class TransportFeeConverter {

    public TransportFeeDto toDto(TransportFee entity) {
        if (entity == null) return null;
        var dto = new TransportFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setTransportOrderId(entity.getTransportOrderId());
        dto.setCompanyId(entity.getCompanyId());
        if (entity.getCompany() != null) {
            var vo = new CompanyVo();
            vo.setId(entity.getCompany().getId());
            vo.setName(entity.getCompany().getName());
            vo.setShortName(entity.getCompany().getShortName());
            dto.setCompanyVo(vo);
        }
        dto.setFeeType(entity.getFeeType());
        dto.setCurrency(entity.getCurrency());
        dto.setExpectedAmount(entity.getExpectedAmount());
        dto.setActualAmount(entity.getActualAmount());
        dto.setRemark(entity.getRemark());
        return dto;
    }

    public List<TransportFeeDto> toDtoList(List<TransportFee> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(this::toDto).toList();
    }
}