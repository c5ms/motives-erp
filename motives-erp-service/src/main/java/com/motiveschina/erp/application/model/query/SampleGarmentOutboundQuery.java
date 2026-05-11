package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣出库单据查询条件")
public class SampleGarmentOutboundQuery {

    @Schema(description = "出库单号模糊匹配")
    private String noKeyword;

    @Schema(description = "状态")
    private SampleGarmentOutboundStatus status;

    @Schema(description = "样衣库存ID")
    private Long stockId;
}