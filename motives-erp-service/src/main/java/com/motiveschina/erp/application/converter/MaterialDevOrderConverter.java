package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevRecord;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequirement;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class MaterialDevOrderConverter {

    public MaterialDevOrderDto toDto(MaterialDevOrder order) {
        if (order == null) return null;
        var dto = BeanUtil.copyProperties(order, MaterialDevOrderDto.class);
        dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
        dto.setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(order.getStyle() != null ? order.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(order.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setRequirements(toRequirementDtos(order.getRequirements()));
        dto.setRecords(toRecordDtos(order.getRecords()));
        return dto;
    }

    private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) return Collections.emptyList();
        return requirements.stream().map(this::toRequirementDto).toList();
    }

    public MaterialDevRequirementDto toRequirementDto(MaterialDevRequirement req) {
        if (req == null) return null;
        return BeanUtil.copyProperties(req, MaterialDevRequirementDto.class);
    }

    private List<MaterialDevRecordDto> toRecordDtos(List<MaterialDevRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        return records.stream().map(this::toRecordDto).toList();
    }

    public MaterialDevRecordDto toRecordDto(MaterialDevRecord record) {
        if (record == null) return null;
        var dto = BeanUtil.copyProperties(record, MaterialDevRecordDto.class);
        dto.setSupplierId(record.getSupplier() != null ? record.getSupplier().getId() : null);
        dto.setSupplier(Optional.ofNullable(record.getSupplier()).map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        return dto;
    }
}
