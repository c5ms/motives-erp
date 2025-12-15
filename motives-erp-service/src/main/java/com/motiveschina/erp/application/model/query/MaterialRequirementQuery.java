package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.material.MaterialRequirementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料需求查询条件")
public class MaterialRequirementQuery {

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "客户订单号")
    private String customerOrderNo;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private MaterialRequirementStatus status;
}
