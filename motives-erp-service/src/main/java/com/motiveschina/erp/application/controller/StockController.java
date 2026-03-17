package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.application.model.dto.StockTransactionDto;
import com.motiveschina.erp.application.model.query.StockQuery;
import com.motiveschina.erp.application.service.StockService;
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

import java.util.List;

@RestController
@Tag(name = "库存V2", description = "大货物料等库存V2查询")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @Operation(summary = "大货物料库存分页查询")
    @GetMapping("stock.queryBulkMaterial")
    public PageResult<StockDto> queryBulkMaterial(@ParameterObject StockQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.queryBulkMaterial(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "物料库存分页查询（大货/备料/余料/样料等）")
    @GetMapping("stock.queryMaterial")
    public PageResult<StockDto> queryMaterial(@ParameterObject StockQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.queryMaterial(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "样衣库存分页查询")
    @GetMapping("stock.querySampleGarment")
    public PageResult<StockDto> querySampleGarment(@ParameterObject StockQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.querySampleGarment(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "成衣库存分页查询")
    @GetMapping("stock.queryGarment")
    public PageResult<StockDto> queryGarment(@ParameterObject StockQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.queryGarment(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "选择库存用分页查询（按物料品号等筛选）")
    @GetMapping("stock.queryForSelect")
    public PageResult<StockDto> queryForSelect(@ParameterObject StockQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockService.queryBulkMaterial(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取库存详情")
    @GetMapping("stock.getById")
    public StockDto getById(@Parameter(description = "库存ID") @RequestParam Long id) {
        return stockService.getById(id);
    }

    @Operation(summary = "库存交易记录列表")
    @GetMapping("stock.listTransactions")
    public List<StockTransactionDto> listTransactions(@Parameter(description = "库存ID") @RequestParam Long stockId) {
        return stockService.listTransactions(stockId);
    }
}
