package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣入库单据查询条件")
public class SampleGarmentInboundQuery {

    @Schema(description = "入库单号模糊匹配")
    private String noKeyword;

    @Schema(description = "状态")
    private SampleGarmentInboundStatus status;
}