package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.customs.export.CusExpRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出口报关申请查询条件")
public class CusExpRequestQuery {

    @Schema(description = "申请编号（模糊）")
    private String no;

    @Schema(description = "公司抬头ID")
    private Long companyProfileId;

    @Schema(description = "状态")
    private CusExpRequestStatus status;
}
