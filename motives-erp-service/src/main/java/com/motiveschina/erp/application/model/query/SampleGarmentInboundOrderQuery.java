package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣入库单查询条件")
public class SampleGarmentInboundOrderQuery {

    @Schema(description = "入库单号模糊匹配")
    private String noKeyword;

    @Schema(description = "状态")
    private SampleGarmentInboundStatus status;

    @Schema(description = "来源")
    private SampleGarmentSource source;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "仓库ID")
    private Long warehouseId;
}