package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialScheduleConverter;
import com.motiveschina.erp.application.converter.PurchaseContractConverter;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "采购合同管理", description = "采购合同的管理接口")
@RequiredArgsConstructor
public class PurchaseContractController {

    private final PurchaseContractService purchaseContractService;
    private final PurchaseContractConverter purchaseContractConverter;
    private final MaterialScheduleConverter materialScheduleConverter;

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
    public PurchaseContractDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long contractId) throws Exception {
        var contract = purchaseContractService.regenerateContract(contractId);
        return purchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "查询可做合同的物料计划")
    @GetMapping("purchaseContract.queryAvailableSchedules")
    public List<MaterialScheduleDto> queryAvailableSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var result = purchaseContractService.queryAvailableSchedules(contractId);
        return result.stream()
            .map(materialScheduleConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从物料计划添加合同项")
    @PostMapping("purchaseContract.addItemsFromSchedules")
    public PurchaseContractDto addItemsFromSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                    @RequestBody List<Long> scheduleIds) {
        var contract = purchaseContractService.addItemsFromSchedules(contractId, scheduleIds);
        return purchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("purchaseContract.removeItem")
    public PurchaseContractDto removeItem(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                         @Parameter(description = "合同项ID") @RequestParam Long itemId) {
        var contract = purchaseContractService.removeItem(contractId, itemId);
        return purchaseContractConverter.toDto(contract);
    }
}

