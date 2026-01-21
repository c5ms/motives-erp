package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryV2Converter;
import com.motiveschina.erp.application.model.dto.FactoryV2Dto;
import com.motiveschina.erp.application.model.query.FactoryV2Query;
import com.motiveschina.erp.application.service.FactoryV2Service;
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
@Tag(name = "加工厂管理 v2", description = "加工厂的管理接口 v2")
@RequiredArgsConstructor
public class FactoryV2Controller {

    private final FactoryV2Service factoryV2Service;
    private final FactoryV2Converter factoryV2Converter;

    @Operation(summary = "保存")
    @PostMapping("factoryV2.save")
    public FactoryV2Dto save(@Valid @RequestBody FactoryV2Dto dto) {
        var factory = factoryV2Service.save(dto);
        return factoryV2Converter.toDto(factory);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("factoryV2.getById")
    public Optional<FactoryV2Dto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryV2Converter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("factoryV2.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        factoryV2Service.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("factoryV2.enable")
    public FactoryV2Dto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryV2Service.enable(id);
        return factoryV2Converter.toDto(factory);
    }

    @Operation(summary = "禁用")
    @PostMapping("factoryV2.disable")
    public FactoryV2Dto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryV2Service.disable(id);
        return factoryV2Converter.toDto(factory);
    }

    @Operation(summary = "提交")
    @PostMapping("factoryV2.submit")
    public FactoryV2Dto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryV2Service.submit(id);
        return factoryV2Converter.toDto(factory);
    }

    @Operation(summary = "分页查询")
    @GetMapping("factoryV2.query")
    public PageResult<FactoryV2Dto> query(@ParameterObject FactoryV2Query query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryV2Service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(factoryV2Converter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("factoryV2.list")
    public List<FactoryV2Dto> list(@ParameterObject FactoryV2Query query,
                                   @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var factories = factoryV2Service.listFactories(query, sort);
        return factories.stream().map(factoryV2Converter::toDto).toList();
    }
}
