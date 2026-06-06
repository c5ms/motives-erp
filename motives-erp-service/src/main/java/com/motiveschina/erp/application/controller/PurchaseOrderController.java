package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.CreateScheduleFromRequestCommand;
import com.motiveschina.erp.application.model.command.PurchaseOrderUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.AvailableScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.PurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.PurchaseOrderEntryDto;
import com.motiveschina.erp.application.model.dto.PurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.AvailableMaterialRequestQuery;
import com.motiveschina.erp.application.model.query.AvailableScheduleQuery;
import com.motiveschina.erp.application.model.query.PurchaseOrderQuery;
import com.motiveschina.erp.application.service.PurchaseOrderService;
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
@Tag(name = "采购单管理", description = "采购单的管理接口")
public class PurchaseOrderController {

    private final PurchaseOrderService materialPurchaseContractService;

    @Operation(summary = "保存")
    @PostMapping("PurchaseOrder.save")
    public PurchaseOrderDto save(@Valid @RequestBody PurchaseOrderDto dto) {
        return materialPurchaseContractService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("PurchaseOrder.getById")
    public Optional<PurchaseOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseContractService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("PurchaseOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("PurchaseOrder.query")
    public PageResult<PurchaseOrderDto> query(@ParameterObject PurchaseOrderQuery query,
                                                         @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "快速搜索")
    @GetMapping("PurchaseOrder.search")
    public PageResult<PurchaseOrderDto> search(@ParameterObject String keyword,
                                                          @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "设置条款")
    @PostMapping("PurchaseOrder.setClause")
    public PurchaseOrderDto setClause(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                 @Valid @RequestBody PurchaseOrderUpdateClauseCommand command) throws Exception {
        return materialPurchaseContractService.saveClause(contractId, command);
    }

    @Operation(summary = "审核")
    @PostMapping("PurchaseOrder.review")
    public PurchaseOrderDto review(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        return materialPurchaseContractService.review(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("PurchaseOrder.revoke")
    public PurchaseOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseContractService.revoke(id);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("PurchaseOrder.regenerateContract")
    public PurchaseOrderDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long contractId) throws Exception {
        return materialPurchaseContractService.regenerateContract(contractId);
    }

    @Operation(summary = "查询合同已绑定的采购计划")
    @GetMapping("PurchaseOrder.listSchedules")
    public List<PurchaseScheduleDto> listSchedules(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listSchedules(contractId);
    }

    @Operation(summary = "查询采购单条目汇总列表")
    @GetMapping("PurchaseOrder.listEntries")
    public List<PurchaseOrderEntryDto> listEntries(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listEntries(contractId);
    }

    @Operation(summary = "查询可出货的采购计划列表")
    @GetMapping("PurchaseOrder.queryAvailableSchedulesForShipment")
    public PageResult<AvailableScheduleDto> queryAvailableSchedulesForShipment(@ParameterObject AvailableScheduleQuery query,
                                                                                @ParameterObject @PageableDefault(sort = "id", size = 50, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.queryAvailableSchedulesForShipment(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询可做合同的物料采购计划")
    @GetMapping("PurchaseOrder.queryAvailableSchedules")
    public List<PurchaseScheduleDto> queryAvailableSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.queryAvailableSchedules(contractId);
    }

    @Operation(summary = "从物料采购计划添加合同项")
    @PostMapping("PurchaseOrder.addItemsFromSchedules")
    public PurchaseOrderDto addItemsFromSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                             @RequestBody List<Long> scheduleIds) {
        return materialPurchaseContractService.addItemsFromSchedules(contractId, scheduleIds);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("PurchaseOrder.removeItem")
    public PurchaseOrderDto removeItem(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                  @Parameter(description = "采购计划ID") @RequestParam Long purchaseId) {
        return materialPurchaseContractService.removeItem(contractId, purchaseId);
    }

    @Operation(summary = "标记采购单条目收料完成")
    @PostMapping("PurchaseOrder.markEntryReceiveCompleted")
    public void markEntryReceiveCompleted(
            @Parameter(description = "采购单条目ID") @RequestParam Long entryId,
            @Parameter(description = "是否完成") @RequestParam Boolean completed) {
        materialPurchaseContractService.markEntryCompleted(entryId, completed);
    }

    @Operation(summary = "查询可创建收料单的采购单列表")
    @GetMapping("PurchaseOrder.listAvailableForReceipt")
    public PageResult<PurchaseOrderDto> listAvailableForReceipt(
            @Parameter(description = "关键字(采购单号/供应商)") @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseContractService.listAvailableForReceipt(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询合同附加费用列表")
    @GetMapping("PurchaseOrder.listContractFees")
    public List<com.motiveschina.erp.application.model.dto.PurchaseOrderFeeDto> listContractFees(
            @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return materialPurchaseContractService.listContractFees(contractId);
    }

    @Operation(summary = "保存合同附加费用")
    @PostMapping("PurchaseOrder.saveContractFee")
    public com.motiveschina.erp.application.model.dto.PurchaseOrderFeeDto saveContractFee(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @Valid @RequestBody com.motiveschina.erp.application.model.dto.PurchaseOrderFeeDto dto) {
        return materialPurchaseContractService.saveContractFee(contractId, dto);
    }

    @Operation(summary = "删除合同附加费用")
    @PostMapping("PurchaseOrder.deleteContractFee")
    public void deleteContractFee(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @Parameter(description = "费用ID") @RequestParam Long feeId) {
        materialPurchaseContractService.deleteContractFee(contractId, feeId);
    }

    @Operation(summary = "查询可下单的物料需求列表")
    @GetMapping("PurchaseOrder.queryAvailableMaterialRequests")
    public List<MaterialRequestDto> queryAvailableMaterialRequests(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @ParameterObject AvailableMaterialRequestQuery query) {
        return materialPurchaseContractService.queryAvailableMaterialRequests(contractId, query);
    }

    @Operation(summary = "从物料需求批量创建采购计划")
    @PostMapping("PurchaseOrder.createSchedulesFromRequests")
    public PurchaseOrderDto createSchedulesFromRequests(
            @Parameter(description = "合同ID") @RequestParam Long contractId,
            @Valid @RequestBody List<CreateScheduleFromRequestCommand> commands) {
        return materialPurchaseContractService.createSchedulesFromRequests(contractId, commands);
    }

}

