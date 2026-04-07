package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.domain.sys.partner.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerConverter {

    public CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        return BeanUtil.copyProperties(customer, CustomerDto.class);
    }

}
