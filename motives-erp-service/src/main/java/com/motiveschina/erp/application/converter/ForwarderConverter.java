package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import org.springframework.stereotype.Component;

@Component
public class ForwarderConverter {

    public ForwarderDto toDto(Forwarder forwarder) {
        if (forwarder == null) return null;
        return BeanUtil.copyProperties(forwarder, ForwarderDto.class);
    }

}
