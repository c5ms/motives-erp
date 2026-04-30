package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.sample.MaterialSampleOrderStatus;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "物料开发单查询条件")
public class MaterialSampleOrderQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料类别")
    private MaterialCategory category;

    @Schema(description = "状态")
    private MaterialSampleOrderStatus status;

    @Schema(description = "状态列表（多选）")
    private List<MaterialSampleOrderStatus> statusIn;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "申请类别")
    private String applyCategory;
}
