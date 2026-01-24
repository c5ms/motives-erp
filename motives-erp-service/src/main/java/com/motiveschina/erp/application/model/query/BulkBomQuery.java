package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.bom.BulkBomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货物料清单查询条件")
public class BulkBomQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态")
    private BulkBomStatus status;
}
