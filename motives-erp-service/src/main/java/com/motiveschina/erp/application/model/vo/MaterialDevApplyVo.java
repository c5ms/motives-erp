package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料开发申请简要信息（用于需求展示）")
public class MaterialDevApplyVo {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "申请单号")
    private No no;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "客户")
    private CustomerVo customer;

    @Schema(description = "需求描述")
    private String description;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "需求交期")
    private LocalDate requiredDeliveryDate;

    @Schema(description = "状态")
    private MaterialDevApplyStatus status;

    @Schema(description = "备注")
    private String remark;
}
