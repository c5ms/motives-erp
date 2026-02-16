package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ForwarderConverter {

    private final ForwarderRepository forwarderRepository;
    private final ModelMapper modelMapper;

    public ForwarderDto toDto(Forwarder forwarder) {
        if (forwarder == null) return null;
        return modelMapper.map(forwarder, ForwarderDto.class);
    }

    public Optional<ForwarderVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return forwarderRepository.findById(id).map(this::toVo);
    }

    public ForwarderVo toVo(Forwarder forwarder) {
        if (forwarder == null) return null;
        return modelMapper.map(forwarder, ForwarderVo.class);
    }
}
