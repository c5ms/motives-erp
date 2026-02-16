package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseContractConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseContractItemConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiverDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseContractService;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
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
public class MaterialPurchaseContractController {

    private final MaterialPurchaseContractService materialPurchaseContractService;
    private final MaterialPurchaseContractConverter materialPurchaseContractConverter;
    private final MaterialPurchaseConverter materialPurchaseConverter;
    private final MaterialPurchaseContractItemConverter materialPurchaseContractItemConverter;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;

    @Operation(summary = "保存")
    @PostMapping("MaterialPurchaseContract.save")
    public MaterialPurchaseContractDto save(@Valid @RequestBody MaterialPurchaseContractDto dto) {
        var contract = materialPurchaseContractService.save(dto);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("MaterialPurchaseContract.getById")
    public Optional<MaterialPurchaseContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseContractRepository.findById(id).map(materialPurchaseContractConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("MaterialPurchaseContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("MaterialPurchaseContract.query")
    public PageResult<MaterialPurchaseContractDto> query(@ParameterObject MaterialPurchaseContractQuery query,
                                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPurchaseContractConverter::toSimpleDto);
    }

    @Operation(summary = "快速搜索")
    @GetMapping("MaterialPurchaseContract.search")
    public PageResult<MaterialPurchaseContractDto> search(@ParameterObject String keyword) {
        var result = materialPurchaseContractService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialPurchaseContractConverter::toSimpleDto);
    }

    @Operation(summary = "审核")
    @PostMapping("MaterialPurchaseContract.review")
    public MaterialPurchaseContractDto review(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        var contract = materialPurchaseContractService.review(id);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "撤销")
    @PostMapping("MaterialPurchaseContract.revoke")
    public MaterialPurchaseContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var contract = materialPurchaseContractService.revoke(id);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("MaterialPurchaseContract.regenerateContract")
    public MaterialPurchaseContractDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long contractId) throws Exception {
        var contract = materialPurchaseContractService.regenerateContract(contractId);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "查询可做合同的物料采购计划")
    @GetMapping("MaterialPurchaseContract.queryAvailableSchedules")
    public List<MaterialPurchaseDto> queryAvailableSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var result = materialPurchaseContractService.queryAvailableSchedules(contractId);
        return result.stream()
            .map(materialPurchaseConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从物料采购计划添加合同项")
    @PostMapping("MaterialPurchaseContract.addItemsFromSchedules")
    public MaterialPurchaseContractDto addItemsFromSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                             @RequestBody List<Long> scheduleIds) {
        var contract = materialPurchaseContractService.addItemsFromSchedules(contractId, scheduleIds);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("MaterialPurchaseContract.removeItem")
    public MaterialPurchaseContractDto removeItem(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                  @Parameter(description = "合同项ID") @RequestParam Long itemId) {
        var contract = materialPurchaseContractService.removeItem(contractId, itemId);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "保存附加费用")
    @PostMapping("MaterialPurchaseContract.saveItemFee")
    public PurchaseContractItemFeeDto saveItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                  @Valid @RequestBody PurchaseContractItemFeeDto dto) {
        var fee = materialPurchaseContractService.saveItemFee(contractId, dto);
        return materialPurchaseContractItemConverter.toDto(fee);
    }

    @Operation(summary = "删除附加费用")
    @PostMapping("MaterialPurchaseContract.deleteItemFee")
    public void deleteItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                              @Parameter(description = "合同项ID") @RequestParam Long itemId,
                              @Parameter(description = "费用ID") @RequestParam Long feeId) {
        materialPurchaseContractService.deleteItemFee(contractId, itemId, feeId);
    }

    @Operation(summary = "查询附加费用列表")
    @GetMapping("MaterialPurchaseContract.listItemFees")
    public List<PurchaseContractItemFeeDto> listItemFees(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var fees = materialPurchaseContractService.listItemFees(contractId);
        return fees.stream().map(materialPurchaseContractItemConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "保存物料采购收料方")
    @PostMapping("MaterialPurchaseContract.saveReceivers")
    public MaterialPurchaseContractDto saveReceivers(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                     @Valid @RequestBody List<MaterialPurchaseReceiverDto> dtos) {
        var contract = materialPurchaseContractService.saveReceivers(contractId, dtos);
        return materialPurchaseContractConverter.toDto(contract);
    }

}

