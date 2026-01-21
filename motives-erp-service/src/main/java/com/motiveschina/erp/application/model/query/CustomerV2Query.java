package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "客户 v2 查询")
public class CustomerV2Query {
    @Schema(description = "客户名称")
    private String name;

    @Schema(description = "客户简称")
    private String shortName;

    @Schema(description = "状态")
    private PartnerStatus status;
}
