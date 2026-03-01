package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRecordDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevRecord;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequirement;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialDevOrderConverter {

    private final ModelMapper modelMapper;

    public MaterialDevOrderDto toDto(MaterialDevOrder order) {
        if (order == null) return null;
        return modelMapper.map(order, MaterialDevOrderDto.class)
            .setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(order.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleId(order.getStyle() != null ? order.getStyle().getId() : null)
            .setStyle(Optional.ofNullable(order.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null))
            .setRequirements(toRequirementDtos(order.getRequirements()))
            .setRecords(toRecordDtos(order.getRecords()));
    }

    private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) return Collections.emptyList();
        return requirements.stream().map(this::toRequirementDto).toList();
    }

    public MaterialDevRequirementDto toRequirementDto(MaterialDevRequirement req) {
        if (req == null) return null;
        return modelMapper.map(req, MaterialDevRequirementDto.class);
    }

    private List<MaterialDevRecordDto> toRecordDtos(List<MaterialDevRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        return records.stream().map(this::toRecordDto).toList();
    }

    public MaterialDevRecordDto toRecordDto(MaterialDevRecord record) {
        if (record == null) return null;
        return modelMapper.map(record, MaterialDevRecordDto.class)
            .setSupplierId(record.getSupplier() != null ? record.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(record.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }
}
