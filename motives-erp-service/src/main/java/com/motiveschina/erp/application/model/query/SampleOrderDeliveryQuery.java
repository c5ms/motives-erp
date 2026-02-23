package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDeliveryStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "打样交付查询条件")
public class SampleOrderDeliveryQuery {

    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "状态")
    private SampleOrderDeliveryStatus status;
}
