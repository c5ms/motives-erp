package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialConverter {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public MaterialDto toDto(Material material) {
        if (material == null) return null;
        var supplierId = material.getSupplier() != null ? material.getSupplier().getId() : null;
        var customerId = material.getCustomer() != null ? material.getCustomer().getId() : null;
        return modelMapper.map(material, MaterialDto.class)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }

    public Optional<MaterialVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return materialRepository.findById(id).map(this::toVo);
    }

    public MaterialVo toVo(Material material) {
        if (material == null) return null;
        var supplierId = material.getSupplier() != null ? material.getSupplier().getId() : null;
        var customerId = material.getCustomer() != null ? material.getCustomer().getId() : null;
        return modelMapper.map(material, MaterialVo.class)
            .setSupplierId(supplierId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
    }
}
