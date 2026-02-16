package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierConverter {

    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public SupplierDto toDto(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return modelMapper.map(supplier, SupplierDto.class);
    }

    public Optional<SupplierVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return supplierRepository.findById(id).map(this::toVo);
    }

    public SupplierVo toVo(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return modelMapper.map(supplier, SupplierVo.class);
    }
}
