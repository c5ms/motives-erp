package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.application.service.support.DingApprovalResultType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "审批执行命令（同意/拒绝）")
public class DingApprovalExecuteCommand {

    @NotBlank(message = "流程实例ID不能为空")
    @Schema(description = "流程实例ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String processInstanceId;

    @NotNull(message = "审批结果不能为空")
    @Schema(description = "审批结果", requiredMode = Schema.RequiredMode.REQUIRED)
    private DingApprovalResultType result;

    @Schema(description = "备注")
    private String remark;
}

