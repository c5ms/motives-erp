package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商查询条件")
public class SupplierQuery {

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商编码")
    private String code;

    @Schema(description = "供应商简称")
    private String shortName;

    @Schema(description = "供应商状态")
    private PartnerStatus status;
}

