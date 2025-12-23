package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.PurchaseContractConverter;
import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.query.PurchaseContractQuery;
import com.motiveschina.erp.application.service.PurchaseContractService;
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
@Tag(name = "采购合同管理", description = "采购合同的管理接口")
@RequiredArgsConstructor
public class PurchaseContractController {

    private final PurchaseContractService purchaseContractService;
    private final PurchaseContractConverter purchaseContractConverter;

    @Operation(summary = "保存")
    @PostMapping("purchaseContract.save")
    public PurchaseContractDto save(@Valid @RequestBody PurchaseContractDto dto) {
        var contract = purchaseContractService.save(dto);
        return purchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseContract.getById")
    public Optional<PurchaseContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseContractConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseContract.query")
    public PageResult<PurchaseContractDto> query(@ParameterObject PurchaseContractQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(purchaseContractConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("purchaseContract.submit")
    public PurchaseContractDto submit(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        var contract = purchaseContractService.submit(id);
        return purchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "撤销")
    @PostMapping("purchaseContract.revoke")
    public PurchaseContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var contract = purchaseContractService.revoke(id);
        return purchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("purchaseContract.regenerateContract")
    public PurchaseContractDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long id) throws Exception {
        var contract = purchaseContractService.regenerateContract(id);
        return purchaseContractConverter.toDto(contract);
    }
}

