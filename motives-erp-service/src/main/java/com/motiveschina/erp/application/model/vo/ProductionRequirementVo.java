package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.production.ProductionRequirementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产需求简单信息")
public class ProductionRequirementVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "需求类型")
    private ProductionRequirementType type;

    @Schema(description = "需求数量")
    private Integer quantity;

    @Schema(description = "待排产")
    private Integer schedulePending;

    @Schema(description = "已排产")
    private Integer scheduleActual;

    @Schema(description = "待生产")
    private Integer productionPending;

    @Schema(description = "已生产")
    private Integer productionActual;
}
