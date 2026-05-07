package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialTypeVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.material.Material;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialConverter {

    private final ModelMapper modelMapper;

    public MaterialDto toDto(Material material) {
        if (material == null) return null;
        var dto = modelMapper.map(material, MaterialDto.class);
        dto.setMaterialDevOrderId(material.getMaterialDevOrder() != null ? material.getMaterialDevOrder().getId() : null);
        return dto;
    }

    public MaterialVo toVo(Material material) {
        if (material == null) return null;
        return modelMapper.map(material, MaterialVo.class);
    }


}
