package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrder;
import com.motiveschina.erp.domain.material.develop.MaterialDevDetail;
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
            .setDetails(toDetailDtos(order.getDetails()));
    }

    private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) return Collections.emptyList();
        return requirements.stream().map(this::toRequirementDto).toList();
    }

    public MaterialDevRequirementDto toRequirementDto(MaterialDevRequirement req) {
        if (req == null) return null;
        return modelMapper.map(req, MaterialDevRequirementDto.class);
    }

    private List<MaterialDevDetailDto> toDetailDtos(List<MaterialDevDetail> details) {
        if (details == null || details.isEmpty()) return Collections.emptyList();
        return details.stream().map(this::toDetailDto).toList();
    }

    // 规则：供应商信息独立保存，采购人员手动选择
    public MaterialDevDetailDto toDetailDto(MaterialDevDetail detail) {
        if (detail == null) return null;
        return modelMapper.map(detail, MaterialDevDetailDto.class)
            .setMaterialId(detail.getMaterial() != null ? detail.getMaterial().getId() : null)
            .setMaterial(Optional.ofNullable(detail.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplierId(detail.getSupplier() != null ? detail.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(detail.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null));
    }
}
