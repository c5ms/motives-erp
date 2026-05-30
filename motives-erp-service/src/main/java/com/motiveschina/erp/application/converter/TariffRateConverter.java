package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.TariffRateDto;
import com.motiveschina.erp.domain.sys.tariff.TariffRate;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TariffRateConverter {

    private final ModelMapper modelMapper;

    public TariffRateDto toDto(TariffRate tariffRate) {
        if (tariffRate == null) return null;
        return modelMapper.map(tariffRate, TariffRateDto.class);
    }
}
