package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.DingApprovalConverter;
import com.motiveschina.erp.application.model.command.DingApprovalCommentCommand;
import com.motiveschina.erp.application.model.command.DingApprovalExecuteCommand;
import com.motiveschina.erp.application.model.command.DingApprovalForwardCommand;
import com.motiveschina.erp.application.model.command.DingApprovalRevokeCommand;
import com.motiveschina.erp.application.model.command.DingApprovalSaveCommand;
import com.motiveschina.erp.application.model.dto.DingApprovalDto;
import com.motiveschina.erp.application.model.dto.DingApprovalDetailDto;
import com.motiveschina.erp.application.model.query.DingApprovalQuery;
import com.motiveschina.erp.application.service.DingApprovalService;
import com.motiveschina.erp.application.service.manager.ApprovalManager;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "钉钉审批管理", description = "钉钉审批的管理接口")
@RequiredArgsConstructor
public class DingApprovalController {

    private final DingApprovalService dingApprovalService;
    private final DingApprovalConverter dingApprovalConverter;
    private final DingApprovalRepository dingApprovalRepository;
    private final ApprovalManager approvalManager;

    @Operation(summary = "分页查询")
    @GetMapping("dingApproval.query")
    public PageResult<DingApprovalDto> query(@ParameterObject DingApprovalQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = dingApprovalService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(dingApprovalConverter::toDto);
    }

    @Operation(summary = "发起审批")
    @PostMapping("dingApproval.save")
    public DingApprovalDto save(@Valid @RequestBody DingApprovalSaveCommand command) {
        command.setFormType("PROC-9FCCD355-6CB1-4C0A-B1FA-EC38FCA444EF");
        var dingApproval = dingApprovalService.save(command);
        return dingApprovalConverter.toDto(dingApproval);
    }

    @Operation(summary = "获取审批详情")
    @GetMapping("dingApproval.getDetail")
    public DingApprovalDetailDto getDetail(@RequestParam("processInstanceId") String processInstanceId) {
        return dingApprovalService.getDetail(processInstanceId);
    }


    @Operation(summary = "审批评论")
    @PostMapping("dingApproval.comment")
    public void comment(@Valid @RequestBody DingApprovalCommentCommand command) {
        dingApprovalService.comment(command);
    }

    @Operation(summary = "审批执行（同意/拒绝）")
    @PostMapping("dingApproval.execute")
    public void execute(@Valid @RequestBody DingApprovalExecuteCommand command) {
        dingApprovalService.execute(command);
    }

    @Operation(summary = "审批转交")
    @PostMapping("dingApproval.forward")
    public void forward(@Valid @RequestBody DingApprovalForwardCommand command) {
        dingApprovalService.forward(command);
    }

    @Operation(summary = "审批撤回")
    @PostMapping("dingApproval.revoke")
    public void revoke(@Valid @RequestBody DingApprovalRevokeCommand command) {
        dingApprovalService.revoke(command);
    }
    @GetMapping("refreshApproval")
    public void refreshAllRunningApprovals() {
        try {
            List<DingApproval> runningApprovals = dingApprovalRepository.findByStatus(DingApprovalStatus.RUNNING);
            for (DingApproval approval : runningApprovals) {
                if (StringUtils.isNotBlank(approval.getProcessInstanceId())) {
                    try {
                        approvalManager.refreshReview(approval);
                        log.info("成功刷新审批，processInstanceId={}", approval.getProcessInstanceId());
                    } catch (Exception e) {
                        log.error("刷新审批失败，processInstanceId={}", approval.getProcessInstanceId(), e);
                    }
                }
            }
            log.info("完成刷新钉钉审批");
        } catch (Exception e) {
            log.error("刷新钉钉审批失败", e);
        }
    }

    @Operation(summary = "刷新单条审批")
    @GetMapping("dingApproval.refresh")
    public void refresh(@RequestParam("id") Long id) {
        DingApproval approval = dingApprovalRepository.require(id);
        approvalManager.refreshReview(approval);
    }
}
