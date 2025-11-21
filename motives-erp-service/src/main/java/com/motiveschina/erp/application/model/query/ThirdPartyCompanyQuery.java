package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "三方公司查询条件")
public class ThirdPartyCompanyQuery {

    @Schema(description = "三方公司名称")
    private String name;

    @Schema(description = "三方公司简称")
    private String shortName;

    @Schema(description = "状态")
    private PartnerStatus status;
}

