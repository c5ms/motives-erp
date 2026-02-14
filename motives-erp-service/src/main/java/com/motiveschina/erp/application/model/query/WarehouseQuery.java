package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.warehouse.WarehouseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "仓库查询条件")
public class WarehouseQuery {

    @Schema(description = "仓库名称")
    private String name;

    @Schema(description = "仓库简称")
    private String shortName;

    @Schema(description = "仓库类型")
    private WarehouseType type;

    @Schema(description = "状态")
    private PartnerStatus status;
}
