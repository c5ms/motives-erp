package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.sys.partner.Factory;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FactoryConverter {

    private final ModelMapper modelMapper;

    public FactoryDto toDto(Factory factory) {
        if (factory == null) return null;
        return modelMapper.map(factory, FactoryDto.class);
    }

    public FactoryVo toVo(Factory factory) {
        if (factory == null) return null;
        return modelMapper.map(factory, FactoryVo.class);
    }

}
