package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerConverter {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        return modelMapper.map(customer, CustomerDto.class);
    }

    public Optional<CustomerVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return customerRepository.findById(id).map(this::toVo);
    }

    public CustomerVo toVo(Customer customer) {
        if (customer == null) return null;
        return modelMapper.map(customer, CustomerVo.class);
    }
}
