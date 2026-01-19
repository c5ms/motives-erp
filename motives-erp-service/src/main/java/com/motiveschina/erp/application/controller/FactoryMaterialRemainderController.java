package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryMaterialRemainderConverter;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialRemainderQuery;
import com.motiveschina.erp.application.service.FactoryMaterialRemainderService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "生产核料管理", description = "生产核料的管理接口")
@RequiredArgsConstructor
public class FactoryMaterialRemainderController {

    private final FactoryMaterialRemainderService factoryMaterialRemainderService;
    private final FactoryMaterialRemainderConverter factoryMaterialRemainderConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("factoryMaterialRemainder.getById")
    public Optional<FactoryMaterialRemainderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryMaterialRemainderConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("factoryMaterialRemainder.query")
    public PageResult<FactoryMaterialRemainderDto> query(@ParameterObject FactoryMaterialRemainderQuery query,
                                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryMaterialRemainderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(factoryMaterialRemainderConverter::toDto);
    }
}
