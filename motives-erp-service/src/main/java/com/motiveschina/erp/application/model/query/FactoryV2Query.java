package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工厂 v2 查询条件")
public class FactoryV2Query {

    @Schema(description = "加工厂名称")
    private String name;

    @Schema(description = "加工厂简称")
    private String shortName;

    @Schema(description = "加工厂状态")
    private PartnerStatus status;
}
