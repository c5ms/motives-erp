package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkQuotationConverter;
import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.application.model.query.QuotationQuery;
import com.motiveschina.erp.application.service.BulkQuotationService;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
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
public class BulkQuotationController {

    private final BulkQuotationService bulkQuotationService;
    private final BulkQuotationConverter bulkQuotationConverter;
    private final BulkQuotationRepository bulkQuotationRepository;

    @Operation(summary = "保存")
    @PostMapping("quotation.save")
    public BulkQuotationDto save(@Valid @RequestBody BulkQuotationDto dto) {
        var quotation = bulkQuotationService.save(dto);
        return bulkQuotationConverter.toDto(quotation);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("quotation.getById")
    public Optional<BulkQuotationDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkQuotationRepository.findById(id).map(bulkQuotationConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("quotation.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkQuotationService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("quotation.submit")
    public BulkQuotationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var quotation = bulkQuotationService.submit(id);
        return bulkQuotationConverter.toDto(quotation);
    }

    @Operation(summary = "保存报价明细")
    @PostMapping("quotation.saveItems")
    public List<BulkQuotationItemDto> saveItems(@Parameter(description = "报价单ID") @RequestParam Long quotationId,
                                                @RequestBody List<BulkQuotationItemDto> itemDtos) {
        var items = bulkQuotationService.saveItems(quotationId, itemDtos);
        return items.stream().map(bulkQuotationConverter::toItemDto).toList();
    }

    @Operation(summary = "删除报价明细")
    @PostMapping("quotation.deleteItems")
    public void deleteItems(@Parameter(description = "报价单ID") @RequestParam Long quotationId,
                            @RequestBody List<Long> itemIds) {
        bulkQuotationService.deleteItems(quotationId, itemIds);
    }

    @Operation(summary = "分页查询")
    @GetMapping("quotation.query")
    public PageResult<BulkQuotationDto> query(@ParameterObject QuotationQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkQuotationService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(bulkQuotationConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("quotation.list")
    public List<BulkQuotationDto> list(@ParameterObject QuotationQuery query,
                                       @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var quotations = bulkQuotationService.list(query, sort);
        return quotations.stream().map(bulkQuotationConverter::toDto).toList();
    }
}

