package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotesStatus;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryProgress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "送货通知单查询条件")
public class MaterialDeliveryNotesQuery {

    @Schema(description = "采购单ID")
    private Long materialPurchaseOrderId;

    @Schema(description = "状态")
    private MaterialDeliveryNotesStatus status;

    @Schema(description = "送货进展")
    private MaterialDeliveryProgress deliveryProgress;
}

