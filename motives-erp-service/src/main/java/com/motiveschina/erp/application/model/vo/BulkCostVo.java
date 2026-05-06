package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "成本单简要信息")
public class BulkCostVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "成本单号")
    private OrderNo no;

    @Schema(description = "成本单状态")
    private BulkCostStatus status;
}