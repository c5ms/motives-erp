package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产和料单查询条件")
public class ProductionMaterialReturnQuery {

    @Schema(description = "排产ID")
    private Long productionScheduleId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private ProductionMaterialReturnStatus status;
}
