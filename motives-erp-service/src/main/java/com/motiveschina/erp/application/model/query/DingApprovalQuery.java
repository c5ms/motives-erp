package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.framework.core.DomainEnum;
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

    @Schema(description = "单号")
    private String no;

    @Schema(description = "抄送人ID")
    private String ccUserId;

    @Schema(description = "查询范围")
    private DingApprovalScope scope;

    public enum DingApprovalScope implements DomainEnum {
        /**
         * 全部审批
         */
        ALL,
        /**
         * 我发起的
         */
        MY_INITIATED,
        /**
         * 待处理的
         */
        PENDING,
        /**
         * 已处理的
         */
        PROCESSED,
        /**
         * 抄送我的
         */
        CC_TO_ME
    }
}

