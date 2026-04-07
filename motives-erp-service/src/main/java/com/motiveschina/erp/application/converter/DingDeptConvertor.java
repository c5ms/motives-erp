package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.domain.sys.user.DingDept;
import org.springframework.stereotype.Component;

@Component
public class DingDeptConvertor {

    public DingDeptDto toDto(DingDept dingDept) {
        if (dingDept == null) return null;
        return BeanUtil.copyProperties(dingDept, DingDeptDto.class);
    }
}
