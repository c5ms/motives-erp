package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "发起审批表单")
public class DingApprovalSaveCommand {

    @NotNull(message = "审批表单类别不能为空")
    @Schema(description = "审批表单类别code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String formType;

    @Schema(description = "审批表单类别名称")
    private String formTypeName;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "多行标题")
    private String multiTitle;

    @Schema(description = "天数")
    private Integer days;

    @Schema(description = "日期")
    private String date;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "单选框")
    private String singleSelect;

    @Schema(description = "多选框")
    private List<String> multiSelect;
}

