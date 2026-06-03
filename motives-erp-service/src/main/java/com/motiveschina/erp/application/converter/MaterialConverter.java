package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MissingDeclarationElementDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.sys.material.Material;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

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
        var vo = modelMapper.map(material, MaterialVo.class);
        var supplier = material.getSupplier();
        if (supplier != null) {
            vo.setSupplierId(supplier.getId());
            vo.setSupplierName(supplier.getName());
            vo.setSupplierShortName(supplier.getShortName());
            vo.setSupplierCode(supplier.getCode());
        }
        var customer = material.getCustomer();
        if (customer != null) {
            vo.setCustomerId(customer.getId());
            vo.setCustomerShortName(customer.getShortName());
        }
        return vo;
    }

    public MissingDeclarationElementDto toMissingDeclarationElementDto(Material material) {
        if (material == null) return null;
        var dto = new MissingDeclarationElementDto();
        dto.setType(GoodType.MATERIAL);
        dto.setEntityId(material.getId());
        dto.setEntityCode(material.getCode());
        dto.setEntityName(material.getInvoiceName());
        dto.setHsCode(material.getHsCode());
        dto.setGdsModelDesc(material.getGdsModelDesc());
        dto.setCustomsUnit(material.getCustomsUnit());
        dto.setCustomsAt(material.getCustomsAt());
        return dto;
    }
}
