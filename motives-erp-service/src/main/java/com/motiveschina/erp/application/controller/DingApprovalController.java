package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.DingApprovalCommentCommand;
import com.motiveschina.erp.application.model.command.DingApprovalExecuteCommand;
import com.motiveschina.erp.application.model.command.DingApprovalForwardCommand;
import com.motiveschina.erp.application.model.dto.DingApprovalDetailDto;
import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.service.ApprovalService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Tag(name = "单据审批管理", description = "单据审批的管理接口")
@RequiredArgsConstructor
public class DingApprovalController {

    private final ApprovalService approvalService;

    @Operation(summary = "采购审批分页查询")
    @GetMapping("approval.queryPurchase")
    public PageResult<DingApprovalDto> queryPurchase(@ParameterObject DingApprovalQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryPurchase(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

@Operation(summary = "加工合同审批分页查询")
    @GetMapping("approval.queryProduction")
    public PageResult<DingApprovalDto> queryProduction(@ParameterObject DingApprovalQuery query,
                                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryProduction(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "报价单审批分页查询")
    @GetMapping("approval.queryQuotation")
    public PageResult<DingApprovalDto> queryQuotation(@ParameterObject DingApprovalQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryQuotation(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "大货预算审批分页查询")
    @GetMapping("approval.queryBudget")
    public PageResult<DingApprovalDto> queryBudget(@ParameterObject DingApprovalQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryBudget(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "采购收料审批分页查询")
    @GetMapping("approval.queryReceipt")
    public PageResult<DingApprovalDto> queryReceipt(@ParameterObject DingApprovalQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryReceipt(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "付款申请审批分页查询")
    @GetMapping("approval.queryPayment")
    public PageResult<DingApprovalDto> queryPayment(@ParameterObject DingApprovalQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryPayment(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "走货成本单审批分页查询")
    @GetMapping("approval.queryCost")
    public PageResult<DingApprovalDto> queryCost(@ParameterObject DingApprovalQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = approvalService.queryCost(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取审批详情")
    @GetMapping("approval.getDetail")
    public DingApprovalDetailDto getDetail(@RequestParam("processInstanceId") String processInstanceId) {
        return approvalService.getDetail(processInstanceId);
    }


    @Operation(summary = "审批评论")
    @PostMapping("approval.comment")
    public void comment(@Valid @RequestBody DingApprovalCommentCommand command) {
        approvalService.comment(command);
    }

    @Operation(summary = "审批执行（同意/拒绝）")
    @PostMapping("approval.execute")
    public void execute(@Valid @RequestBody DingApprovalExecuteCommand command) {
        approvalService.execute(command);
    }

    @Operation(summary = "审批转交")
    @PostMapping("approval.forward")
    public void forward(@Valid @RequestBody DingApprovalForwardCommand command) {
        approvalService.forward(command);
    }

    @GetMapping("refreshApproval")
    public void refreshAllRunningApprovals() {
        approvalService.refreshAllRunningApprovals();
    }

    @Operation(summary = "刷新单条审批")
    @GetMapping("approval.refresh")
    public void refresh(@RequestParam("id") Long id) {
        approvalService.refresh(id);
    }
}
