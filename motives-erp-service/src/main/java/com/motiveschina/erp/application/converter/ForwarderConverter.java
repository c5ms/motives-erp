package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ForwarderConverter {

    private final ModelMapper modelMapper;

    public ForwarderDto toDto(Forwarder forwarder) {
        if (forwarder == null) return null;
        return modelMapper.map(forwarder, ForwarderDto.class);
    }

}
