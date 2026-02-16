package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CustomerConverter;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.application.service.CustomerService;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "客户管理", description = "客户的管理接口")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerConverter customerConverter;
    private final CustomerRepository customerRepository;

    @Operation(summary = "保存")
    @PostMapping("customer.save")
    public CustomerDto save(@Validated @RequestBody CustomerDto dto) {
        var customer = customerService.save(dto);
        return customerConverter.toDto(customer);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("customer.getById")
    public Optional<CustomerDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return customerRepository.findById(id).map(customerConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("customer.query")
    public PageResult<CustomerDto> query(@ParameterObject CustomerQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = customerService.queryCustomers(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(customerConverter::toDto);
    }

    @Operation(summary = "搜索")
    @GetMapping("customer.search")
    public PageResult<CustomerDto> search(@ParameterObject String keyword) {
        var result = customerService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements()).map(customerConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("customer.list")
    public List<CustomerDto> list(@ParameterObject CustomerQuery query,
                                  @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var customers = customerService.listCustomers(query, sort);
        return customers.stream().map(customerConverter::toDto).toList();
    }

    @Operation(summary = "删除")
    @PostMapping("customer.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        customerService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("customer.submit")
    public CustomerDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerService.submit(id);
        return customerConverter.toDto(customer);
    }

    @Operation(summary = "启用")
    @PostMapping("customer.enable")
    public CustomerDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerService.enable(id);
        return customerConverter.toDto(customer);
    }

    @Operation(summary = "禁用")
    @PostMapping("customer.disable")
    public CustomerDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerService.disable(id);
        return customerConverter.toDto(customer);
    }
}


