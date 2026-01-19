package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "钉钉审批")
public class DingApprovalDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "钉钉审批号")
    private String businessId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "发起人ID")
    private String originatorUserId;

    @Schema(description = "发起人姓名")
    private String originatorUserName;

    @Schema(description = "发起人部门名称")
    private String originatorDeptName;

    @Schema(description = "审批结果")
    private String result;

    @Schema(description = "业务动作")
    private String bizAction;

    @Schema(description = "表单字段")
    private Map<String, String> fieldMap;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "合同编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String contractNo;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "完税金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "币种", accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "待处理审批人用户ID列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> waitExecutorUserIds;

    @Schema(description = "待处理审批人用户名称列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> waitExecutorUserNames;
}

