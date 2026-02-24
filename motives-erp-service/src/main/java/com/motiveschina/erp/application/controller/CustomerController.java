package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.application.service.CustomerService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "客户管理", description = "客户的管理接口")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "保存")
    @PostMapping("customer.save")
    public CustomerDto save(@Validated @RequestBody CustomerDto dto) {
        return customerService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("customer.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        customerService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("customer.submit")
    public CustomerDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return customerService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("customer.enable")
    public CustomerDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return customerService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("customer.disable")
    public CustomerDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return customerService.disable(id);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("customer.getById")
    public Optional<CustomerDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return customerService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("customer.query")
    public PageResult<CustomerDto> query(@ParameterObject CustomerQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = customerService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "搜索")
    @GetMapping("customer.search")
    public PageResult<CustomerDto> search(@ParameterObject String keyword,
                                          @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = customerService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

}
