package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商 v2 查询条件")
public class SupplierV2Query {

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商简称")
    private String shortName;

    @Schema(description = "供应商状态")
    private PartnerStatus status;
}
