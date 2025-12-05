package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.QuotationConverter;
import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.dto.QuotationItemDto;
import com.motiveschina.erp.application.model.query.QuotationQuery;
import com.motiveschina.erp.application.service.QuotationService;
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
@Tag(name = "报价单管理", description = "报价单的管理接口")
@RequiredArgsConstructor
public class QuotationController {

    private final QuotationService quotationService;
    private final QuotationConverter quotationConverter;

    @Operation(summary = "保存")
    @PostMapping("quotation.save")
    public QuotationDto save(@Valid @RequestBody QuotationDto dto) {
        var quotation = quotationService.save(dto);
        return quotationConverter.toDto(quotation);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("quotation.getById")
    public Optional<QuotationDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return quotationConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("quotation.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        quotationService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("quotation.submit")
    public QuotationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var quotation = quotationService.submit(id);
        return quotationConverter.toDto(quotation);
    }

    @Operation(summary = "禁用")
    @PostMapping("quotation.disable")
    public QuotationDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var quotation = quotationService.disable(id);
        return quotationConverter.toDto(quotation);
    }

    @Operation(summary = "保存报价明细")
    @PostMapping("quotation.saveItems")
    public List<QuotationItemDto> saveItems(@Parameter(description = "报价单ID") @RequestParam Long quotationId,
                                            @RequestBody List<QuotationItemDto> itemDtos) {
        var items = quotationService.saveItems(quotationId, itemDtos);
        return items.stream().map(quotationConverter::toItemDto).toList();
    }

    @Operation(summary = "删除报价明细")
    @PostMapping("quotation.deleteItems")
    public void deleteItems(@Parameter(description = "报价单ID") @RequestParam Long quotationId,
                            @RequestBody List<Long> itemIds) {
        quotationService.deleteItems(quotationId, itemIds);
    }

    @Operation(summary = "分页查询")
    @GetMapping("quotation.query")
    public PageResult<QuotationDto> query(@ParameterObject QuotationQuery query,
                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = quotationService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(quotationConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("quotation.list")
    public List<QuotationDto> list(@ParameterObject QuotationQuery query,
                                   @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var quotations = quotationService.list(query, sort);
        return quotations.stream().map(quotationConverter::toDto).toList();
    }
}

