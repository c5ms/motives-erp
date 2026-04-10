package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.vas.VasBomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "VAS物料清单查询条件")
public class VasBomQuery {

    @Schema(description = "VAS清单编号")
    private String no;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "状态")
    private VasBomStatus status;
}