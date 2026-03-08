package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "货代公司查询条件")
public class ForwarderQuery {

    @Schema(description = "货代公司名称")
    private String name;

    @Schema(description = "货代公司简称")
    private String shortName;

    @Schema(description = "状态")
    private PartnerStatus status;

    @Schema(description = "国家")
    private String country;
}

