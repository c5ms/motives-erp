package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.logistics.request.DeliveryRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出运申请查询条件")
public class DeliveryRequestQuery {

    @Schema(description = "大货出运单ID")
    private Long bulkShipmentId;

    @Schema(description = "状态")
    private DeliveryRequestStatus status;
}
