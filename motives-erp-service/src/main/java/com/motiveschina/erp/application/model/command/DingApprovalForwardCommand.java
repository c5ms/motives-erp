package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "审批转交命令")
public class DingApprovalForwardCommand {

    @NotBlank(message = "流程实例ID不能为空")
    @Schema(description = "流程实例ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String processInstanceId;

    @NotBlank(message = "转交给的用户ID不能为空")
    @Schema(description = "转交给的用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String toUserId;

    @Schema(description = "备注")
    private String remark;
}

