package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.MaterialPriceVo;
import com.motiveschina.erp.domain.material.price.MaterialPrice;
import com.motiveschina.erp.domain.material.price.MaterialPriceRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPriceConverter {

    private final ModelMapper modelMapper;
    private final MaterialPriceRepository materialPriceRepository;

    public Optional<MaterialPriceDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPriceRepository.findById(id).map(this::toDto);
    }

    public MaterialPriceDto toDto(MaterialPrice materialPrice) {
        if (materialPrice == null) {
            return null;
        }

        var dto = modelMapper.map(materialPrice, MaterialPriceDto.class);
        dto.setNo(materialPrice.getNo() != null ? materialPrice.getNo().toString() : null);
        dto.setMaterialId(materialPrice.getMaterial() != null ? materialPrice.getMaterial().getId() : null);
        dto.setCustomerId(materialPrice.getCustomer() != null ? materialPrice.getCustomer().getId() : null);

        if (materialPrice.getMaterial() != null) {
            var materialVo = modelMapper.map(materialPrice.getMaterial(), MaterialVo.class);
            var materialType = materialPrice.getMaterial().getType();
            if (materialType != null) {
                materialVo.setTypeId(materialType.getId());
                materialVo.setTypeName(materialType.getName());
                materialVo.setTypePath(materialType.getPath());
            }
            var supplier = materialPrice.getMaterial().getSupplier();
            if (supplier != null) {
                materialVo.setSupplierId(supplier.getId());
                materialVo.setSupplierName(supplier.getName());
                materialVo.setSupplierShortName(supplier.getShortName());
                materialVo.setSupplierCode(supplier.getCode());
            }
            var customer = materialPrice.getMaterial().getCustomer();
            if (customer != null) {
                materialVo.setCustomerId(customer.getId());
                materialVo.setCustomerShortName(customer.getShortName());
            }
            dto.setMaterial(materialVo);
        }

        if (materialPrice.getCustomer() != null) {
            var customerVo = modelMapper.map(materialPrice.getCustomer(), CustomerVo.class);
            dto.setCustomer(customerVo);
        }

        return dto;
    }

    public MaterialPriceVo toVo(MaterialPrice materialPrice) {
        if (materialPrice == null) {
            return null;
        }

        var vo = modelMapper.map(materialPrice, MaterialPriceVo.class);
        vo.setPriceType(materialPrice.getPriceType() != null ? materialPrice.getPriceType().name() : null);
        vo.setPriceTypeLabel(materialPrice.getPriceType() != null ? materialPrice.getPriceType().getLabel() : null);
        vo.setCustomerId(materialPrice.getCustomer() != null ? materialPrice.getCustomer().getId() : null);
        vo.setCustomerShortName(materialPrice.getCustomer() != null ? materialPrice.getCustomer().getShortName() : null);
        vo.setStatus(materialPrice.getStatus() != null ? materialPrice.getStatus().name() : null);

        return vo;
    }
}