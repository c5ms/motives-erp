package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialScheduleConverter;
import com.motiveschina.erp.application.converter.PurchaseContractConverter;
import com.motiveschina.erp.application.converter.PurchaseContractItemConverter;
import com.motiveschina.erp.application.converter.PurchaseContractReceiveFactoryConverter;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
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
    private final PurchaseContractItemConverter purchaseContractItemConverter;
    private final PurchaseContractReceiveFactoryConverter purchaseContractReceiveFactoryConverter;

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
            .map(purchaseContractConverter::toSimpleDto);
    }

    @Operation(summary = "审核")
    @PostMapping("purchaseContract.review")
    public PurchaseContractDto review(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        var contract = purchaseContractService.review(id);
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

    @Operation(summary = "保存附加费用")
    @PostMapping("purchaseContract.saveItemFee")
    public PurchaseContractItemFeeDto saveItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                  @Valid @RequestBody PurchaseContractItemFeeDto dto) {
        var fee = purchaseContractService.saveItemFee(contractId, dto);
        return purchaseContractItemConverter.toDto(fee);
    }

    @Operation(summary = "删除附加费用")
    @PostMapping("purchaseContract.deleteItemFee")
    public void deleteItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                              @Parameter(description = "合同项ID") @RequestParam Long itemId,
                              @Parameter(description = "费用ID") @RequestParam Long feeId) {
        purchaseContractService.deleteItemFee(contractId, itemId, feeId);
    }

    @Operation(summary = "查询附加费用列表")
    @GetMapping("purchaseContract.listItemFees")
    public List<PurchaseContractItemFeeDto> listItemFees(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var fees = purchaseContractService.listItemFees(contractId);
        return fees.stream().map(purchaseContractItemConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "保存收料工厂信息")
    @PostMapping("purchaseContract.saveReceiveFactories")
    public PurchaseContractDto saveReceiveFactories(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                    @Valid @RequestBody List<PurchaseContractReceiveFactoryDto> dtos) {
        var contract = purchaseContractService.saveReceiveFactories(contractId, dtos);
        return purchaseContractConverter.toDto(contract);
    }

}

