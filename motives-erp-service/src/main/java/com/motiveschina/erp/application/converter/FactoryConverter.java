package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryConverter {

    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public FactoryDto toDto(Factory factory) {
        if (factory == null) return null;
        return modelMapper.map(factory, FactoryDto.class);
    }

    public Optional<FactoryVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return factoryRepository.findById(id).map(this::toVo);
    }

    public FactoryVo toVo(Factory factory) {
        if (factory == null) return null;
        return modelMapper.map(factory, FactoryVo.class);
    }
}
