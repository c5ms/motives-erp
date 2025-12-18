package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionContractConverter;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.ProductionContractService;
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
@Tag(name = "加工合同管理", description = "加工合同的管理接口")
@RequiredArgsConstructor
public class ProductionContractController {

    private final ProductionContractService productionContractService;
    private final ProductionContractConverter productionContractConverter;

    @Operation(summary = "保存")
    @PostMapping("productionContract.save")
    public ProductionContractDto save(@Valid @RequestBody ProductionContractDto dto) {
        var contract = productionContractService.save(dto);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionContract.getById")
    public Optional<ProductionContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionContractConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("productionContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        productionContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionContract.query")
    public PageResult<ProductionContractDto> query(@ParameterObject ProductionContractQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionContractConverter::toDto);
    }
}
