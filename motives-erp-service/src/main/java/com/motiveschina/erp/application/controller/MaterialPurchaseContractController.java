package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.MaterialPurchaseContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiverDto;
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
    public List<MaterialPurchaseScheduleDto> listSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listSchedules(contractId);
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

    @Operation(summary = "保存附加费用")
    @PostMapping("MaterialPurchaseContract.saveItemFee")
    public MaterialPurchaseFeeDto saveItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                      @Valid @RequestBody MaterialPurchaseFeeDto dto) {
        return materialPurchaseContractService.saveItemFee(contractId, dto);
    }

    @Operation(summary = "删除附加费用")
    @PostMapping("MaterialPurchaseContract.deleteItemFee")
    public void deleteItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                              @Parameter(description = "采购计划ID") @RequestParam Long purchaseId,
                              @Parameter(description = "费用ID") @RequestParam Long feeId) {
        materialPurchaseContractService.deleteItemFee(contractId, purchaseId, feeId);
    }

    @Operation(summary = "查询附加费用列表")
    @GetMapping("MaterialPurchaseContract.listItemFees")
    public List<MaterialPurchaseFeeDto> listItemFees(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listItemFees(contractId);
    }

    @Operation(summary = "按大货订单ID查询采购附加费用列表")
    @GetMapping("MaterialPurchaseContract.listMaterialPurchaseFees")
    public List<MaterialPurchaseFeeDto> listMaterialPurchaseFees(@Parameter(description = "大货订单ID") @RequestParam Long bulkOrderId) {
        return materialPurchaseContractService.listMaterialPurchaseFees(bulkOrderId);
    }

    @Operation(summary = "保存物料采购收料方")
    @PostMapping("MaterialPurchaseContract.saveReceivers")
    public MaterialPurchaseContractDto saveReceivers(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                     @Valid @RequestBody List<MaterialPurchaseReceiverDto> dtos) {
        return materialPurchaseContractService.saveReceivers(contractId, dtos);
    }

}

