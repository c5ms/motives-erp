package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.MaterialPurchaseContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseContractQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseContractService;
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

@RestController
@RequiredArgsConstructor
@Tag(name = "采购合同管理", description = "采购合同的管理接口")
public class MaterialPurchaseContractController {

    private final MaterialPurchaseContractService materialPurchaseContractService;

    @Operation(summary = "保存")
    @PostMapping("MaterialPurchaseContract.save")
    public MaterialPurchaseContractDto save(@Valid @RequestBody MaterialPurchaseContractDto dto) {
        return materialPurchaseContractService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("MaterialPurchaseContract.getById")
    public Optional<MaterialPurchaseContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseContractService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("MaterialPurchaseContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("MaterialPurchaseContract.query")
    public PageResult<MaterialPurchaseContractDto> query(@ParameterObject MaterialPurchaseContractQuery query,
                                                         @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "快速搜索")
    @GetMapping("MaterialPurchaseContract.search")
    public PageResult<MaterialPurchaseContractDto> search(@ParameterObject String keyword,
                                                          @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "设置条款")
    @PostMapping("MaterialPurchaseContract.setClause")
    public MaterialPurchaseContractDto setClause(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                 @Valid @RequestBody MaterialPurchaseContractUpdateClauseCommand command) throws Exception {
        return materialPurchaseContractService.saveClause(contractId, command);
    }

    @Operation(summary = "审核")
    @PostMapping("MaterialPurchaseContract.review")
    public MaterialPurchaseContractDto review(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        return materialPurchaseContractService.review(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("MaterialPurchaseContract.revoke")
    public MaterialPurchaseContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseContractService.revoke(id);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("MaterialPurchaseContract.regenerateContract")
    public MaterialPurchaseContractDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long contractId) throws Exception {
        return materialPurchaseContractService.regenerateContract(contractId);
    }

    @Operation(summary = "查询合同已绑定的采购计划")
    @GetMapping("MaterialPurchaseContract.listSchedules")
    public List<MaterialPurchaseScheduleDto> listSchedules(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listSchedules(contractId);
    }

    @Operation(summary = "查询合同条目汇总列表")
    @GetMapping("MaterialPurchaseContract.listEntries")
    public List<MaterialPurchaseContractEntryDto> listEntries(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listEntries(contractId);
    }

    @Operation(summary = "查询可做合同的物料采购计划")
    @GetMapping("MaterialPurchaseContract.queryAvailableSchedules")
    public List<MaterialPurchaseScheduleDto> queryAvailableSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.queryAvailableSchedules(contractId);
    }

    @Operation(summary = "从物料采购计划添加合同项")
    @PostMapping("MaterialPurchaseContract.addItemsFromSchedules")
    public MaterialPurchaseContractDto addItemsFromSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                             @RequestBody List<Long> scheduleIds) {
        return materialPurchaseContractService.addItemsFromSchedules(contractId, scheduleIds);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("MaterialPurchaseContract.removeItem")
    public MaterialPurchaseContractDto removeItem(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                  @Parameter(description = "采购计划ID") @RequestParam Long purchaseId) {
        return materialPurchaseContractService.removeItem(contractId, purchaseId);
    }

    @Operation(summary = "标记合同条目收料完成")
    @PostMapping("MaterialPurchaseContract.markEntryCompleted")
    public MaterialPurchaseContractEntryDto markEntryCompleted(
            @Parameter(description = "合同条目ID") @RequestParam Long entryId,
            @Parameter(description = "是否完成") @RequestParam Boolean completed) {
        return materialPurchaseContractService.markEntryCompleted(entryId, completed);
    }

    @Operation(summary = "查询可创建收料单的合同列表")
    @GetMapping("MaterialPurchaseContract.listAvailableForReceipt")
    public PageResult<MaterialPurchaseContractDto> listAvailableForReceipt(
            @Parameter(description = "关键字(合同编号/供应商)") @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.listAvailableForReceipt(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询合同附加费用列表")
    @GetMapping("MaterialPurchaseContract.listContractFees")
    public List<com.motiveschina.erp.application.model.dto.MaterialPurchaseContractFeeDto> listContractFees(
            @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listContractFees(contractId);
    }

    @Operation(summary = "保存合同附加费用")
    @PostMapping("MaterialPurchaseContract.saveContractFee")
    public com.motiveschina.erp.application.model.dto.MaterialPurchaseContractFeeDto saveContractFee(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @Valid @RequestBody com.motiveschina.erp.application.model.dto.MaterialPurchaseContractFeeDto dto) {
        return materialPurchaseContractService.saveContractFee(contractId, dto);
    }

    @Operation(summary = "删除合同附加费用")
    @PostMapping("MaterialPurchaseContract.deleteContractFee")
    public void deleteContractFee(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @Parameter(description = "费用ID") @RequestParam Long feeId) {
        materialPurchaseContractService.deleteContractFee(contractId, feeId);
    }

    @Operation(summary = "按大货订单ID查询采购附加费用列表")
    @GetMapping("MaterialPurchaseContract.listMaterialPurchaseFees")
    public List<MaterialPurchaseFeeDto> listMaterialPurchaseFees(@Parameter(description = "大货订单ID") @RequestParam Long bulkOrderId) {
        return materialPurchaseContractService.listMaterialPurchaseFees(bulkOrderId);
    }
}

