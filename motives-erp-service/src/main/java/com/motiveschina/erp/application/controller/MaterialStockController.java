package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.application.model.query.StockQuery;
import com.motiveschina.erp.application.service.StockService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "物料库存", description = "客户备料、自主备料、大货余料")
@RequiredArgsConstructor
public class MaterialStockController {

    private final StockService stockService;

    @Operation(summary = "物料库存分页查询")
    @GetMapping("materialStock.query")
    public PageResult<StockDto> query(@ParameterObject StockQuery query,
                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.queryMaterialStock(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
