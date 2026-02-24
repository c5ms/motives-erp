package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SupplierConverter {

    private final ModelMapper modelMapper;

    public SupplierDto toDto(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return modelMapper.map(supplier, SupplierDto.class);
    }


    public SupplierVo toVo(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return modelMapper.map(supplier, SupplierVo.class);
    }
}
