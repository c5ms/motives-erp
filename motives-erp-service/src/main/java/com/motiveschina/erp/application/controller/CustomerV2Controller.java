package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CustomerV2Converter;
import com.motiveschina.erp.application.model.dto.CustomerV2Dto;
import com.motiveschina.erp.application.model.query.CustomerV2Query;
import com.motiveschina.erp.application.service.CustomerV2Service;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "客户管理 v2", description = "客户的管理接口 v2")
@RequiredArgsConstructor
public class CustomerV2Controller {

    private final CustomerV2Service customerV2Service;
    private final CustomerV2Converter customerV2Converter;

    @Operation(summary = "保存")
    @PostMapping("customerV2.save")
    public CustomerV2Dto save(@Valid @RequestBody CustomerV2Dto dto) {
        var customer = customerV2Service.save(dto);
        return customerV2Converter.toDto(customer);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("customerV2.getById")
    public Optional<CustomerV2Dto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return customerV2Converter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("customerV2.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        customerV2Service.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("customerV2.enable")
    public CustomerV2Dto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerV2Service.enable(id);
        return customerV2Converter.toDto(customer);
    }

    @Operation(summary = "禁用")
    @PostMapping("customerV2.disable")
    public CustomerV2Dto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerV2Service.disable(id);
        return customerV2Converter.toDto(customer);
    }

    @Operation(summary = "提交")
    @PostMapping("customerV2.submit")
    public CustomerV2Dto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var customer = customerV2Service.submit(id);
        return customerV2Converter.toDto(customer);
    }

    @Operation(summary = "分页查询")
    @GetMapping("customerV2.query")
    public PageResult<CustomerV2Dto> query(@ParameterObject CustomerV2Query query,
                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = customerV2Service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(customerV2Converter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("customerV2.list")
    public List<CustomerV2Dto> list(@ParameterObject CustomerV2Query query,
                                    @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var customers = customerV2Service.listCustomers(query, sort);
        return customers.stream().map(customerV2Converter::toDto).toList();
    }
}
