package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.ProductionMode;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
import com.motiveschina.erp.domain.production.ProductionOrderType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工单查询条件")
public class ProductionOrderQuery {

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "状态")
    private ProductionOrderStatus status;

    @Schema(description = "加工单类型")
    private ProductionOrderType type;

    @Schema(description = "加工模式")
    private ProductionMode productionMode;
}
