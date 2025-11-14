package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公司抬头查询条件")
public class CompanyProfileQuery {

    @Schema(description = "公司中文名称")
    private String nameCn;

    @Schema(description = "是否默认")
    private Boolean isDefault;
}

