package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.company.CompanyProfileStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公司抬头查询条件")
public class CompanyProfileQuery {

    @Schema(description = "公司名称")
    private String name;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "状态")
    private CompanyProfileStatus status;
}

