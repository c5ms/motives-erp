package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SysFileConverter {

    private final SysFileRepository sysFileRepository;
    private final ModelMapper modelMapper;

    public SysFileDto toDto(SysFile sysFile) {
        if (sysFile == null) {
            return null;
        }
        return modelMapper.map(sysFile, SysFileDto.class);
    }

    public SysFileVo toVo(SysFile sysFile) {
        if (sysFile == null) {
            return null;
        }
        return modelMapper.map(sysFile, SysFileVo.class);
    }
}
