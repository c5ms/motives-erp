package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.query.FactoryQuery;
import com.motiveschina.erp.application.service.FactoryService;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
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
@Tag(name = "加工厂管理", description = "加工厂的管理接口")
@RequiredArgsConstructor
public class FactoryController {

    private final FactoryService factoryService;
    private final FactoryConverter factoryConverter;
    private final FactoryRepository factoryRepository;

    @Operation(summary = "保存")
    @PostMapping("factory.save")
    public FactoryDto save(@Valid @RequestBody FactoryDto dto) {
        var factory = factoryService.save(dto);
        return factoryConverter.toDto(factory);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("factory.getById")
    public Optional<FactoryDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryRepository.findById(id).map(factoryConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("factory.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        factoryService.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("factory.enable")
    public FactoryDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryService.enable(id);
        return factoryConverter.toDto(factory);
    }

    @Operation(summary = "禁用")
    @PostMapping("factory.disable")
    public FactoryDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryService.disable(id);
        return factoryConverter.toDto(factory);
    }

    @Operation(summary = "提交")
    @PostMapping("factory.submit")
    public FactoryDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var factory = factoryService.submit(id);
        return factoryConverter.toDto(factory);
    }

    @Operation(summary = "分页查询")
    @GetMapping("factory.query")
    public PageResult<FactoryDto> query(@ParameterObject FactoryQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(factoryConverter::toDto);
    }

    @Operation(summary = "搜索")
    @GetMapping("factory.search")
    public PageResult<FactoryDto> search(@ParameterObject String keyword) {
        var result = factoryService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements()).map(factoryConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("factory.list")
    public List<FactoryDto> list(@ParameterObject FactoryQuery query,
                                 @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var factories = factoryService.listFactories(query, sort);
        return factories.stream().map(factoryConverter::toDto).toList();
    }
}

