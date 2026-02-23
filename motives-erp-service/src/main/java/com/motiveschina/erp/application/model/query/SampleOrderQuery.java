package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.develop.order.SampleOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "打样单查询条件")
public class SampleOrderQuery {

    @Schema(description = "打样单号")
    private String no;

    @Schema(description = "打样轮次")
    private String roundNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "状态")
    private SampleOrderStatus status;
}
