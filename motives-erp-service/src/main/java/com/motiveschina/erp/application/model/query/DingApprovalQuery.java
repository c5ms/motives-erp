package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.approval.DingApprovalTabType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "钉钉审批查询条件")
public class DingApprovalQuery {

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "发起人ID")
    private String originatorUserId;

    @Schema(description = "流程模板编码")
    private String processCode;

    @Schema(description = "钉钉审批号")
    private String businessId;

    @Schema(description = "合同号")
    private String contractNo;

    @Schema(description = "抄送人ID")
    private String ccUserId;

    @Schema(description = "页面标签页类型")
    private DingApprovalTabType tabType;
}

