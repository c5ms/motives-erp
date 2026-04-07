package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import org.springframework.stereotype.Component;

@Component
public class SupplierConverter {

    public SupplierDto toDto(Supplier supplier) {
        if (supplier == null) return null;
        return BeanUtil.copyProperties(supplier, SupplierDto.class);
    }

}
