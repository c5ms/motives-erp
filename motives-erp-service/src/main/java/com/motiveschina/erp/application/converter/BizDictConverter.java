package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.domain.sys.dictionary.BizDict;
import org.springframework.stereotype.Component;

@Component
public class BizDictConverter {

    public BizDictDto toDto(BizDict bizDict) {
        if (bizDict == null) {
            return null;
        }
        return BeanUtil.copyProperties(bizDict, BizDictDto.class);
    }
}
