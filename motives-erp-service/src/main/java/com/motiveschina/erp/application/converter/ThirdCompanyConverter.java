package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import org.springframework.stereotype.Component;

@Component
public class ThirdCompanyConverter {

    public ThirdCompanyDto toDto(ThirdCompany thirdCompany) {
        if (thirdCompany == null) return null;
        return BeanUtil.copyProperties(thirdCompany, ThirdCompanyDto.class);
    }
}
