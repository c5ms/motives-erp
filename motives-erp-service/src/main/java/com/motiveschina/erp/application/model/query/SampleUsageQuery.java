package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.develop.usage.SampleUsageStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣领用单查询条件")
public class SampleUsageQuery {

    @Schema(description = "领用单号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "状态")
    private SampleUsageStatus status;
}
