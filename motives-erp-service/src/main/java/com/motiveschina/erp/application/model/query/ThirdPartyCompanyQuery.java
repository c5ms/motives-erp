package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "三方公司查询条件")
public class ThirdPartyCompanyQuery {

    @Schema(description = "三方公司全称")
    private String fullName;

    @Schema(description = "是否停用")
    private Boolean isDisabled;
}


