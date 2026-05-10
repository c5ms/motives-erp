package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.sys.partner.Customer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerConverter {

    private final ModelMapper modelMapper;

    public CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        return modelMapper.map(customer, CustomerDto.class);
    }

    public CustomerVo toVo(Customer customer) {
        if (customer == null) return null;
        return modelMapper.map(customer, CustomerVo.class);
    }

}
