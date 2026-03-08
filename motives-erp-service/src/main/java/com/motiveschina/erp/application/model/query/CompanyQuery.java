package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.company.CompanyStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公司抬头查询条件")
public class CompanyQuery {

    @Schema(description = "公司名称")
    private String name;


    @Schema(description = "状态")
    private CompanyStatus status;

    @Schema(description = "统一社会信用代码")
    private String unifiedCode;
}

