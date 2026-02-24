package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDto;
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
        return modelMapper.map(material, MaterialDto.class)
            .setSupplierId(material.getSupplier() != null ? material.getSupplier().getId() : null)
            .setSupplier(Optional.ofNullable(material.getSupplier()).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomerId(material.getCustomer() != null ? material.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(material.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setType(material.getMaterialType() != null ? material.getMaterialType().getCode() : null)
            .setMaterialType(Optional.ofNullable(material.getMaterialType()).map(t -> modelMapper.map(t, MaterialTypeVo.class)).orElse(null));
    }


}
