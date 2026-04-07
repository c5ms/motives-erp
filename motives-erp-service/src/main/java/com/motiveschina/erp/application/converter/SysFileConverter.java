package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.domain.sys.file.SysFile;
import org.springframework.stereotype.Component;

@Component
public class SysFileConverter {

    public SysFileDto toDto(SysFile sysFile) {
        if (sysFile == null) return null;
        return BeanUtil.copyProperties(sysFile, SysFileDto.class);
    }
}
