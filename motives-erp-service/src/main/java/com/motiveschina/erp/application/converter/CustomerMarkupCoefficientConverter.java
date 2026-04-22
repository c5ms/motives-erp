package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.CustomerMarkupCoefficientDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.customer.CustomerMarkupCoefficient;
import com.motiveschina.erp.domain.sys.partner.Customer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerMarkupCoefficientConverter {

    private final ModelMapper modelMapper;

    public CustomerMarkupCoefficientDto toDto(CustomerMarkupCoefficient entity) {
        if (entity == null) return null;

        var dto = new CustomerMarkupCoefficientDto();
        BeanUtil.copyProperties(entity, dto, CustomerMarkupCoefficient.Fields.customer);

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(Customer::getId)
            .orElse(null));

        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> modelMapper.map(c, CustomerVo.class))
            .orElse(null));

        return dto;
    }
}