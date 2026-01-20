package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产核料单查询参数")
public class FactoryMaterialRemainQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态")
    private FactoryMaterialRemainStatus status;
}

