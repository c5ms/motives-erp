package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.plan.material.MaterialPlanStatus;
import com.motiveschina.erp.domain.plan.material.MaterialPlanType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料计划查询条件")
public class MaterialPlanQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "计划类型")
    private MaterialPlanType type;

    @Schema(description = "状态")
    private MaterialPlanStatus status;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "物料名称")
    private String materialName;
}
