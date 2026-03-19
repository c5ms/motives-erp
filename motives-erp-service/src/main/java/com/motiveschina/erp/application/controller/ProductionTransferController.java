package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ProductionTransferDto;
import com.motiveschina.erp.application.model.query.ProductionTransferQuery;
import com.motiveschina.erp.application.service.ProductionTransferService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "调厂申请", description = "调厂申请查询、保存、提交、撤销接口")
@RequiredArgsConstructor
public class ProductionTransferController {

    private final ProductionTransferService productionTransferService;

    @Operation(summary = "根据ID获取调厂申请")
    @GetMapping("productionTransfer.getById")
    public Optional<ProductionTransferDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionTransferService.getById(id);
    }

    @Operation(summary = "分页查询调厂申请")
    @GetMapping("productionTransfer.query")
    public PageResult<ProductionTransferDto> query(@ParameterObject ProductionTransferQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = productionTransferService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存调厂申请（新建或修改，仅草稿可保存）")
    @PostMapping("productionTransfer.save")
    public ProductionTransferDto save(@RequestBody ProductionTransferDto dto) {
        return productionTransferService.save(dto);
    }

    @Operation(summary = "提交调厂申请（草稿→生效）")
    @PostMapping("productionTransfer.submit")
    public ProductionTransferDto submit(@Parameter(description = "调厂申请ID") @RequestParam Long id) {
        return productionTransferService.submit(id);
    }

    @Operation(summary = "撤销调厂申请（生效→撤销）")
    @PostMapping("productionTransfer.revoke")
    public ProductionTransferDto revoke(@Parameter(description = "调厂申请ID") @RequestParam Long id) {
        return productionTransferService.revoke(id);
    }

    @Operation(summary = "删除调厂申请（仅草稿或已撤销可删除）")
    @PostMapping("productionTransfer.delete")
    public void delete(@Parameter(description = "调厂申请ID") @RequestParam Long id) {
        productionTransferService.delete(id);
    }
}
