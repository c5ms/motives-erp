package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.material.BulkBomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货物料清单查询条件")
public class BulkBomQuery {

    @Schema(description = "编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "PO")
    private String po;

    @Schema(description = "状态")
    private BulkBomStatus status;
}
