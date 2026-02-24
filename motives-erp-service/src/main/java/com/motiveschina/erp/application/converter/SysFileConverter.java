package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.domain.sys.file.SysFile;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SysFileConverter {

    private final ModelMapper modelMapper;

    public SysFileDto toDto(SysFile sysFile) {
        if (sysFile == null) {
            return null;
        }
        return modelMapper.map(sysFile, SysFileDto.class);
    }
}
