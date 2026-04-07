package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.sys.company.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyConverter {

    public CompanyDto toDto(Company company) {
        if (company == null) return null;
        return BeanUtil.copyProperties(company, CompanyDto.class);
    }

    public CompanyVo toVo(Company company) {
        if (company == null) return null;
        return BeanUtil.copyProperties(company, CompanyVo.class);
    }
}
