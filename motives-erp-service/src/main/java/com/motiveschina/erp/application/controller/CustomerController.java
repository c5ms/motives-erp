package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CustomerConverter;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.application.service.CustomerService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "客户管理", description = "客户管理接口")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerConverter customerConverter;

    @Operation(summary = "保存客户")
    @PostMapping("customer.save")
    public CustomerDto save(@Valid @RequestBody CustomerDto dto) {
        var customer = customerService.save(dto);
        return customerConverter.toDto(customer);
    }

    @Operation(summary = "根据ID获取客户")
    @GetMapping("customer.getById")
    public Optional<CustomerDto> getById(@Parameter(description = "客户ID") @RequestParam Long id) {
        return customerConverter.toDto(id);
    }

    @Operation(summary = "删除客户")
    @PostMapping("customer.delete")
    public void delete(@Parameter(description = "客户ID") @RequestParam Long id) {
        customerService.delete(id);
    }

    @Operation(summary = "客户分页查询")
    @GetMapping("customer.query")
    public PageResult<CustomerDto> query(@ParameterObject CustomerQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = customerService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(customerConverter::toDto);
    }
}


