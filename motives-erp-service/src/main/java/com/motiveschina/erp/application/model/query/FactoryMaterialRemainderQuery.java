package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产核料查询条件")
public class FactoryMaterialRemainderQuery {

    @Schema(description = "工厂ID", required = true)
    private Long factoryId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "客户订单号")
    private String customerOrderNo;

    @Schema(description = "状态")
    private FactoryMaterialRemainderStatus status;
}
